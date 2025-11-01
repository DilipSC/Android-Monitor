# Android Monitor Server

FastAPI server that receives and stores telemetry data from Android devices.

## Setup

1. **Install dependencies:**
   ```bash
   pip install -r requirements.txt
   ```

2. **Create `.env` file:**
   ```env
   API_KEY=xNKXPibyCeREwEc3-HfYyorTCqYaps8UEZNkydApYzs
   DATABASE_URL=postgresql://user:password@host:port/database?sslmode=require
   ```

3. **Set up PostgreSQL database:**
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

4. **Run the server:**
   ```bash
   python server.py
   ```
   
   Or with uvicorn directly:
   ```bash
   uvicorn server:app --host 0.0.0.0 --port 8000 --reload
   ```

## API Endpoints

### POST `/ingest`

Receives telemetry events from Android agents.

**Headers:**
- `Authorization: Bearer <API_KEY>`

**Body:**
- Multipart form with JSON files

**Response:**
```json
{
  "status": "ok",
  "inserted": 5
}
```

## Development

The server uses:
- FastAPI for the API framework
- PostgreSQL for data storage
- CORS enabled for Android client access
- Bearer token authentication

