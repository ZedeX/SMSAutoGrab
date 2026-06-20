package com.smscodereader.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.smscodereader.R

object ClipboardHelper {

    private const val TAG = "ClipboardHelper"
    private val handler = Handler(Looper.getMainLooper())
    private var clearRunnable: Runnable? = null

    /**
     * Copy verification code to clipboard and schedule auto-clear.
     */
    fun copyCode(context: Context, code: String) {
        val appContext = context.applicationContext
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("verification_code", code)
        clipboard.setPrimaryClip(clip)
        Log.d(TAG, "Code copied to clipboard: $code")

        // Show toast if enabled
        if (Prefs.isShowToast(appContext)) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.code_copied, code),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Schedule clipboard clear
        scheduleClear(appContext, code)
    }

    private fun scheduleClear(context: Context, code: String) {
        // Cancel previous clear task
        clearRunnable?.let { handler.removeCallbacks(it) }

        val durationSeconds = Prefs.getClipboardDuration(context)
        val durationMs = durationSeconds * 1000L

        clearRunnable = Runnable {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Android 13+: cannot read clipboard in background, just overwrite
                clipboard.setPrimaryClip(ClipData.newPlainText("cleared", " "))
                Log.d(TAG, "Clipboard overwritten after ${durationSeconds}s (Android 13+)")
            } else {
                val currentClip = clipboard.primaryClip
                if (currentClip != null && currentClip.itemCount > 0) {
                    val currentText = currentClip.getItemAt(0).text?.toString()
                    if (currentText == code) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("cleared", " "))
                        Log.d(TAG, "Clipboard cleared after ${durationSeconds}s")
                    }
                }
            }
            clearRunnable = null
        }

        handler.postDelayed(clearRunnable!!, durationMs)
        Log.d(TAG, "Clipboard will be cleared in ${durationSeconds}s")
    }
}
