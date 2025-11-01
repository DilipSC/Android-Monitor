package com.example.android_monitor

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class UploaderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    private val storage = StorageManager(ctx)
    private val client = OkHttpClient()
    private val SERVER_URL = "https://466fm1zr-8000.inc1.devtunnels.ms/ingest"
    private val API_KEY = "xNKXPibyCeREwEc3-HfYyorTCqYaps8UEZNkydApYzs"

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val batch = storage.collectBatch()
        if (batch.isEmpty()) return@withContext Result.success()
        
        // FastAPI expects all files with the same field name "files"
        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        batch.forEach { file ->
            builder.addFormDataPart(
                "files",  // Same field name for all files (matches server parameter)
                file.name,
                file.asRequestBody("application/json".toMediaType())
            )
        }
        val body = builder.build()
        
        val req = Request.Builder()
            .url(SERVER_URL)
            .addHeader("Authorization", "Bearer $API_KEY")
            .post(body)
            .build()
        
        try {
            client.newCall(req).execute().use { resp ->
                val responseBody = resp.body?.string()
                android.util.Log.d("UploaderWorker", "Response code: ${resp.code}, body: $responseBody")
                
                if (resp.isSuccessful) {
                    storage.removeFiles(batch)
                    return@withContext Result.success()
                } else {
                    android.util.Log.e("UploaderWorker", "Upload failed: ${resp.code} - $responseBody")
                    return@withContext Result.retry()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("UploaderWorker", "Upload exception: ${e.message}", e)
            return@withContext Result.retry()
        }
    }
}
