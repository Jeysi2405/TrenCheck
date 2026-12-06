package com.trencheck.app

import android.app.Application
import com.trencheck.app.data.local.TrenCheckDatabase
import com.trencheck.app.data.local.datastore.UserTransitPreferencesDataStore
import com.trencheck.app.data.local.datastore.userTransitPreferencesDataStore
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.DefaultBeepCardRepository
import com.trencheck.app.data.repository.DefaultTransitRepository
import com.trencheck.app.data.repository.DefaultUserTransitPreferencesRepository
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import com.trencheck.app.data.update.ApkUpdateDownloader
import com.trencheck.app.data.update.GitHubUpdateChecker
import com.trencheck.app.data.update.UpdateChecker
import com.trencheck.app.data.update.UpdateDownloader
import com.trencheck.app.domain.geofence.StopAlertManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TrenCheckContainer(application: Application) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database: TrenCheckDatabase = TrenCheckDatabase.getInstance(application)
    private val preferencesDataStore = UserTransitPreferencesDataStore(
        application.userTransitPreferencesDataStore,
    )

    val preferencesRepository: UserTransitPreferencesRepository =
        DefaultUserTransitPreferencesRepository(preferencesDataStore)

    val beepCardRepository: BeepCardRepository =
        DefaultBeepCardRepository(database.beepCardDao())

    val transitRepository: TransitRepository =
        DefaultTransitRepository(database)

    val stopAlertManager: StopAlertManager =
        StopAlertManager(application)

    val updateChecker: UpdateChecker = GitHubUpdateChecker()

    val updateDownloader: UpdateDownloader = ApkUpdateDownloader(application)

    init {
        appScope.launch {
            transitRepository.ensureSeeded()
        }
    }
}

class TrenCheckApplication : Application() {
    lateinit var container: TrenCheckContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = TrenCheckContainer(this)
    }
}
