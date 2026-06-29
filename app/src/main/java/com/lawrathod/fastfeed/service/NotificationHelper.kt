package com.lawrathod.fastfeed.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.lawrathod.fastfeed.MainActivity
import com.lawrathod.fastfeed.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Builds and updates the persistent notification shown during an active session.
 */
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID = "fastfeed_session"
        const val NOTIFICATION_ID = 1
    }

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_description)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Builds the persistent session notification.
     *
     * @param appName Display name of the currently active feed app.
     * @param remainingSeconds Seconds remaining in the current app's budget. Negative values
     *                         indicate overtime.
     * @param isPaused Whether the session timer is currently paused.
     */
    fun buildSessionNotification(
        appName: String,
        remainingSeconds: Int,
        isPaused: Boolean
    ): Notification {
        val content = when {
            isPaused -> context.getString(
                R.string.notification_content_paused,
                appName
            )
            remainingSeconds < 0 -> context.getString(
                R.string.notification_content_overtime,
                appName,
                formatTime(remainingSeconds)
            )
            else -> context.getString(
                R.string.notification_content_active,
                appName,
                formatTime(remainingSeconds)
            )
        }

        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(content)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, context.getString(R.string.notification_action_switch), createActionIntent(FeedSessionService.ACTION_SWITCH))
            .addAction(0, context.getString(R.string.notification_action_pause), createActionIntent(FeedSessionService.ACTION_PAUSE))
            .addAction(0, context.getString(R.string.notification_action_end), createActionIntent(FeedSessionService.ACTION_END))
            .build()
    }

    private fun createActionIntent(action: String): PendingIntent {
        val intent = Intent(context, FeedSessionService::class.java).setAction(action)
        return PendingIntent.getService(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun formatTime(totalSeconds: Int): String {
        val abs = kotlin.math.abs(totalSeconds)
        val minutes = abs / 60
        val seconds = abs % 60
        return String.format("%d:%02d", minutes, seconds)
    }
}
