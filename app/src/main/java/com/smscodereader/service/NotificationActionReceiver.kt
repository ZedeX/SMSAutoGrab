package com.smscodereader.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.smscodereader.util.ClipboardHelper

class NotificationActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_COPY_CODE = "com.smscodereader.ACTION_COPY_CODE"
        const val EXTRA_CODE = "extra_code"
        private const val TAG = "NotificationAction"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_COPY_CODE -> {
                val code = intent.getStringExtra(EXTRA_CODE)
                if (code != null) {
                    ClipboardHelper.copyCode(context, code)
                    Log.d(TAG, "Code copied from notification: $code")
                }
            }
        }
    }
}
