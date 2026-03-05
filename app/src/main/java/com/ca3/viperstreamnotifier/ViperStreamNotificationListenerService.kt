package com.ca3.viperstreamnotifier

import android.app.Notification
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification


class ViperStreamNotificationListenerService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        val title = sbn.notification.extras
            .getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()
            ?.trim()

        if (pkg == "com.google.android.youtube" && title == "🔴 Francis Higgins") {
            val intent = Intent(this, UserAlerterService::class.java)
            intent.putExtra("streamId", sbn.notification.extras.getString("chime.slot_key"))
            applicationContext.startForegroundService(intent)
        }
    }
}