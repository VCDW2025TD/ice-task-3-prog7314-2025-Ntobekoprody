package com.memestream.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memes")
data class Meme(
    @PrimaryKey(autoGenerate = false) val id: String,
    val userId: String,
    val imageUrl: String,
    val caption: String,
    val createdAt: Long,
    val isSynced: Boolean = true,
    val pendingUpload: Boolean = false
)