package com.example.android_monitor

import android.util.Log
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.Instant

class LogcatCollector(private val storage: StorageManager) {
    private var job: Job? = null

    fun start() {
        job = CoroutineScope(Dispatchers.IO).launch {
            try {
                // root or platform-signed required for full logcat; else limited logs.
                val proc = ProcessBuilder("logcat", "-v", "time").redirectErrorStream(true).start()
                val reader = BufferedReader(InputStreamReader(proc.inputStream))
                var line: String?
                while (isActive) {
                    line = reader.readLine() ?: break
                    val evt = JSONObject().apply {
                        put("timestamp", Instant.now().toString())
                        put("event_type", "logcat_line")
                        put("line", line)
                    }
                    storage.saveEvent(evt)
                }
            } catch (e: Exception) {
                Log.e("LogcatCollector", "failed: ${e.message}")
            }
        }
    }

    fun stop() {
        job?.cancel()
    }
}
