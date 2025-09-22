package com.memestream.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.memestream.app.data.ServiceLocator

class SyncWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val repo = ServiceLocator.repository
        return try {
            repo.refreshFromRemote()
            repo.syncPending()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}