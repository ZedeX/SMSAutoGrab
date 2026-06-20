package com.smscodereader.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.util.Log
import com.smscodereader.service.SmsMonitorService
import com.smscodereader.util.ClipboardHelper
import com.smscodereader.util.CodeExtractor
import com.smscodereader.util.Prefs
import com.smscodereader.data.CodeHistory
import com.smscodereader.data.CodeHistoryDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsReceiver"
        const val ACTION_CODE_RECEIVED = "com.smscodereader.CODE_RECEIVED"
        const val EXTRA_CODE = "extra_code"
        const val EXTRA_SENDER = "extra_sender"
        const val EXTRA_MESSAGE = "extra_message"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        if (!Prefs.isServiceEnabled(context)) {
            Log.d(TAG, "Service not enabled, ignoring SMS")
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val sb = StringBuilder()
        var sender: String? = null

        for (smsMessage in messages) {
            if (sender == null) {
                sender = smsMessage.displayOriginatingAddress
            }
            sb.append(smsMessage.messageBody)
        }

        val body = sb.toString()
        sender = sender ?: "Unknown"

        Log.d(TAG, "SMS received from $sender: $body")

        // Extract verification code
        val code = CodeExtractor.extractCode(body)
        if (code != null) {
            Log.i(TAG, "Verification code extracted: $code from $sender")

            val appContext = context.applicationContext

            // Copy to clipboard
            ClipboardHelper.copyCode(appContext, code)

            // Save to history
            saveToHistory(appContext, sender, code, body)

            // Notify service to show notification
            val serviceIntent = Intent(appContext, SmsMonitorService::class.java).apply {
                action = SmsMonitorService.ACTION_CODE_RECEIVED
                putExtra(EXTRA_CODE, code)
                putExtra(EXTRA_SENDER, sender)
                putExtra(EXTRA_MESSAGE, body)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appContext.startForegroundService(serviceIntent)
            } else {
                appContext.startService(serviceIntent)
            }

            // Broadcast for UI update
            val broadcastIntent = Intent(ACTION_CODE_RECEIVED).apply {
                putExtra(EXTRA_CODE, code)
                putExtra(EXTRA_SENDER, sender)
            }
            appContext.sendBroadcast(broadcastIntent)
        }
    }

    private fun saveToHistory(context: Context, sender: String, code: String, body: String) {
        val history = CodeHistory(
            sender = sender,
            code = code,
            message = body,
            timestamp = System.currentTimeMillis()
        )
        CoroutineScope(Dispatchers.IO).launch {
            try {
                CodeHistoryDatabase.getInstance(context)
                    .codeHistoryDao()
                    .insert(history)
                Log.d(TAG, "Code history saved: $code")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save code history", e)
            }
        }
    }
}
