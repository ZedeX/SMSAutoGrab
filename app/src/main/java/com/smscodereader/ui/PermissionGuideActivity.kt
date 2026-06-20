package com.smscodereader.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.smscodereader.R
import com.smscodereader.databinding.ActivityPermissionGuideBinding
import com.smscodereader.util.RootHelper

class PermissionGuideActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPermissionGuideBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPermissionGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.permission_guide_title)

        setupPermissionCards()
        setupRootDetection()
    }

    override fun onResume() {
        super.onResume()
        refreshPermissionStates()
    }

    private fun setupPermissionCards() {
        // SMS permission
        binding.cardSms.setOnClickListener {
            requestSmsPermission()
        }

        // Notification permission
        binding.cardNotification.setOnClickListener {
            requestNotificationPermission()
        }

        // Battery optimization
        binding.cardBattery.setOnClickListener {
            requestIgnoreBatteryOptimization()
        }

        // Auto-start (Xiaomi specific)
        binding.cardAutostart.setOnClickListener {
            openXiaomiAutoStart()
        }

        // Accessibility
        binding.cardAccessibility.setOnClickListener {
            openAccessibilitySettings()
        }
    }

    private fun setupRootDetection() {
        val shizukuAvailable = RootHelper.isShizukuAvailable(this)
        val magiskAvailable = RootHelper.isMagiskAvailable(this)

        binding.tvShizukuStatus.text = if (shizukuAvailable) {
            getString(R.string.shizuku_available)
        } else {
            getString(R.string.shizuku_unavailable)
        }
        binding.tvShizukuStatus.setTextColor(
            if (shizukuAvailable) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.darker_gray)
        )

        binding.tvMagiskStatus.text = if (magiskAvailable) {
            getString(R.string.magisk_available)
        } else {
            getString(R.string.magisk_unavailable)
        }
        binding.tvMagiskStatus.setTextColor(
            if (magiskAvailable) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.darker_gray)
        )
    }

    private fun refreshPermissionStates() {
        // SMS
        val hasSms = hasSmsPermission()
        binding.tvSmsStatus.text = if (hasSms) getString(R.string.perm_granted) else getString(R.string.perm_not_granted)
        binding.tvSmsStatus.setTextColor(
            if (hasSms) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.holo_red_dark)
        )

        // Notification
        val hasNotif = hasNotificationPermission()
        binding.tvNotificationStatus.text = if (hasNotif) getString(R.string.perm_granted) else getString(R.string.perm_not_granted)
        binding.tvNotificationStatus.setTextColor(
            if (hasNotif) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.holo_red_dark)
        )

        // Battery optimization
        val isIgnoring = isIgnoringBatteryOptimization()
        binding.tvBatteryStatus.text = if (isIgnoring) getString(R.string.perm_granted) else getString(R.string.perm_not_granted)
        binding.tvBatteryStatus.setTextColor(
            if (isIgnoring) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.holo_red_dark)
        )

        // Accessibility
        val hasA11y = isAccessibilityEnabled()
        binding.tvAccessibilityStatus.text = if (hasA11y) getString(R.string.perm_granted) else getString(R.string.perm_not_granted)
        binding.tvAccessibilityStatus.setTextColor(
            if (hasA11y) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.darker_gray)
        )
    }

    private fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECEIVE_SMS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
    }

    private fun isIgnoringBatteryOptimization(): Boolean {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(packageName)
    }

    private fun requestSmsPermission() {
        requestPermissions(
            arrayOf(android.Manifest.permission.RECEIVE_SMS, android.Manifest.permission.READ_SMS),
            1001
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1002)
        }
    }

    private fun requestIgnoreBatteryOptimization() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$packageName")
        }
        startActivity(intent)
    }

    private fun openXiaomiAutoStart() {
        try {
            // MIUI auto-start settings
            val intent = Intent().apply {
                component = android.content.ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            }
            startActivity(intent)
        } catch (e: Exception) {
            // Fallback to app settings
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
