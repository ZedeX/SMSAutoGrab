package com.smscodereader.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.smscodereader.R
import com.smscodereader.util.Prefs
import com.smscodereader.util.RootHelper

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings_title)

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.settings_container, SettingsFragment())
            .commit()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    class SettingsFragment : PreferenceFragmentCompat() {

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            val context = preferenceManager.context
            val screen = preferenceManager.createPreferenceScreen(context)

            // Clipboard duration
            ListPreference(context).apply {
                key = "clipboard_duration"
                title = getString(R.string.pref_clipboard_duration)
                summary = getString(R.string.pref_clipboard_duration_summary)
                entries = resources.getStringArray(R.array.clipboard_duration_entries)
                entryValues = resources.getStringArray(R.array.clipboard_duration_values)
                setDefaultValue("300")
                setOnPreferenceChangeListener { _, newValue ->
                    Prefs.setClipboardDuration(context, (newValue as String).toIntOrNull() ?: 300)
                    true
                }
                screen.addPreference(this)
            }

            // Show toast
            SwitchPreferenceCompat(context).apply {
                key = "key_show_toast"
                title = getString(R.string.pref_show_toast)
                summary = getString(R.string.pref_show_toast_summary)
                setDefaultValue(true)
                setOnPreferenceChangeListener { _, newValue ->
                    Prefs.setShowToast(context, newValue as Boolean)
                    true
                }
                screen.addPreference(this)
            }

            // Show notification
            SwitchPreferenceCompat(context).apply {
                key = "key_show_notification"
                title = getString(R.string.pref_show_notification)
                summary = getString(R.string.pref_show_notification_summary)
                setDefaultValue(true)
                setOnPreferenceChangeListener { _, newValue ->
                    Prefs.setShowNotification(context, newValue as Boolean)
                    true
                }
                screen.addPreference(this)
            }

            // Auto-fill
            SwitchPreferenceCompat(context).apply {
                key = "key_auto_fill"
                title = getString(R.string.pref_auto_fill)
                summary = getString(R.string.pref_auto_fill_summary)
                setDefaultValue(false)
                setOnPreferenceChangeListener { _, newValue ->
                    Prefs.setAutoFill(context, newValue as Boolean)
                    true
                }
                screen.addPreference(this)
            }

            // Permission guide
            Preference(context).apply {
                title = getString(R.string.pref_permission_guide)
                summary = getString(R.string.pref_permission_guide_summary)
                setOnPreferenceClickListener {
                    startActivity(Intent(context, PermissionGuideActivity::class.java))
                    true
                }
                screen.addPreference(this)
            }

            // Compatibility (Xiaomi)
            Preference(context).apply {
                title = getString(R.string.pref_compatibility)
                summary = getString(R.string.pref_compatibility_summary)
                setOnPreferenceClickListener {
                    openXiaomiCompatibility()
                    true
                }
                screen.addPreference(this)
            }

            // Shizuku status
            Preference(context).apply {
                title = getString(R.string.pref_shizuku)
                val available = RootHelper.isShizukuAvailable(context)
                summary = if (available) getString(R.string.shizuku_available) else getString(R.string.shizuku_unavailable)
                screen.addPreference(this)
            }

            // Magisk status
            Preference(context).apply {
                title = getString(R.string.pref_magisk)
                val available = RootHelper.isMagiskAvailable(context)
                summary = if (available) getString(R.string.magisk_available) else getString(R.string.magisk_unavailable)
                screen.addPreference(this)
            }

            preferenceScreen = screen
        }

        private fun openXiaomiCompatibility() {
            try {
                val intent = Intent().apply {
                    component = android.content.ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity"
                    )
                }
                startActivity(intent)
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${requireContext().packageName}")
                }
                startActivity(intent)
            }
        }
    }
}
