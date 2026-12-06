package com.trencheck.app.data.repository

import com.trencheck.app.data.local.datastore.UserTransitPreferencesDataStore
import com.trencheck.app.data.model.UserTransitPreferences
import kotlinx.coroutines.flow.Flow

interface UserTransitPreferencesRepository {
    val preferences: Flow<UserTransitPreferences>

    suspend fun savePreferences(preferences: UserTransitPreferences)

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun reset()
}

class DefaultUserTransitPreferencesRepository(
    private val dataStore: UserTransitPreferencesDataStore,
) : UserTransitPreferencesRepository {
    override val preferences: Flow<UserTransitPreferences> = dataStore.preferencesFlow

    override suspend fun savePreferences(preferences: UserTransitPreferences) {
        dataStore.savePreferences(preferences)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.updateOnboardingCompleted(completed)
    }

    override suspend fun reset() {
        dataStore.resetAll()
    }
}
