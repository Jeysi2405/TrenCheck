package com.trencheck.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 4,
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
                faresCount >= EXPECTED_FARE_MATRIX_ROWS &&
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
        private const val EXPECTED_FARE_MATRIX_ROWS = 963
        private val seedMutex = Mutex()

        /**
         * Non-destructive migration from v2 -> v3:
         * Refreshes static offline transit tables (stations + exact fare matrices)
         * while preserving all user Beep cards and trip logs.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM fare_matrix")
                db.execSQL("DELETE FROM stations")
            }
        }

        /**
         * Non-destructive migration from v3 -> v4:
         * Refreshes static station GPS coordinates (WGS84) for the interactive geographic rail map
         * while preserving all user Beep cards and trip logs.
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM stations")
            }
        }

        @Volatile
        private var instance: TrenCheckDatabase? = null

        fun getInstance(context: Context): TrenCheckDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrenCheckDatabase::class.java,
                    DATABASE_NAME,
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
