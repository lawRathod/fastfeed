package com.lawrathod.fastfeed.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.os.BundleCompat
import com.lawrathod.fastfeed.R
import com.lawrathod.fastfeed.data.local.SessionStateDataSource
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.SessionState
import com.lawrathod.fastfeed.data.repository.SessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.concurrent.atomic.AtomicReference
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

    @Inject
    lateinit var sessionStateDataSource: SessionStateDataSource

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var pollingJob: Job? = null
    private val stateRef = AtomicReference<SessionState?>(null)
    private var startTime: Instant? = null
    private var persistenceJob: Job? = null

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
        // Ignore duplicate start requests while a session is already active.
        if (stateRef.get() != null) return

        startTime = Instant.now()
        stateRef.set(SessionState(config = config))

        val firstApp = config.apps.firstOrNull()
        val notification = notificationHelper.buildSessionNotification(
            appName = firstApp?.label ?: getString(R.string.app_name),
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
        startPersistence()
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

    private fun startPersistence() {
        persistenceJob?.cancel()
        persistenceJob = serviceScope.launch {
            while (isActive) {
                delay(10_000)
                persistCurrentState()
            }
        }
    }

    private suspend fun persistCurrentState() {
        sessionStateDataSource.saveSessionState(stateRef.get())
    }

    private fun tick() {
        val currentState = stateRef.get() ?: return
        val currentApp = currentState.currentApp ?: return

        val foreground = appUsageTracker.getForegroundApp()
        val isInFeedApp = foreground != null &&
            currentState.config.apps.any { it.packageName == foreground }

        // User-initiated pause takes precedence; otherwise pause when not in a feed app.
        val effectivePaused = currentState.isPaused || !isInFeedApp

        val nextState = when {
            !isInFeedApp -> currentState
            currentState.isPaused -> currentState
            foreground == currentApp.packageName -> {
                val elapsed = currentState.appElapsedSeconds[currentApp.packageName] ?: 0
                currentState.copy(
                    appElapsedSeconds = currentState.appElapsedSeconds + (currentApp.packageName to elapsed + 1)
                )
            }
            else -> {
                val newIndex = currentState.config.apps.indexOfFirst { it.packageName == foreground }
                currentState.copy(currentIndex = newIndex)
            }
        }

        stateRef.set(nextState)
        updateNotification(nextState, effectivePaused)
    }

    private fun updateNotification(state: SessionState, effectivePaused: Boolean) {
        val app = state.currentApp ?: return
        val remaining = state.remainingSeconds(app.packageName)
        val notification = notificationHelper.buildSessionNotification(
            appName = app.label,
            remainingSeconds = remaining,
            isPaused = effectivePaused
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NotificationHelper.NOTIFICATION_ID, notification)
    }

    private fun advance() {
        val currentState = stateRef.get() ?: return
        val nextIndex = currentState.currentIndex + 1
        if (nextIndex >= currentState.config.apps.size) {
            endSession()
            return
        }
        val nextApp = currentState.config.apps[nextIndex]
        val updatedState = currentState.copy(
            currentIndex = nextIndex,
            isPaused = false
        )
        stateRef.set(updatedState)
        updateNotification(updatedState, effectivePaused = false)
        appLauncher.launch(nextApp.packageName)
    }

    private fun togglePause() {
        val currentState = stateRef.get() ?: return
        val updatedState = currentState.copy(isPaused = !currentState.isPaused)
        stateRef.set(updatedState)
        val foreground = appUsageTracker.getForegroundApp()
        val isInFeedApp = foreground != null &&
            updatedState.config.apps.any { it.packageName == foreground }
        updateNotification(updatedState, effectivePaused = updatedState.isPaused || !isInFeedApp)
    }

    private fun endSession() {
        serviceScope.launch {
            withContext(NonCancellable) {
                stateRef.get()?.let { currentState ->
                    sessionRepository.saveSession(
                        startedAt = startTime ?: Instant.now(),
                        endedAt = Instant.now(),
                        appUsage = currentState.appElapsedSeconds.mapValues { it.value.toLong() },
                        appBudgets = currentState.config.apps.associate { it.packageName to it.budgetSeconds }
                    )
                }
                sessionStateDataSource.clearSessionState()
            }
            stopAndCleanup()
        }
    }

    private fun stopAndCleanup() {
        pollingJob?.cancel()
        persistenceJob?.cancel()
        serviceScope.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        pollingJob?.cancel()
        persistenceJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }
}
