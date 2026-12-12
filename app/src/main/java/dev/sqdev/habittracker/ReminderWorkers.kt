package dev.sqdev.habittracker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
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

    /**
     * reset = true  -> settings changed: cancel everything and schedule fresh.
     * reset = false -> app start: only make sure the next reminder is scheduled.
     */
    fun refresh(context: Context, reset: Boolean) {
        val config = NotificationSettings(context).load()
        val workManager = WorkManager.getInstance(context.applicationContext)

        update(
            workManager, TAG_EVENING, EveningReminderWorker::class.java,
            config.enabled && config.eveningEnabled, config.eveningHour, config.eveningMinute, reset
        )
        update(
            workManager, TAG_CHORES, ChoreReminderWorker::class.java,
            config.enabled && config.choreEnabled, config.choreHour, config.choreMinute, reset
        )
    }

    fun scheduleNextDay(
        context: Context,
        tag: String,
        worker: Class<out ListenableWorker>,
        hour: Int,
        minute: Int
    ) {
        enqueue(WorkManager.getInstance(context.applicationContext), tag, worker, hour, minute, skipToday = true)
    }

    private fun update(
        workManager: WorkManager,
        tag: String,
        worker: Class<out ListenableWorker>,
        active: Boolean,
        hour: Int,
        minute: Int,
        reset: Boolean
    ) {
        if (reset || !active) workManager.cancelAllWorkByTag(tag)
        if (active) enqueue(workManager, tag, worker, hour, minute, skipToday = false)
    }

    private fun enqueue(
        workManager: WorkManager,
        tag: String,
        worker: Class<out ListenableWorker>,
        hour: Int,
        minute: Int,
        skipToday: Boolean
    ) {
        val fireAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (skipToday || timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }

        val request = OneTimeWorkRequest.Builder(worker)
            .setInitialDelay(fireAt.timeInMillis - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
            .addTag(tag)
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
        if (!config.enabled || !config.eveningEnabled) return Result.success()

        // Schedule tomorrow first, so one failure never breaks the chain
        NotificationScheduler.scheduleNextDay(
            applicationContext, NotificationScheduler.TAG_EVENING,
            EveningReminderWorker::class.java, config.eveningHour, config.eveningMinute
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
        if (!config.enabled || !config.choreEnabled) return Result.success()

        NotificationScheduler.scheduleNextDay(
            applicationContext, NotificationScheduler.TAG_CHORES,
            ChoreReminderWorker::class.java, config.choreHour, config.choreMinute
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