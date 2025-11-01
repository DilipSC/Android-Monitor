# Android Monitor Agent (AM-2)

A telemetry monitoring system that collects device events from Android devices and sends them to a FastAPI server for analysis.

## 📱 Project Overview

This project consists of two components:

1. **Android Agent App** - Monitors and collects telemetry data from Android devices
2. **FastAPI Server** - Receives and stores telemetry data in PostgreSQL

### What it monitors:

- **Camera Availability** - Tracks when cameras become available/unavailable
- **System Logs** - Collects logcat output for analysis
- **File Descriptors** - Scans `/proc` for camera-related file handles (requires root)

## 🏗️ Architecture

```
Android Device                    FastAPI Server                PostgreSQL
┌─────────────┐                  ┌──────────────┐              ┌──────────┐
│             │                  │              │              │          │
│  Agent App  │──[Events]──>     │  /ingest     │──[Store]──> │ Database │
│             │   (JSON files)   │   Endpoint   │              │          │
│             │                  │              │              │          │
└─────────────┘                  └──────────────┘              └──────────┘
```

## 🚀 Setup Instructions

### Android App Setup

1. **Build the app:**
   ```bash
   ./gradlew assembleDebug
   ```

2. **Install on device:**
   ```bash
   ./gradlew installDebug
   ```
   Or manually install `app/build/outputs/apk/debug/app-debug.apk`

3. **Grant permissions:**
   - Camera permission (for monitoring)
   - Storage permission (for saving events)

### Server Setup

1. **Install dependencies:**
   ```bash
   cd server
   pip install -r requirements.txt
   ```

2. **Create `.env` file:**
   ```env
   API_KEY=your_api_key_here
   DATABASE_URL=postgresql://user:password@host:port/database?sslmode=require
   ```

3. **Run the server:**
   ```bash
   python server.py
   ```
   Or with uvicorn:
   ```bash
   uvicorn server:app --host 0.0.0.0 --port 8000
   ```

## 📊 How It Works

### Android Agent Flow:

1. **AgentService** starts as a foreground service
2. **CameraMonitor** listens for camera availability changes
3. **LogcatCollector** continuously reads system logs
4. **ProcFdScanner** (runs once, requires root) scans for camera file descriptors
5. Events are saved locally as JSON files with device metadata
6. **UploaderWorker** uploads batches every 15 minutes to the server

### Event Structure:

Each event includes:
```json
{
  "device_id": "hashed_device_id",
  "os_version": "Android 13 (API 33)",
  "app_package": "com.example.android_monitor",
  "event_type": "camera_available",
  "timestamp": "2024-01-01T12:00:00Z",
  "camera_id": "0",
  ...
}
```

### Server Endpoint:

**POST `/ingest`**
- **Headers:** `Authorization: Bearer <API_KEY>`
- **Body:** Multipart form with JSON files
- **Response:** `{"status": "ok", "inserted": <count>}`

## 🎯 Features

### MainActivity
- Start/Stop agent service
- View service status
- Auto-starts service on launch (optional)

### AgentService
- Runs as foreground service (with notification)
- Coordinates all monitoring components
- Schedules periodic uploads

### Monitoring Components
- **CameraMonitor** - Real-time camera state tracking
- **LogcatCollector** - Continuous log collection
- **ProcFdScanner** - Root-level file descriptor scanning

### Data Collection
- **StorageManager** - Local event storage
- **DeviceInfo** - Device identification utilities
- **UploaderWorker** - Batch upload to server

## 🔧 Configuration

### Server URL and API Key

Edit `app/src/main/java/com/example/android_monitor/UploadClient.kt`:
```kotlin
private val SERVER_URL = "https://your-server.com/ingest"
private val API_KEY = "your_api_key_here"
```

### Upload Frequency

Edit `app/src/main/java/com/example/android_monitor/AgentService.kt`:
```kotlin
PeriodicWorkRequestBuilder<UploaderWorker>(15, TimeUnit.MINUTES) // Change 15 to your interval
```

## 📝 Database Schema

The server expects a PostgreSQL table:
```sql
CREATE TABLE events (
    id SERIAL PRIMARY KEY,
    device_id VARCHAR(255),
    os_version VARCHAR(255),
    app_package VARCHAR(255),
    event_type VARCHAR(255),
    event_data JSONB,
    created_at TIMESTAMP DEFAULT NOW()
);
```

## 🔒 Security Notes

- API key authentication required for uploads
- Device IDs are hashed for privacy
- Events stored locally before upload
- HTTPS recommended for production

## 🛠️ Troubleshooting

### Device not connecting
- Enable USB debugging on device
- Authorize the computer when prompted
- Check `adb devices` output

### Service not starting
- Grant required permissions
- Check notification channels are enabled
- View logs: `adb logcat | grep AgentService`

### Upload failures
- Verify server is running
- Check API key matches server `.env`
- Verify network connectivity
- Check server logs for errors

## 📦 Dependencies

### Android App
- Kotlin Coroutines
- AndroidX WorkManager
- OkHttp
- Material Components

### Server
- FastAPI
- PostgreSQL (psycopg2)
- Python-dotenv
- Uvicorn

## 📄 License

[Your License Here]

