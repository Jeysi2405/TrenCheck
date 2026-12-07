package com.trencheck.app.data.repository

import com.trencheck.app.data.local.datastore.UserTransitPreferencesDataStore
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import kotlinx.coroutines.flow.Flow

interface UserTransitPreferencesRepository {
    val preferences: Flow<UserTransitPreferences>

    suspend fun savePreferences(preferences: UserTransitPreferences)

    suspend fun updateCommuterType(type: CommuterType)

    suspend fun updateDefaultTicketMode(mode: TicketMode)

    suspend fun updateActiveBeepCardId(cardId: Long?)

    suspend fun updateHomeStationId(stationId: String?)

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun setTutorialCompleted(completed: Boolean)

    suspend fun reset()
}

class DefaultUserTransitPreferencesRepository(
    private val dataStore: UserTransitPreferencesDataStore,
) : UserTransitPreferencesRepository {
    override val preferences: Flow<UserTransitPreferences> = dataStore.preferencesFlow

    override suspend fun savePreferences(preferences: UserTransitPreferences) {
        dataStore.savePreferences(preferences)
    }

    override suspend fun updateCommuterType(type: CommuterType) {
        dataStore.updateCommuterType(type)
    }

    override suspend fun updateDefaultTicketMode(mode: TicketMode) {
        dataStore.updateDefaultTicketMode(mode)
    }

    override suspend fun updateActiveBeepCardId(cardId: Long?) {
        dataStore.updateActiveBeepCardId(cardId)
    }

    override suspend fun updateHomeStationId(stationId: String?) {
        dataStore.updateHomeStationId(stationId)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.updateOnboardingCompleted(completed)
    }

    override suspend fun setTutorialCompleted(completed: Boolean) {
        dataStore.updateTutorialCompleted(completed)
    }

    override suspend fun reset() {
        dataStore.resetAll()
    }
}
