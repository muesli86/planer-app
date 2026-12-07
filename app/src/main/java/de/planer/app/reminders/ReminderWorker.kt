package de.planer.app.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import de.planer.app.MainActivity
import de.planer.app.PlanerApp
import de.planer.app.R
import de.planer.app.Settings
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Läuft einmal täglich (zur eingestellten Uhrzeit) und erinnert an
 * Geburtstage heute und morgen sowie an die Termine des Tages.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = PlanerApp.get(applicationContext)
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val lines = mutableListOf<String>()

        app.db.birthdays().on(today.monthValue, today.dayOfMonth).forEach { b ->
            val age = b.year?.let { today.year - it }
            lines += if (age != null) "🎂 Heute wird ${b.name} $age!" else "🎂 Heute hat ${b.name} Geburtstag!"
        }
        app.db.birthdays().on(tomorrow.monthValue, tomorrow.dayOfMonth).forEach { b ->
            lines += "🎁 Morgen hat ${b.name} Geburtstag"
        }
        app.db.events().onDay(today.toEpochDay()).forEach { e ->
            val time = e.minutes?.let { "%02d:%02d ".format(it / 60, it % 60) } ?: ""
            lines += "📅 $time${e.title}"
        }

        if (lines.isNotEmpty()) notify(applicationContext, lines)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_reminders"

        fun schedule(context: Context, replace: Boolean = false) {
            val hour = Settings.reminderHour(context)
            val now = LocalDateTime.now()
            var next = now.toLocalDate().atTime(hour, 0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val delay = Duration.between(now, next).toMinutes()

            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delay, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        /** Sofort prüfen, z. B. über "Erinnerungen jetzt testen" in den Einstellungen. */
        fun runNow(context: Context) {
            WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<ReminderWorker>().build())
        }

        fun notify(context: Context, lines: List<String>) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return

            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val style = NotificationCompat.InboxStyle()
            lines.forEach { style.addLine(it) }
            val notification = NotificationCompat.Builder(context, PlanerApp.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(if (lines.size == 1) "Erinnerung" else "${lines.size} Erinnerungen für heute")
                .setContentText(lines.first())
                .setStyle(style)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(1, notification)
        }
    }
}
