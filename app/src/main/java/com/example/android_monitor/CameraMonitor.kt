package com.example.android_monitor

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.HandlerThread
import org.json.JSONObject
import java.time.Instant

class CameraMonitor(private val ctx: Context, private val storage: StorageManager) {
    private val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val handlerThread = HandlerThread("CameraMon").apply { start() }
    private val handler = Handler(handlerThread.looper)

    private val callback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraAvailable(cameraId: String) {
            val event = JSONObject().apply {
                put("timestamp", Instant.now().toString())
                put("event_type", "camera_available")
                put("camera_id", cameraId)
            }
            storage.saveEvent(event)
        }

        override fun onCameraUnavailable(cameraId: String) {
            val event = JSONObject().apply {
                put("timestamp", Instant.now().toString())
                put("event_type", "camera_unavailable")
                put("camera_id", cameraId)
            }
            storage.saveEvent(event)
        }
    }

    fun start() {
        cm.registerAvailabilityCallback(callback, handler)
    }
    fun stop() {
        cm.unregisterAvailabilityCallback(callback)
        handlerThread.quitSafely()
    }
}
