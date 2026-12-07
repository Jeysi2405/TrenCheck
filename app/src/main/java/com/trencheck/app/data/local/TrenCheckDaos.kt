package com.trencheck.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<StationEntity>)

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun count(): Int

    @Query("SELECT * FROM stations ORDER BY line_code ASC, sequence ASC")
    fun observeAllStations(): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations ORDER BY line_code ASC, sequence ASC")
    suspend fun getAllStations(): List<StationEntity>

    @Query("SELECT * FROM stations WHERE line_code = :lineCode ORDER BY sequence ASC")
    fun observeStationsByLine(lineCode: String): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations WHERE line_code = :lineCode ORDER BY sequence ASC")
    suspend fun getStationsByLine(lineCode: String): List<StationEntity>

    @Query("SELECT * FROM stations WHERE id = :stationId LIMIT 1")
    suspend fun getStationById(stationId: String): StationEntity?
}

@Dao
interface FareMatrixDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<FareMatrixEntity>)

    @Query("SELECT COUNT(*) FROM fare_matrix")
    suspend fun count(): Int

    @Query(
        "SELECT * FROM fare_matrix WHERE origin_station_id = :originId AND destination_station_id = :destinationId LIMIT 1",
    )
    suspend fun getFare(originId: String, destinationId: String): FareMatrixEntity?

    @Query("SELECT * FROM fare_matrix WHERE line_code = :lineCode AND origin_station_id = :originId")
    fun observeFaresFromOrigin(lineCode: String, originId: String): Flow<List<FareMatrixEntity>>

    @Query("SELECT * FROM fare_matrix")
    fun observeAllFares(): Flow<List<FareMatrixEntity>>

    @Query("SELECT * FROM fare_matrix")
    suspend fun getAllFares(): List<FareMatrixEntity>
}

@Dao
interface GateGuideDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(guides: List<GateGuideEntity>)

    @Query("SELECT COUNT(*) FROM gate_guides")
    suspend fun count(): Int

    @Query("SELECT * FROM gate_guides ORDER BY line_code ASC, station_id ASC")
    fun observeAllGateGuides(): Flow<List<GateGuideEntity>>

    @Query("SELECT * FROM gate_guides WHERE station_id = :stationId LIMIT 1")
    suspend fun getGateGuideByStationId(stationId: String): GateGuideEntity?
}

@Dao
interface BeepCardDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: BeepCardEntity): Long

    @Update
    suspend fun updateCard(card: BeepCardEntity)

    @Query("SELECT * FROM beep_cards WHERE id = :cardId LIMIT 1")
    fun observeCardById(cardId: Long): Flow<BeepCardEntity?>

    @Query("SELECT * FROM beep_cards WHERE id = :cardId LIMIT 1")
    suspend fun getCardById(cardId: Long): BeepCardEntity?

    @Query("SELECT * FROM beep_cards ORDER BY updated_at_epoch_millis DESC, id ASC")
    fun observeAllCards(): Flow<List<BeepCardEntity>>

    @Query("SELECT * FROM beep_cards ORDER BY updated_at_epoch_millis DESC, id ASC")
    suspend fun getAllCards(): List<BeepCardEntity>

    @Query("DELETE FROM beep_cards WHERE id = :cardId")
    suspend fun deleteCardById(cardId: Long)

    @Query("DELETE FROM beep_cards")
    suspend fun deleteAllCards()
}

@Dao
interface TripLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripLogEntity): Long

    @Query("SELECT * FROM trip_logs ORDER BY logged_at_epoch_millis DESC LIMIT :limit")
    fun observeRecentTrips(limit: Int = 50): Flow<List<TripLogEntity>>

    @Query("DELETE FROM trip_logs WHERE id = :tripId")
    suspend fun deleteTripById(tripId: Long)

    @Query("DELETE FROM trip_logs")
    suspend fun deleteAllTrips()
}
