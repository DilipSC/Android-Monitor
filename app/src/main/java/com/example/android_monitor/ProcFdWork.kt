package com.example.android_monitor

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProcFdWork(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    private val storage = StorageManager(ctx)

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        ProcFdScanner.scan(storage)
        Result.success()
    }
}

