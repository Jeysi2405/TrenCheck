package com.trencheck.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BeepCardEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class TrenCheckDatabase : RoomDatabase() {
    abstract fun beepCardDao(): BeepCardDao

    companion object {
        private const val DATABASE_NAME = "trencheck.db"

        @Volatile
        private var instance: TrenCheckDatabase? = null

        fun getInstance(context: Context): TrenCheckDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrenCheckDatabase::class.java,
                    DATABASE_NAME,
                ).build().also { instance = it }
            }
        }
    }
}
