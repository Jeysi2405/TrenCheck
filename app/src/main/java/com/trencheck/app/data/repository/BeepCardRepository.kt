package com.trencheck.app.data.repository

import com.trencheck.app.data.local.BeepCardDao
import com.trencheck.app.data.local.BeepCardEntity
import kotlinx.coroutines.flow.Flow

interface BeepCardRepository {
    suspend fun addCard(card: BeepCardEntity): Long

    suspend fun updateCard(card: BeepCardEntity)

    suspend fun getCardById(cardId: Long): BeepCardEntity?

    suspend fun getAllCards(): List<BeepCardEntity>

    fun observeCardById(cardId: Long): Flow<BeepCardEntity?>

    fun observeAllCards(): Flow<List<BeepCardEntity>>

    suspend fun adjustBalance(cardId: Long, newBalanceCentavos: Long): BeepCardEntity?

    suspend fun reloadBalance(cardId: Long, deltaCentavos: Long): BeepCardEntity?

    suspend fun deductFare(cardId: Long, fareCentavos: Long): BeepCardEntity?

    suspend fun deleteCard(cardId: Long)

    suspend fun clearAllCards()
}

class DefaultBeepCardRepository(
    private val beepCardDao: BeepCardDao,
) : BeepCardRepository {
    override suspend fun addCard(card: BeepCardEntity): Long {
        return beepCardDao.insertCard(card)
    }

    override suspend fun updateCard(card: BeepCardEntity) {
        beepCardDao.updateCard(card.copy(updatedAtEpochMillis = System.currentTimeMillis()))
    }

    override suspend fun getCardById(cardId: Long): BeepCardEntity? {
        return beepCardDao.getCardById(cardId)
    }

    override suspend fun getAllCards(): List<BeepCardEntity> {
        return beepCardDao.getAllCards()
    }

    override fun observeCardById(cardId: Long): Flow<BeepCardEntity?> {
        return beepCardDao.observeCardById(cardId)
    }

    override fun observeAllCards(): Flow<List<BeepCardEntity>> {
        return beepCardDao.observeAllCards()
    }

    override suspend fun adjustBalance(cardId: Long, newBalanceCentavos: Long): BeepCardEntity? {
        val current = beepCardDao.getCardById(cardId) ?: return null
        val clamped = newBalanceCentavos.coerceIn(0L, BeepCardEntity.MAX_BALANCE_CENTAVOS)
        val updated = current.copy(
            balanceCentavos = clamped,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        beepCardDao.updateCard(updated)
        return updated
    }

    override suspend fun reloadBalance(cardId: Long, deltaCentavos: Long): BeepCardEntity? {
        val current = beepCardDao.getCardById(cardId) ?: return null
        val next = (current.balanceCentavos + deltaCentavos)
            .coerceIn(0L, BeepCardEntity.MAX_BALANCE_CENTAVOS)
        val updated = current.copy(
            balanceCentavos = next,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        beepCardDao.updateCard(updated)
        return updated
    }

    override suspend fun deductFare(cardId: Long, fareCentavos: Long): BeepCardEntity? {
        val current = beepCardDao.getCardById(cardId) ?: return null
        val next = (current.balanceCentavos - fareCentavos).coerceAtLeast(0L)
        val updated = current.copy(
            balanceCentavos = next,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        beepCardDao.updateCard(updated)
        return updated
    }

    override suspend fun deleteCard(cardId: Long) {
        beepCardDao.deleteCardById(cardId)
    }

    override suspend fun clearAllCards() {
        beepCardDao.deleteAllCards()
    }
}
