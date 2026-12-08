package com.example

import android.app.Application
import com.example.audio.QuranAudioController
import com.example.data.local.QuranDatabaseSeeder
import com.example.data.local.SafeenatDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.SafeenatRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SafeenatApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: SafeenatDatabase
        private set
    lateinit var preferencesRepository: UserPreferencesRepository
        private set
    lateinit var seeder: QuranDatabaseSeeder
        private set
    lateinit var repository: SafeenatRepository
        private set
    lateinit var audioController: QuranAudioController
        private set

    override fun onCreate() {
        super.onCreate()
        database = SafeenatDatabase.getInstance(this)
        preferencesRepository = UserPreferencesRepository(this)
        seeder = QuranDatabaseSeeder(this, database)
        repository = SafeenatRepository(database, preferencesRepository)
        audioController = QuranAudioController(this)

        appScope.launch {
            seeder.ensureSeeded()
        }
    }
}
