package com.lawrathod.fastfeed.service

import android.app.Service
import android.content.Intent
import android.os.IBinder

/**
 * Placeholder for the foreground session service.
 *
 * Task 8 will expand this into a full service that owns the session timer,
 * polls UsageStatsManager, and coordinates app switches. The action constants
 * below are used by NotificationHelper so that both tasks compile independently.
 */
class FeedSessionService : Service() {

    companion object {
        const val ACTION_SWITCH = "com.lawrathod.fastfeed.action.SWITCH"
        const val ACTION_PAUSE = "com.lawrathod.fastfeed.action.PAUSE"
        const val ACTION_END = "com.lawrathod.fastfeed.action.END"
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
