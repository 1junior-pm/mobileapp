package com.personal.phonemanager

import android.app.Application
import com.personal.phonemanager.data.db.AppDatabase
import com.personal.phonemanager.data.prefs.SettingsRepository
import com.personal.phonemanager.data.repository.CallLogRepository
import com.personal.phonemanager.data.repository.ContactResolver
import com.personal.phonemanager.data.repository.RecordingRepository
import com.personal.phonemanager.data.repository.SmsRepository

/**
 * Tiny manual DI container. For an app this size a full DI framework would be overkill;
 * repositories are lightweight and constructed once here.
 */
class AppContainer(app: Application) {
    private val database = AppDatabase.get(app)
    private val contacts = ContactResolver(app)

    val callLogRepository = CallLogRepository(app, contacts)
    val smsRepository = SmsRepository(app, contacts)
    val recordingRepository = RecordingRepository(database.recordingDao())
    val settingsRepository = SettingsRepository(app)
}

class PhoneManagerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
