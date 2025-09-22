package com.memestream.app.data.local

import androidx.room.*
import com.memestream.app.data.model.Meme
import kotlinx.coroutines.flow.Flow

@Dao
interface MemeDao {
    @Query("SELECT * FROM memes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Meme>>

    @Query("SELECT * FROM memes WHERE pendingUpload = 1")
    suspend fun getPending(): List<Meme>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(memes: List<Meme>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meme: Meme)

    @Query("DELETE FROM memes")
    suspend fun clear()

    @Query("UPDATE memes SET isSynced = :synced, pendingUpload = :pending WHERE id = :id")
    suspend fun updateSyncFlags(id: String, synced: Boolean, pending: Boolean)
}