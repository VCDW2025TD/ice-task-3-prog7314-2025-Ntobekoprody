package com.memestream.app.data.repository

import com.memestream.app.data.local.MemeDao
import com.memestream.app.data.model.Meme
import com.memestream.app.data.remote.ApiService
import com.memestream.app.data.remote.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID

class MemeRepository(
    private val dao: MemeDao,
    private val api: ApiService,
    private val network: NetworkMonitor
) {
    val memes: Flow<List<Meme>> = dao.observeAll()

    suspend fun refreshFromRemote() {
        if (!network.isOnline()) return
        val remote = api.getMemes()
        dao.upsertAll(remote.map { it.copy(isSynced = true, pendingUpload = false) })
    }

    suspend fun createLocalMeme(caption: String, imageUrl: String, userId: String) {
        val meme = Meme(
            id = UUID.randomUUID().toString(),
            userId = userId,
            imageUrl = imageUrl,
            caption = caption,
            createdAt = System.currentTimeMillis(),
            isSynced = false,
            pendingUpload = true
        )
        dao.upsert(meme)
    }

    suspend fun syncPending() {
        if (!network.isOnline()) return
        val pending = dao.getPending()
        for (m in pending) {
            try {
                val uploaded = api.postMeme(m.copy(isSynced = true, pendingUpload = false))
                dao.upsert(uploaded.copy(isSynced = true, pendingUpload = false))
            } catch (_: Exception) {
                // keep pending
            }
        }
    }

    fun autoSync(scope: CoroutineScope) {
        // Observe connectivity and attempt sync when coming online
        scope.launch(Dispatchers.IO) {
            network.connectivityFlow().collect { online ->
                if (online) {
                    refreshFromRemote()
                    syncPending()
                }
            }
        }
    }
}