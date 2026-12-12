package dev.sqdev.habittracker

import android.content.Context

/** One reminder: on/off and the time of day it fires. */
data class ReminderSlot(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

data class NotificationConfig(
    val enabled: Boolean = false,                                 // the whole notification system
    val evening: ReminderSlot = ReminderSlot(true, 20, 0),        // "anything to log today?"
    val chores: ReminderSlot = ReminderSlot(true, 9, 0),          // "a usual chore is overdue"
    val choreIntervalDays: Int = 3,                               // overdue after this many days
    val meals: List<ReminderSlot> = listOf(                       // "have you eaten?" (Breakfast, Lunch, Dinner)
        ReminderSlot(false, 8, 0),
        ReminderSlot(false, 12, 30),
        ReminderSlot(false, 18, 30)
    )
)

val MEAL_SLOT_NAMES = listOf("Breakfast", "Lunch", "Dinner")

// A meal reminder stays quiet if you already logged a meal within this many hours
const val MEAL_WINDOW_HOURS = 4

/** Kept in its own prefs file so the background workers can read it without the ViewModel. */
class NotificationSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("notification_settings", Context.MODE_PRIVATE)

    private fun slot(prefix: String, default: ReminderSlot) = ReminderSlot(
        enabled = prefs.getBoolean("${prefix}_enabled", default.enabled),
        hour = prefs.getInt("${prefix}_hour", default.hour),
        minute = prefs.getInt("${prefix}_minute", default.minute)
    )

    private fun saveSlot(editor: android.content.SharedPreferences.Editor, prefix: String, slot: ReminderSlot) {
        editor.putBoolean("${prefix}_enabled", slot.enabled)
            .putInt("${prefix}_hour", slot.hour)
            .putInt("${prefix}_minute", slot.minute)
    }

    fun load(): NotificationConfig {
        val d = NotificationConfig()
        return NotificationConfig(
            enabled = prefs.getBoolean("enabled", d.enabled),
            evening = slot("evening", d.evening),
            chores = slot("chore", d.chores),
            choreIntervalDays = prefs.getInt("chore_interval_days", d.choreIntervalDays),
            meals = d.meals.mapIndexed { i, default -> slot("meal$i", default) }
        )
    }

    fun save(config: NotificationConfig) {
        val editor = prefs.edit().putBoolean("enabled", config.enabled)
        saveSlot(editor, "evening", config.evening)
        saveSlot(editor, "chore", config.chores)
        editor.putInt("chore_interval_days", config.choreIntervalDays)
        config.meals.forEachIndexed { i, slot -> saveSlot(editor, "meal$i", slot) }
        editor.apply()
    }
}