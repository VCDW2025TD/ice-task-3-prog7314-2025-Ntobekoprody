package com.memestream.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.memestream.app.data.model.Meme

@Database(entities = [Meme::class], version = 1, exportSchema = false)
abstract class MemeDatabase : RoomDatabase() {
    abstract fun memeDao(): MemeDao
}