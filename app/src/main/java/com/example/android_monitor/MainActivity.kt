package com.example.android_monitor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private var isServiceRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)

        // Check if service is running (simplified - in production use ServiceConnection)
        updateServiceStatus()

        startButton.setOnClickListener {
            startAgentService()
        }

        stopButton.setOnClickListener {
            stopAgentService()
        }

        // Note: Auto-start is removed to prevent foreground service restrictions
        // User should manually start the service using the button
    }

    private fun startAgentService() {
        val intent = Intent(this, AgentService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        isServiceRunning = true
        updateServiceStatus()
    }

    private fun stopAgentService() {
        val intent = Intent(this, AgentService::class.java)
        stopService(intent)
        isServiceRunning = false
        updateServiceStatus()
    }

    private fun updateServiceStatus() {
        if (isServiceRunning) {
            statusText.text = "Agent Status: Running ✓"
            statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            startButton.isEnabled = false
            stopButton.isEnabled = true
        } else {
            statusText.text = "Agent Status: Stopped"
            statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            startButton.isEnabled = true
            stopButton.isEnabled = false
        }
    }
}


