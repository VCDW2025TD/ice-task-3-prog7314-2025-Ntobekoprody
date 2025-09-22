package com.memestream.app

import android.app.Application
import androidx.work.*
import com.memestream.app.data.ServiceLocator
import com.memestream.app.worker.SyncWorker
import java.util.concurrent.TimeUnit

class MemeStreamApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)

        // Periodic sync every 15 minutes when connected to network
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "meme-sync",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}