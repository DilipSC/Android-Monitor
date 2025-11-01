package com.example.android_monitor

import android.content.Context
import java.io.File
import java.time.Instant

class StorageManager(private val ctx: Context) {
    private val dir = File(ctx.filesDir, "events").apply { if(!exists()) mkdirs() }

    fun saveEvent(json: org.json.JSONObject) {
        // Add device metadata to all events (required by server)
        json.put("device_id", DeviceInfo.getDeviceId(ctx))
        json.put("os_version", DeviceInfo.getOsVersion())
        json.put("app_package", DeviceInfo.getAppPackage(ctx))
        
        val name = "evt-${Instant.now().epochSecond}-${System.nanoTime()}.json"
        File(dir, name).writeText(json.toString())
    }

    fun collectBatch(maxItems: Int = 50): List<File> {
        return dir.listFiles()?.sortedBy { it.name }?.take(maxItems) ?: emptyList()
    }

    fun removeFiles(files: List<File>) {
        files.forEach { it.delete() }
    }
}
