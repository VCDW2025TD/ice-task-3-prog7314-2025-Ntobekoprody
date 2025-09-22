package com.memestream.app.data

import android.content.Context
import androidx.room.Room
import com.memestream.app.data.local.MemeDatabase
import com.memestream.app.data.remote.ApiService
import com.memestream.app.data.remote.NetworkMonitor
import com.memestream.app.data.repository.MemeRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object ServiceLocator {
    lateinit var repository: MemeRepository
        private set

    fun init(context: Context) {
        val db = Room.databaseBuilder(
            context.applicationContext,
            MemeDatabase::class.java,
            "memestream.db"
        ).fallbackToDestructiveMigration().build()

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(ApiService.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)
        val networkMonitor = NetworkMonitor(context)

        repository = MemeRepository(db.memeDao(), api, networkMonitor)
    }
}