package com.trencheck.app

import android.app.Application
import com.trencheck.app.data.local.datastore.UserTransitPreferencesDataStore
import com.trencheck.app.data.local.datastore.userTransitPreferencesDataStore
import com.trencheck.app.data.local.db.TrenCheckDatabase
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.DefaultBeepCardRepository
import com.trencheck.app.data.repository.DefaultUserTransitPreferencesRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository

class TrenCheckContainer(application: Application) {
    private val database: TrenCheckDatabase = TrenCheckDatabase.getInstance(application)
    private val preferencesDataStore = UserTransitPreferencesDataStore(
        application.userTransitPreferencesDataStore,
    )

    val preferencesRepository: UserTransitPreferencesRepository =
        DefaultUserTransitPreferencesRepository(preferencesDataStore)

    val beepCardRepository: BeepCardRepository =
        DefaultBeepCardRepository(database.beepCardDao())
}

class TrenCheckApplication : Application() {
    lateinit var container: TrenCheckContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = TrenCheckContainer(this)
    }
}
