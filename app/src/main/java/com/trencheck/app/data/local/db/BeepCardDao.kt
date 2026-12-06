package com.trencheck.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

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

    @Query("SELECT * FROM beep_cards ORDER BY updated_at_epoch_millis DESC")
    fun observeAllCards(): Flow<List<BeepCardEntity>>

    @Query("DELETE FROM beep_cards WHERE id = :cardId")
    suspend fun deleteCardById(cardId: Long)

    @Query("DELETE FROM beep_cards")
    suspend fun deleteAllCards()
}
