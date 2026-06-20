package com.smscodereader.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.smscodereader.util.Prefs

class CodeAutoFillService : AccessibilityService() {

    companion object {
        private const val TAG = "CodeAutoFill"
        private var lastCode: String? = null
        private var lastCodeTime: Long = 0
        private var fillAttemptCount: Int = 0
        private const val MAX_FILL_ATTEMPTS = 3

        fun setLatestCode(code: String) {
            lastCode = code
            lastCodeTime = System.currentTimeMillis()
            fillAttemptCount = 0
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!Prefs.isAutoFill(this)) return

        val code = lastCode
        if (code == null) return

        // Only auto-fill within 30 seconds of receiving the code
        if (System.currentTimeMillis() - lastCodeTime > 30_000) {
            lastCode = null
            return
        }

        // Limit fill attempts to avoid repeated failures
        if (fillAttemptCount >= MAX_FILL_ATTEMPTS) {
            lastCode = null
            return
        }

        if (event.eventType == AccessibilityEvent.TYPE_VIEW_FOCUSED) {
            val node = event.source ?: return
            if (isEditText(node)) {
                fillCode(node, code)
            }
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "AccessibilityService interrupted")
    }

    private fun isEditText(node: AccessibilityNodeInfo): Boolean {
        return node.isEditable ||
                node.className?.toString()?.contains("EditText") == true ||
                node.className?.toString()?.contains("TextInput") == true
    }

    private fun fillCode(node: AccessibilityNodeInfo, code: String) {
        fillAttemptCount++
        val args = android.os.Bundle()
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, code)
        val result = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)

        if (result) {
            Log.i(TAG, "Auto-filled code: $code")
            lastCode = null
        } else {
            node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            Log.d(TAG, "Could not auto-fill via ACTION_SET_TEXT (attempt $fillAttemptCount)")
            if (fillAttemptCount >= MAX_FILL_ATTEMPTS) {
                lastCode = null
            }
        }
    }
}
