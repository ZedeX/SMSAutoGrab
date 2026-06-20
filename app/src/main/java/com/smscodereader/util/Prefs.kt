package com.smscodereader.util

import android.content.Context
import android.content.SharedPreferences

object Prefs {

    private const val NAME = "sms_code_reader_prefs"
    private const val KEY_SERVICE_ENABLED = "service_enabled"
    private const val KEY_CLIPBOARD_DURATION = "clipboard_duration"
    private const val KEY_SHOW_TOAST = "show_toast"
    private const val KEY_SHOW_NOTIFICATION = "show_notification"
    private const val KEY_AUTO_FILL = "auto_fill"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
    }

    fun isServiceEnabled(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_SERVICE_ENABLED, false)
    }

    fun setServiceEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SERVICE_ENABLED, enabled).apply()
    }

    fun getClipboardDuration(context: Context): Int {
        return prefs(context).getInt(KEY_CLIPBOARD_DURATION, 300)
    }

    fun setClipboardDuration(context: Context, seconds: Int) {
        prefs(context).edit().putInt(KEY_CLIPBOARD_DURATION, seconds).apply()
    }

    fun isShowToast(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_SHOW_TOAST, true)
    }

    fun setShowToast(context: Context, show: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_TOAST, show).apply()
    }

    fun isShowNotification(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_SHOW_NOTIFICATION, true)
    }

    fun setShowNotification(context: Context, show: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_NOTIFICATION, show).apply()
    }

    fun isAutoFill(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_AUTO_FILL, false)
    }

    fun setAutoFill(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_FILL, enabled).apply()
    }
}
