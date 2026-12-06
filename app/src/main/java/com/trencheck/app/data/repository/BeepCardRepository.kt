package com.trencheck.app.data.repository

import com.trencheck.app.data.local.db.BeepCardDao
import com.trencheck.app.data.local.db.BeepCardEntity
import kotlinx.coroutines.flow.Flow

interface BeepCardRepository {
    suspend fun addCard(card: BeepCardEntity): Long

    fun observeCardById(cardId: Long): Flow<BeepCardEntity?>

    fun observeAllCards(): Flow<List<BeepCardEntity>>

    suspend fun clearAllCards()
}

class DefaultBeepCardRepository(
    private val beepCardDao: BeepCardDao,
) : BeepCardRepository {
    override suspend fun addCard(card: BeepCardEntity): Long {
        return beepCardDao.insertCard(card)
    }

    override fun observeCardById(cardId: Long): Flow<BeepCardEntity?> {
        return beepCardDao.observeCardById(cardId)
    }

    override fun observeAllCards(): Flow<List<BeepCardEntity>> {
        return beepCardDao.observeAllCards()
    }

    override suspend fun clearAllCards() {
        beepCardDao.deleteAllCards()
    }
}
