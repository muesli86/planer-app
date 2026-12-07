package de.planer.app

import android.content.Context
import de.planer.app.holidays.Bundesland

object Settings {
    private const val PREFS = "settings"
    private const val KEY_STATE = "bundesland"
    private const val KEY_HOUR = "reminder_hour"

    fun bundesland(context: Context): Bundesland {
        val code = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_STATE, null)
        return Bundesland.entries.firstOrNull { it.name == code } ?: Bundesland.NW
    }

    fun setBundesland(context: Context, state: Bundesland) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_STATE, state.name).apply()
    }

    fun reminderHour(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_HOUR, 8)

    fun setReminderHour(context: Context, hour: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_HOUR, hour).apply()
    }
}
