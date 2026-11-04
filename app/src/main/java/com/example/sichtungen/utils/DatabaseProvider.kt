package com.example.sichtungen.utils

import android.content.Context
import androidx.room.Room
import com.example.sichtungen.AppDatabase

object DatabaseProvider {
    @Volatile
    private var database: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sichtungen-db"
            )
                .build()
                .also { database = it }
        }
    }

    fun closeInstance() {
        database?.close()
        database = null
    }
}
