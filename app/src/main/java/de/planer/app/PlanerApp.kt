package de.planer.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import de.planer.app.data.AppDatabase
import de.planer.app.data.StarterRecipes
import de.planer.app.reminders.ReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PlanerApp : Application() {
    lateinit var db: AppDatabase
        private set

    /** Für Speichervorgänge, die auch nach dem Verlassen eines Bildschirms fertig laufen sollen. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.create(this)
        val channel = NotificationChannel(
            CHANNEL_ID, "Erinnerungen", NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Geburtstage und Termine" }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        ReminderWorker.schedule(this)
        scope.launch { StarterRecipes.insertOnce(this@PlanerApp, db) }
    }

    companion object {
        const val CHANNEL_ID = "reminders"
        fun get(context: Context): PlanerApp = context.applicationContext as PlanerApp
    }
}
