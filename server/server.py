# server.py
import os
import json
import psycopg2
from fastapi import FastAPI, File, UploadFile, Header, HTTPException, Depends
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv

load_dotenv()

API_KEY = os.getenv("API_KEY")
DATABASE_URL = os.getenv("DATABASE_URL")

app = FastAPI(title="Android Telemetry Ingest API")

# CORS for Android agent
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

def verify_auth(authorization: str = Header(None)):
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Missing Authorization header")
    token = authorization.split(" ")[1]
    if token != API_KEY:
        raise HTTPException(status_code=403, detail="Invalid API key")
    return True

def get_connection():
    return psycopg2.connect(DATABASE_URL, sslmode="require")

@app.post("/ingest")
async def ingest(auth=Depends(verify_auth), files: list[UploadFile] = File(...)):
    try:
        conn = get_connection()
        cur = conn.cursor()

        inserted = 0
        errors = []
        
        for f in files:
            try:
                contents = await f.read()
                if not contents:
                    errors.append(f"Empty file: {f.filename}")
                    continue
                    
                try:
                    data = json.loads(contents)
                except json.JSONDecodeError as e:
                    errors.append(f"Invalid JSON in {f.filename}: {str(e)}")
                    data = {"raw": contents.decode(errors="ignore")}

                cur.execute("""
                    INSERT INTO events (device_id, os_version, app_package, event_type, event_data)
                    VALUES (%s, %s, %s, %s, %s)
                """, (
                    data.get("device_id", "unknown"),
                    data.get("os_version", "unknown"),
                    data.get("app_package", "unknown"),
                    data.get("event_type", "unknown"),
                    json.dumps(data)
                ))
                inserted += 1
            except Exception as e:
                errors.append(f"Error processing {f.filename}: {str(e)}")

        conn.commit()
        cur.close()
        conn.close()
        
        if errors:
            return {"status": "partial", "inserted": inserted, "errors": errors}
        return {"status": "ok", "inserted": inserted}
    except Exception as e:
        return {"status": "error", "message": str(e)}
