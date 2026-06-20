package com.smscodereader.util

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Detect Shizuku and Magisk availability for enhanced service keep-alive.
 */
object RootHelper {

    private const val TAG = "RootHelper"

    fun isShizukuAvailable(context: Context): Boolean {
        return try {
            val packageManager = context.packageManager
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo("moe.shizuku.privileged.api", PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            }
            Log.d(TAG, "Shizuku is installed")
            true
        } catch (e: PackageManager.NameNotFoundException) {
            Log.d(TAG, "Shizuku is not installed")
            false
        }
    }

    fun isMagiskAvailable(context: Context): Boolean {
        return try {
            // Check for Magisk Manager (com.topjohnwu.magisk)
            val packageManager = context.packageManager
            val magiskPackages = listOf("com.topjohnwu.magisk", "io.github.vvb2060.magisk")
            for (pkg in magiskPackages) {
                try {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.getPackageInfo(pkg, 0)
                    }
                    Log.d(TAG, "Magisk is installed ($pkg)")
                    return true
                } catch (e: PackageManager.NameNotFoundException) {
                    // continue checking next package
                }
            }
            false
        } catch (e: Exception) {
            Log.d(TAG, "Error checking Magisk: ${e.message}")
            false
        }
    }

    fun isShizukuRunning(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", "ls /data/local/tmp/shizuku 2>/dev/null"))
            val result = process.waitFor()
            result == 0
        } catch (e: Exception) {
            false
        }
    }
}
