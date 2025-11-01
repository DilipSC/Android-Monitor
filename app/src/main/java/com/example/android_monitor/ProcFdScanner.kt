package com.example.android_monitor

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant

object ProcFdScanner {
    suspend fun scan(storage: StorageManager) = withContext(Dispatchers.IO) {
        try {
            val proc = File("/proc")
            val cameraEvents = JSONArray()
            proc.listFiles { f -> f.isDirectory && f.name.all { it.isDigit() } }?.forEach { pidDir ->
                val fdDir = File(pidDir, "fd")
                if (!fdDir.exists()) return@forEach
                fdDir.listFiles()?.forEach { fd ->
                    try {
                        val target = fd.canonicalPath // may not resolve symlink without root; alternative: readlink via Runtime
                        // Quick heuristic: fd names showing /dev/video or media-async camera device may be present
                        if (target.contains("video") || target.contains("camera")) {
                            val evt = JSONObject().apply {
                                put("timestamp", Instant.now().toString())
                                put("event_type", "fd_camera_detected")
                                put("pid", pidDir.name.toInt())
                                put("fd", fd.name)
                                put("target", target)
                            }
                            cameraEvents.put(evt)
                        }
                    } catch (_: Exception) { }
                }
            }
            if (cameraEvents.length() > 0) {
                val wrapper = JSONObject().apply {
                    put("timestamp", Instant.now().toString())
                    put("event_type", "proc_fd_scan_result")
                    put("results", cameraEvents)
                }
                storage.saveEvent(wrapper)
            }
        } catch (e: Exception) {
            Log.e("ProcFdScanner", "scan failed: ${e.message}")
        }
    }
}
