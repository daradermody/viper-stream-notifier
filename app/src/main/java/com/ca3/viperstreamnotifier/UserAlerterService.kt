package com.ca3.viperstreamnotifier

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.ServiceCompat
import androidx.core.net.toUri


const val ACTION_DISMISS_NOTIFICATION = "com.ca3.viperstreamnotifier.ACTION_DISMISS_NOTIFICATION"
const val ACTION_OPEN_STREAM = "com.ca3.viperstreamnotifier.ACTION_OPEN_STREAM"

class UserAlerterService : Service() {
    var ringtone: Ringtone? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action === ACTION_DISMISS_NOTIFICATION) {
            if (intent.getBooleanExtra("detach", false)) {
                stopForeground(STOP_FOREGROUND_DETACH)
            }
            stopSelf()
        } else if (intent?.action === ACTION_OPEN_STREAM) {
            val streamId = intent.getStringExtra("streamId")
            val clickNotificationIntent = Intent(Intent.ACTION_VIEW, "vnd.youtube:$streamId".toUri())
            clickNotificationIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(clickNotificationIntent)
            stopSelf()
        } else {
            val streamId = intent?.getStringExtra("streamId")
            startForeground(streamId)
            stopRingtone()
            startRingtone()
            setupScreenOffReceiver()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterReceiver(screenOffReceiver)
        stopRingtone()
        super.onDestroy()
    }

    private fun startForeground(streamId: String?) {
        val clickNotificationIntent = Intent(this, UserAlerterService::class.java)
            .setAction(ACTION_OPEN_STREAM)
            .putExtra("streamId", streamId)
        val dismissNotificationIntent = Intent(this, UserAlerterService::class.java)
            .setAction(ACTION_DISMISS_NOTIFICATION)

        val notification = Notification.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("Viper is streaming")
            .setContentText("Francis Higgins is live on YouTube!")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setCategory(Notification.CATEGORY_SOCIAL)
            .setContentIntent(PendingIntent.getService(this, 0, clickNotificationIntent, PendingIntent.FLAG_IMMUTABLE))
            .setDeleteIntent(PendingIntent.getService(this, 1, dismissNotificationIntent, PendingIntent.FLAG_IMMUTABLE))
            .build()
        ServiceCompat.startForeground(this, 1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
    }

    private fun startRingtone() {
        val notificationUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(this, notificationUri)
        ringtone?.play()

        val vibrator = getSystemService(Vibrator::class.java)
        vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 1000, 2000), 1))
    }

    private fun setupScreenOffReceiver() {
        val intentFilter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        intentFilter.priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        registerReceiver(screenOffReceiver, intentFilter)
    }

    private fun stopRingtone() {
        val vibrator = getSystemService(Vibrator::class.java)
        vibrator.cancel()
        ringtone?.stop()
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }
}

private val screenOffReceiver: BroadcastReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent) {
        if (Intent.ACTION_SCREEN_OFF == intent.getAction()) {
            val dismissNotificationIntent = Intent(context, UserAlerterService::class.java)
                .setAction(ACTION_DISMISS_NOTIFICATION)
                .putExtra("detach", true)
            context?.startService(dismissNotificationIntent)
        }
    }
}
