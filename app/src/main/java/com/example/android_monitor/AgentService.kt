package com.example.android_monitor

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.work.*

import java.util.concurrent.TimeUnit

class AgentService : Service() {
    private lateinit var cameraMonitor: CameraMonitor
    private lateinit var logcatCollector: LogcatCollector
    private lateinit var storageManager: StorageManager
    private var isServiceStarted = false

    override fun onCreate() {
        super.onCreate()
        storageManager = StorageManager(applicationContext)
        cameraMonitor = CameraMonitor(applicationContext, storageManager)
        logcatCollector = LogcatCollector(storageManager)
        
        // Create notification channel
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        
        if (!isServiceStarted) {
            // Start foreground notification - must be called within 5 seconds of service start
            try {
                startForeground(1, createNotification())
            } catch (e: Exception) {
                android.util.Log.e("AgentService", "Failed to start foreground: ${e.message}")
                // Continue anyway - service will run as background service
            }
            
            // Start monitoring components
            cameraMonitor.start()
            logcatCollector.start()

            // Schedule periodic uploader every 15 minutes
            val uploadRequest = PeriodicWorkRequestBuilder<UploaderWorker>(15, TimeUnit.MINUTES)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
                "agent_upload",
                ExistingPeriodicWorkPolicy.KEEP,
                uploadRequest
            )

            // Optionally schedule ProcFdScanner only if device is rooted
            val sc = OneTimeWorkRequestBuilder<ProcFdWork>()
                .setInitialDelay(30, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(applicationContext).enqueue(sc)
            
            isServiceStarted = true
        }
        
        return START_STICKY // Restart if killed by system
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraMonitor.stop()
        logcatCollector.stop()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "agent_channel"
            val channel = NotificationChannel(
                channelId,
                "Agent",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Telemetry Agent Service"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val channelId = "agent_channel"
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Telemetry Agent")
            .setContentText("Collecting device telemetry for analysis")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
