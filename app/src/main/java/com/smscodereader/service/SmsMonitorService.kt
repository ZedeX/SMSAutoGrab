package com.smscodereader.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.core.app.NotificationCompat
import com.smscodereader.App
import com.smscodereader.R
import com.smscodereader.receiver.SmsReceiver
import com.smscodereader.ui.MainActivity
import com.smscodereader.util.Prefs

class SmsMonitorService : LifecycleService() {

    companion object {
        private const val TAG = "SmsMonitorService"
        const val ACTION_START = "com.smscodereader.ACTION_START"
        const val ACTION_STOP = "com.smscodereader.ACTION_STOP"
        const val ACTION_CODE_RECEIVED = "com.smscodereader.ACTION_CODE_RECEIVED"
        private const val NOTIFICATION_ID = 1001
        private const val CODE_NOTIFICATION_ID = 2001
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START -> {
                startForegroundNotification()
                Prefs.setServiceEnabled(this, true)
                Log.i(TAG, "Service started")
            }
            ACTION_STOP -> {
                stopSelf()
                Prefs.setServiceEnabled(this, false)
                Log.i(TAG, "Service stopped")
            }
            ACTION_CODE_RECEIVED -> {
                // Must call startForeground() before 5s on Android 8+
                // when started via startForegroundService()
                startForegroundNotification()
                val code = intent.getStringExtra(SmsReceiver.EXTRA_CODE)
                val sender = intent.getStringExtra(SmsReceiver.EXTRA_SENDER)
                if (code != null) {
                    showCodeNotification(code, sender ?: "Unknown")
                }
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy")
        // Restart if still enabled (killed by system)
        if (Prefs.isServiceEnabled(this)) {
            try {
                val restartIntent = Intent(this, SmsMonitorService::class.java).apply {
                    action = ACTION_START
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(restartIntent)
                } else {
                    startService(restartIntent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to restart service", e)
            }
        }
    }

    private fun startForegroundNotification() {
        val notification = buildMonitorNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildMonitorNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, SmsMonitorService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getForegroundService(
                this, 1, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getService(
                this, 1, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        return NotificationCompat.Builder(this, App.CHANNEL_MONITOR)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(android.R.string.cancel),
                stopPendingIntent
            )
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun showCodeNotification(code: String, sender: String) {
        if (!Prefs.isShowNotification(this)) return

        val copyIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_COPY_CODE
            putExtra(NotificationActionReceiver.EXTRA_CODE, code)
        }
        val copyPendingIntent = PendingIntent.getBroadcast(
            this, code.hashCode(), copyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, App.CHANNEL_CODE)
            .setContentTitle(getString(R.string.code_notification_title))
            .setContentText(getString(R.string.code_notification_text, sender, code))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .addAction(
                android.R.drawable.ic_menu_set_as,
                getString(R.string.code_notification_copy),
                copyPendingIntent
            )
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setSilent(false)
            .build()

        val notificationManager = getSystemService(android.app.NotificationManager::class.java)
        notificationManager.notify(CODE_NOTIFICATION_ID, notification)
    }
}
