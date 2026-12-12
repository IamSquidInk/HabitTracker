package dev.sqdev.habittracker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Each reminder is a one-time job set for the next time of day. When it runs, it checks whether
 * a reminder is needed, shows it, and schedules itself again for tomorrow.
 */
object NotificationScheduler {

    const val TAG_EVENING = "evening_reminder"
    const val TAG_CHORES = "chore_reminder"
    fun mealTag(slot: Int) = "meal_reminder_$slot"

    /**
     * reset = true  -> settings changed: cancel everything and schedule fresh.
     * reset = false -> app start: only make sure the next reminder is scheduled.
     */
    fun refresh(context: Context, reset: Boolean) {
        val config = NotificationSettings(context).load()
        val workManager = WorkManager.getInstance(context.applicationContext)

        update(
            workManager, TAG_EVENING, EveningReminderWorker::class.java,
            config.enabled && config.evening.enabled, config.evening, reset
        )
        update(
            workManager, TAG_CHORES, ChoreReminderWorker::class.java,
            config.enabled && config.chores.enabled, config.chores, reset
        )
        config.meals.forEachIndexed { index, slot ->
            update(
                workManager, mealTag(index), MealReminderWorker::class.java,
                config.enabled && slot.enabled, slot, reset, index
            )
        }
    }

    fun scheduleNextDay(
        context: Context,
        tag: String,
        worker: Class<out ListenableWorker>,
        slot: ReminderSlot,
        slotIndex: Int = -1
    ) {
        enqueue(
            WorkManager.getInstance(context.applicationContext),
            tag, worker, slot, skipToday = true, slotIndex = slotIndex
        )
    }

    private fun update(
        workManager: WorkManager,
        tag: String,
        worker: Class<out ListenableWorker>,
        active: Boolean,
        slot: ReminderSlot,
        reset: Boolean,
        slotIndex: Int = -1
    ) {
        if (reset || !active) workManager.cancelAllWorkByTag(tag)
        if (active) enqueue(workManager, tag, worker, slot, skipToday = false, slotIndex = slotIndex)
    }

    private fun enqueue(
        workManager: WorkManager,
        tag: String,
        worker: Class<out ListenableWorker>,
        slot: ReminderSlot,
        skipToday: Boolean,
        slotIndex: Int
    ) {
        val fireAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, slot.hour)
            set(Calendar.MINUTE, slot.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (skipToday || timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }

        val request = OneTimeWorkRequest.Builder(worker)
            .setInitialDelay(fireAt.timeInMillis - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
            .addTag(tag)
            .setInputData(if (slotIndex >= 0) workDataOf("slot" to slotIndex) else Data.EMPTY)
            .build()

        // One job per day: the date is in the name, so KEEP never duplicates a reminder
        val name = tag + "_" + SimpleDateFormat("yyyyMMdd", Locale.US).format(fireAt.time)
        workManager.enqueueUniqueWork(name, ExistingWorkPolicy.KEEP, request)
    }
}

/** "Anything to log today?" - only if nothing has been logged yet today. */
class EveningReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val config = NotificationSettings(applicationContext).load()
        if (!config.enabled || !config.evening.enabled) return Result.success()

        // Schedule tomorrow first, so one failure never breaks the chain
        NotificationScheduler.scheduleNextDay(
            applicationContext, NotificationScheduler.TAG_EVENING,
            EveningReminderWorker::class.java, config.evening
        )

        val db = DatabaseProvider.getDatabase(applicationContext)
        val loggedDates = db.productivityEntryDao().getLoggedDates().toSet()
        if (!loggedDates.contains(todayDateString())) {
            val streak = computeStreak(loggedDates)
            Notifier.show(
                applicationContext,
                Notifier.ID_EVENING,
                "Anything to log today?",
                if (streak > 0) "Log a task to keep your $streak day streak going."
                else "Log a task to start a streak."
            )
        }
        return Result.success()
    }
}

/** Usual chores that haven't been logged for a while. */
class ChoreReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val config = NotificationSettings(applicationContext).load()
        if (!config.enabled || !config.chores.enabled) return Result.success()

        NotificationScheduler.scheduleNextDay(
            applicationContext, NotificationScheduler.TAG_CHORES,
            ChoreReminderWorker::class.java, config.chores
        )

        val db = DatabaseProvider.getDatabase(applicationContext)
        val chores = db.categoryDao().getActiveCategoriesOnce(LedgerType.PRODUCTIVITY)
            .filter { it.section == TaskSection.USUAL }
        val lastDone = db.productivityEntryDao().lastLoggedPerCategory()
            .associate { it.categoryId to it.lastDate }

        // Chores that were never logged are left out, so you aren't nagged about ones you don't do
        val due = chores.mapNotNull { chore ->
            val last = lastDone[chore.id] ?: return@mapNotNull null
            val days = daysSince(last) ?: return@mapNotNull null
            if (days >= config.choreIntervalDays) chore.name to days else null
        }.sortedByDescending { it.second }

        if (due.isNotEmpty()) {
            val (title, text) = if (due.size == 1) {
                "${due[0].first} is due" to "Last done ${dayWord(due[0].second)} ago."
            } else {
                "${due.size} chores are due" to due.joinToString(", ") { "${it.first} (${dayWord(it.second)})" }
            }
            Notifier.show(applicationContext, Notifier.ID_CHORES, title, text)
        }
        return Result.success()
    }

    private fun dayWord(days: Int) = if (days == 1) "1 day" else "$days days"

    private fun daysSince(dateString: String): Int? {
        val date = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
        } catch (e: Exception) {
            null
        } ?: return null
        return ((System.currentTimeMillis() - date.time) / 86_400_000L).toInt()
    }
}

/** "Have you eaten?" - only if no meal was logged in the last few hours. */
class MealReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val slotIndex = inputData.getInt("slot", 0)
        val config = NotificationSettings(applicationContext).load()
        val slot = config.meals.getOrNull(slotIndex) ?: return Result.success()
        if (!config.enabled || !slot.enabled) return Result.success()

        NotificationScheduler.scheduleNextDay(
            applicationContext, NotificationScheduler.mealTag(slotIndex),
            MealReminderWorker::class.java, slot, slotIndex
        )

        val db = DatabaseProvider.getDatabase(applicationContext)
        val loggedTimes = db.foodEntryDao().getTimesForDate(todayDateString())

        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val ateRecently = loggedTimes.any { time ->
            val minutes = minutesOfDay(time)
            minutes != null && nowMinutes - minutes in 0..(MEAL_WINDOW_HOURS * 60)
        }

        if (!ateRecently) {
            Notifier.show(
                applicationContext,
                Notifier.ID_MEAL_BASE + slotIndex,
                "Have you eaten?",
                "You haven't logged a meal in the last $MEAL_WINDOW_HOURS hours."
            )
        }
        return Result.success()
    }

    // Entries store their time as "HH:mm"
    private fun minutesOfDay(time: String): Int? {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
        return hour * 60 + minute
    }
}