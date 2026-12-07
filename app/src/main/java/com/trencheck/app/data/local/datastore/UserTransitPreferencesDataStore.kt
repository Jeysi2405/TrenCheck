package com.trencheck.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val USER_TRANSIT_PREFS_NAME = "user_transit_preferences"

val Context.userTransitPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_TRANSIT_PREFS_NAME,
)

class UserTransitPreferencesDataStore(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val COMMUTER_TYPE = stringPreferencesKey("commuter_type")
        val DEFAULT_TICKET_MODE = stringPreferencesKey("default_ticket_mode")
        val ACTIVE_BEEP_CARD_ID = longPreferencesKey("active_beep_card_id")
        val HOME_STATION_ID = stringPreferencesKey("home_station_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
    }

    val preferencesFlow: Flow<UserTransitPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserTransitPreferences(
                commuterType = prefs[Keys.COMMUTER_TYPE]
                    ?.let { raw -> runCatching { CommuterType.valueOf(raw) }.getOrNull() }
                    ?: CommuterType.REGULAR,
                defaultTicketMode = prefs[Keys.DEFAULT_TICKET_MODE]
                    ?.let { raw -> runCatching { TicketMode.valueOf(raw) }.getOrNull() }
                    ?: TicketMode.BEEP_CARD,
                activeBeepCardId = prefs[Keys.ACTIVE_BEEP_CARD_ID],
                homeStationId = prefs[Keys.HOME_STATION_ID],
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            )
        }

    suspend fun savePreferences(preferences: UserTransitPreferences) {
        dataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.COMMUTER_TYPE] = preferences.commuterType.name
            mutablePrefs[Keys.DEFAULT_TICKET_MODE] = preferences.defaultTicketMode.name

            val beepCardId = preferences.activeBeepCardId
            if (beepCardId != null) {
                mutablePrefs[Keys.ACTIVE_BEEP_CARD_ID] = beepCardId
            } else {
                mutablePrefs.remove(Keys.ACTIVE_BEEP_CARD_ID)
            }

            val homeStationId = preferences.homeStationId
            if (!homeStationId.isNullOrBlank()) {
                mutablePrefs[Keys.HOME_STATION_ID] = homeStationId
            } else {
                mutablePrefs.remove(Keys.HOME_STATION_ID)
            }

            mutablePrefs[Keys.ONBOARDING_COMPLETED] = preferences.onboardingCompleted
            mutablePrefs[Keys.TUTORIAL_COMPLETED] = preferences.tutorialCompleted
        }
    }

    suspend fun updateCommuterType(type: CommuterType) {
        dataStore.edit { it[Keys.COMMUTER_TYPE] = type.name }
    }

    suspend fun updateDefaultTicketMode(mode: TicketMode) {
        dataStore.edit { it[Keys.DEFAULT_TICKET_MODE] = mode.name }
    }

    suspend fun updateActiveBeepCardId(cardId: Long?) {
        dataStore.edit { mutablePrefs ->
            if (cardId != null) {
                mutablePrefs[Keys.ACTIVE_BEEP_CARD_ID] = cardId
            } else {
                mutablePrefs.remove(Keys.ACTIVE_BEEP_CARD_ID)
            }
        }
    }

    suspend fun updateHomeStationId(stationId: String?) {
        dataStore.edit { mutablePrefs ->
            if (!stationId.isNullOrBlank()) {
                mutablePrefs[Keys.HOME_STATION_ID] = stationId
            } else {
                mutablePrefs.remove(Keys.HOME_STATION_ID)
            }
        }
    }

    suspend fun updateOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateTutorialCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.TUTORIAL_COMPLETED] = completed }
    }

    suspend fun resetAll() {
        dataStore.edit { it.clear() }
    }
}
