package com.example.android_monitor

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.security.MessageDigest

object DeviceInfo {
    /**
     * Get unique device ID (Android ID hashed for privacy)
     */
    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"
        
        // Hash the Android ID for better privacy
        return sha256(androidId).take(16)
    }

    /**
     * Get OS version string
     */
    fun getOsVersion(): String {
        return "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    }

    /**
     * Get app package name
     */
    fun getAppPackage(context: Context): String {
        return context.packageName
    }

    /**
     * Helper function to create SHA-256 hash
     */
    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

