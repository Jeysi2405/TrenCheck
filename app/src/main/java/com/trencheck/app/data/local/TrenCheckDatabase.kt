package com.trencheck.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        StationEntity::class,
        FareMatrixEntity::class,
        GateGuideEntity::class,
        BeepCardEntity::class,
        TripLogEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class TrenCheckDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun fareMatrixDao(): FareMatrixDao
    abstract fun gateGuideDao(): GateGuideDao
    abstract fun beepCardDao(): BeepCardDao
    abstract fun tripLogDao(): TripLogDao

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            val stationsCount = stationDao().count()
            val faresCount = fareMatrixDao().count()
            val gatesCount = gateGuideDao().count()
            if (stationsCount >= TransitOfflineSeedData.stations.size &&
                faresCount > 0 &&
                gatesCount >= TransitOfflineSeedData.gateGuides.size
            ) {
                return
            }
            withTransaction {
                stationDao().insertAll(TransitOfflineSeedData.stations)
                fareMatrixDao().insertAll(TransitOfflineSeedData.buildFareMatrix())
                gateGuideDao().insertAll(TransitOfflineSeedData.gateGuides)
            }
        }
    }

    companion object {
        private const val DATABASE_NAME = "trencheck.db"
        private val seedMutex = Mutex()

        @Volatile
        private var instance: TrenCheckDatabase? = null

        fun getInstance(context: Context): TrenCheckDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrenCheckDatabase::class.java,
                    DATABASE_NAME,
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
