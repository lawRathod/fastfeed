package com.lawrathod.fastfeed.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.os.BundleCompat
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.SessionState
import com.lawrathod.fastfeed.data.repository.SessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@AndroidEntryPoint
class FeedSessionService : Service() {

    @Inject
    lateinit var appUsageTracker: AppUsageTracker

    @Inject
    lateinit var appLauncher: AppLauncher

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var sessionRepository: SessionRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var pollingJob: Job? = null
    private var state: SessionState? = null
    private var startTime: Instant? = null

    companion object {
        const val ACTION_START = "com.lawrathod.fastfeed.action.START_SESSION"
        const val ACTION_STOP = "com.lawrathod.fastfeed.action.STOP_SESSION"
        const val ACTION_SWITCH = "com.lawrathod.fastfeed.action.SWITCH"
        const val ACTION_PAUSE = "com.lawrathod.fastfeed.action.PAUSE"
        const val ACTION_END = "com.lawrathod.fastfeed.action.END"
        const val EXTRA_CONFIG = "extra_config"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val config = extractConfig(intent)
                if (config != null) {
                    startSession(config)
                }
            }
            ACTION_SWITCH -> advance()
            ACTION_PAUSE -> togglePause()
            ACTION_END, ACTION_STOP -> endSession()
        }
        return START_NOT_STICKY
    }

    private fun extractConfig(intent: Intent): FeedConfig? {
        val extras = intent.extras ?: return null
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            BundleCompat.getParcelable(extras, EXTRA_CONFIG, FeedConfig::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_CONFIG)
        }
    }

    private fun startSession(config: FeedConfig) {
        startTime = Instant.now()
        state = SessionState(config = config)

        val firstApp = config.apps.firstOrNull()
        val notification = notificationHelper.buildSessionNotification(
            appName = firstApp?.label ?: getString(com.lawrathod.fastfeed.R.string.app_name),
            remainingSeconds = firstApp?.budgetSeconds ?: 0,
            isPaused = false
        )
        ServiceCompat.startForeground(
            this,
            NotificationHelper.NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
        startPolling()
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = serviceScope.launch {
            while (isActive) {
                delay(1000)
                tick()
            }
        }
    }

    private fun tick() {
        val currentState = state ?: return
        if (currentState.isPaused) {
            // Still update notification to reflect paused state clearly.
            updateNotification(currentState)
            return
        }

        val foreground = appUsageTracker.getForegroundApp()
        val currentApp = currentState.currentApp ?: return

        val nextState = when {
            foreground == currentApp.packageName -> {
                val elapsed = currentState.appElapsedSeconds[currentApp.packageName] ?: 0
                currentState.copy(
                    appElapsedSeconds = currentState.appElapsedSeconds + (currentApp.packageName to elapsed + 1)
                )
            }
            foreground != null && currentState.config.apps.any { it.packageName == foreground } -> {
                val newIndex = currentState.config.apps.indexOfFirst { it.packageName == foreground }
                currentState.copy(currentIndex = newIndex, isPaused = false)
            }
            else -> {
                // Not in any feed app: timer is effectively paused.
                currentState.copy(isPaused = true)
            }
        }

        state = nextState
        updateNotification(nextState)
    }

    private fun updateNotification(state: SessionState) {
        val app = state.currentApp ?: return
        val remaining = state.remainingSeconds(app.packageName)
        val notification = notificationHelper.buildSessionNotification(
            appName = app.label,
            remainingSeconds = remaining,
            isPaused = state.isPaused
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NotificationHelper.NOTIFICATION_ID, notification)
    }

    private fun advance() {
        val currentState = state ?: return
        val nextIndex = currentState.currentIndex + 1
        if (nextIndex >= currentState.config.apps.size) {
            endSession()
            return
        }
        val nextApp = currentState.config.apps[nextIndex]
        state = currentState.copy(
            currentIndex = nextIndex,
            isPaused = false
        )
        updateNotification(state!!)
        appLauncher.launch(nextApp.packageName)
    }

    private fun togglePause() {
        state = state?.copy(isPaused = !(state?.isPaused ?: false))
        state?.let { updateNotification(it) }
    }

    private fun endSession() {
        serviceScope.launch {
            val currentState = state ?: run {
                stopAndCleanup()
                return@launch
            }
            sessionRepository.saveSession(
                startedAt = startTime ?: Instant.now(),
                endedAt = Instant.now(),
                appUsage = currentState.appElapsedSeconds.mapValues { it.value.toLong() }
            )
            stopAndCleanup()
        }
    }

    private fun stopAndCleanup() {
        pollingJob?.cancel()
        serviceScope.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        pollingJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }
}
