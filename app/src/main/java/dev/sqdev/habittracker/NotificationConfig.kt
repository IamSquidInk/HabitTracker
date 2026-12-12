package dev.sqdev.habittracker

import android.content.Context

data class NotificationConfig(
    val enabled: Boolean = false,          // master switch
    val eveningEnabled: Boolean = true,    // "anything to log today?"
    val eveningHour: Int = 20,
    val eveningMinute: Int = 0,
    val choreEnabled: Boolean = true,      // "a usual chore is overdue"
    val choreHour: Int = 9,
    val choreMinute: Int = 0,
    val choreIntervalDays: Int = 3         // overdue after this many days without logging it
)

/** Kept in its own prefs file so the background workers can read it without the ViewModel. */
class NotificationSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("notification_settings", Context.MODE_PRIVATE)

    fun load(): NotificationConfig {
        val d = NotificationConfig()
        return NotificationConfig(
            enabled = prefs.getBoolean("enabled", d.enabled),
            eveningEnabled = prefs.getBoolean("evening_enabled", d.eveningEnabled),
            eveningHour = prefs.getInt("evening_hour", d.eveningHour),
            eveningMinute = prefs.getInt("evening_minute", d.eveningMinute),
            choreEnabled = prefs.getBoolean("chore_enabled", d.choreEnabled),
            choreHour = prefs.getInt("chore_hour", d.choreHour),
            choreMinute = prefs.getInt("chore_minute", d.choreMinute),
            choreIntervalDays = prefs.getInt("chore_interval_days", d.choreIntervalDays)
        )
    }

    fun save(config: NotificationConfig) {
        prefs.edit()
            .putBoolean("enabled", config.enabled)
            .putBoolean("evening_enabled", config.eveningEnabled)
            .putInt("evening_hour", config.eveningHour)
            .putInt("evening_minute", config.eveningMinute)
            .putBoolean("chore_enabled", config.choreEnabled)
            .putInt("chore_hour", config.choreHour)
            .putInt("chore_minute", config.choreMinute)
            .putInt("chore_interval_days", config.choreIntervalDays)
            .apply()
    }
}