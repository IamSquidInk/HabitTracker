package dev.sqdev.habittracker

import android.app.Application
import android.net.Uri
import dev.sqdev.habittracker.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import androidx.compose.ui.graphics.Color

enum class SelectedLedger { PRODUCTIVITY, FOOD }

// Tasks needed in one day for it to count toward the weekly goal
const val TASKS_PER_GOAL_DAY = 3

// One promotion or demotion (promotions happen on the spot, demotions at the start of a month)
data class TaskChange(
    val categoryId: Long,
    val name: String,
    val icon: String,
    val promoted: Boolean
)

class LedgerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseProvider.getDatabase(application)

    private val _selectedLedger = MutableStateFlow(SelectedLedger.PRODUCTIVITY)

    private val prefs = application.getSharedPreferences("habit_tracker_prefs", android.content.Context.MODE_PRIVATE)

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    fun toggleTheme() {
        val newValue = !_isDarkTheme.value
        _isDarkTheme.value = newValue
        prefs.edit().putBoolean("dark_theme", newValue).apply()
    }
    val selectedLedger: StateFlow<SelectedLedger> = _selectedLedger

    // Unique activity logged at least this many times in a month becomes a usual chore
    private val _promotionThreshold = MutableStateFlow(prefs.getInt("promotion_threshold", 5))
    val promotionThreshold: StateFlow<Int> = _promotionThreshold

    fun setPromotionThreshold(value: Int) {
        val clamped = value.coerceIn(1, 30)
        _promotionThreshold.value = clamped
        prefs.edit().putInt("promotion_threshold", clamped).apply()
    }

    // Notification settings (also read by the background reminder workers)
    private val notificationSettings = NotificationSettings(application)
    private val _notificationConfig = MutableStateFlow(notificationSettings.load())
    val notificationConfig: StateFlow<NotificationConfig> = _notificationConfig

    fun updateNotificationConfig(config: NotificationConfig) {
        _notificationConfig.value = config
        notificationSettings.save(config)
        NotificationScheduler.refresh(getApplication<Application>(), reset = true)
    }

    private val _taskChanges = MutableStateFlow<List<TaskChange>>(emptyList())
    val taskChanges: StateFlow<List<TaskChange>> = _taskChanges

    fun dismissTaskChanges() {
        _taskChanges.value = emptyList()
    }

    val productivityEntries = db.productivityEntryDao().getAllEntries()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val foodEntries = db.foodEntryDao().getAllEntries()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val categories = db.categoryDao().getActiveCategories(LedgerType.PRODUCTIVITY)
        .combine(db.categoryDao().getActiveCategories(LedgerType.FOOD)) { prod, food ->
            (prod + food).associateBy { it.id }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    fun selectLedger(ledger: SelectedLedger) {
        _selectedLedger.value = ledger
    }

    fun addProductivityEntry(categoryId: Long, hours: Int, minutes: Int, note: String? = null, date: String) {
        viewModelScope.launch {
            val sdfTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            val time = sdfTime.format(java.util.Date())
            db.productivityEntryDao().insert(
                ProductivityEntry(
                    categoryId = categoryId,
                    date = date,
                    time = time,
                    hours = hours,
                    minutes = minutes,
                    note = note
                )
            )
            promoteIfThresholdReached(categoryId)
        }
    }

    fun addFoodEntry(categoryId: Long, name: String, note: String? = null, date: String) {
        viewModelScope.launch {
            val sdfTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            val time = sdfTime.format(java.util.Date())
            db.foodEntryDao().insert(
                FoodEntry(
                    categoryId = categoryId,
                    name = name,
                    date = date,
                    time = time,
                    note = note
                )
            )
        }
    }

    fun updateProductivityEntry(entry: ProductivityEntry, categoryId: Long, hours: Int, minutes: Int, note: String?, date: String) {
        viewModelScope.launch {
            db.productivityEntryDao().update(entry.copy(categoryId = categoryId, hours = hours, minutes = minutes, note = note, date = date))
            promoteIfThresholdReached(categoryId)
        }
    }

    fun updateFoodEntry(entry: FoodEntry, categoryId: Long, name: String, note: String?, date: String) {
        viewModelScope.launch {
            db.foodEntryDao().update(entry.copy(categoryId = categoryId, name = name, note = note, date = date))
        }
    }

    // Productivity is now a task counter: every logged task counts as one
    val currentMonthProductivityCount: StateFlow<Int> = productivityEntries
        .map { entries ->
            val currentMonth = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
                .format(java.util.Date())
            entries.count { it.date.startsWith(currentMonth) }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    // Dates (yyyy-MM-dd) with at least one logged task, and the streak built from them
    val loggedDates: StateFlow<Set<String>> = productivityEntries
        .map { entries -> entries.map { it.date }.toSet() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptySet())

    val streakDays: StateFlow<Int> = loggedDates
        .map { dates -> computeStreak(dates) }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    // One tap on a task (after the "Record this task?" confirmation)
    fun logTask(categoryId: Long) {
        addProductivityEntry(categoryId, 0, 0, null, todayDateString())
    }

    // Moving a task between sections by hand also turns off the monthly auto promote/demote for it
    fun setCategorySection(category: Category, section: TaskSection) {
        viewModelScope.launch {
            db.categoryDao().update(category.copy(section = section, autoManaged = false))
        }
    }

    val currentMonthFoodCount: StateFlow<Int> = foodEntries
        .map { entries ->
            val currentMonth = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
                .format(java.util.Date())
            entries.count { it.date.startsWith(currentMonth) }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private val _showEntryScreen = MutableStateFlow(false)
    val showEntryScreen: StateFlow<Boolean> = _showEntryScreen

    fun openEntryScreen() { _showEntryScreen.value = true }
    fun closeEntryScreen() { _showEntryScreen.value = false }

    private val _showSettingsScreen = MutableStateFlow(false)
    val showSettingsScreen: StateFlow<Boolean> = _showSettingsScreen

    fun openSettingsScreen() { _showSettingsScreen.value = true }
    fun closeSettingsScreen() { _showSettingsScreen.value = false }

    private val _showCategoryManagement = MutableStateFlow(false)
    val showCategoryManagement: StateFlow<Boolean> = _showCategoryManagement

    fun openCategoryManagement() { _showCategoryManagement.value = true }
    fun closeCategoryManagement() { _showCategoryManagement.value = false }

    private val _pendingDeleteCategory = MutableStateFlow<Category?>(null)
    val pendingDeleteCategory: StateFlow<Category?> = _pendingDeleteCategory

    private val _pendingDeleteCount = MutableStateFlow(0)
    val pendingDeleteCount: StateFlow<Int> = _pendingDeleteCount

    fun requestDeleteCategory(category: Category) {
        viewModelScope.launch {
            val count = when (category.ledgerType) {
                LedgerType.PRODUCTIVITY -> db.productivityEntryDao().countByCategory(category.id)
                LedgerType.FOOD -> db.foodEntryDao().countByCategory(category.id)
            }
            _pendingDeleteCount.value = count
            _pendingDeleteCategory.value = category
        }
    }

    fun confirmDeleteCategory() {
        viewModelScope.launch {
            val category = _pendingDeleteCategory.value ?: return@launch
            if (_pendingDeleteCount.value == 0) {
                db.categoryDao().hardDelete(category.id)
            } else {
                db.categoryDao().softDelete(category.id)
            }
            _pendingDeleteCategory.value = null
        }
    }

    fun cancelDeleteCategory() {
        _pendingDeleteCategory.value = null
    }

    fun addCategory(
        name: String,
        icon: String,
        ledgerType: LedgerType,
        section: TaskSection = TaskSection.UNIQUE
    ) {
        viewModelScope.launch {
            db.categoryDao().insert(
                Category(
                    name = name,
                    icon = icon,
                    ledgerType = ledgerType,
                    isCustom = true,
                    section = section,
                    // a chore you add straight into "Usual chores" is a manual placement, so it stays there
                    autoManaged = section == TaskSection.UNIQUE
                )
            )
        }
    }

    // Used by the "+ New" tile on the entry screens: creates the category, then hands it back
    fun createCategory(
        name: String,
        icon: String,
        ledgerType: LedgerType,
        section: TaskSection,
        onCreated: (Category) -> Unit
    ) {
        viewModelScope.launch {
            val category = Category(
                name = name,
                icon = icon,
                ledgerType = ledgerType,
                isCustom = true,
                section = section,
                autoManaged = section == TaskSection.UNIQUE
            )
            val id = db.categoryDao().insert(category)
            onCreated(category.copy(id = id))
        }
    }

    fun updateCategory(category: Category, newName: String, newIcon: String) {
        viewModelScope.launch {
            db.categoryDao().update(category.copy(name = newName, icon = newIcon))
        }
    }

    fun deleteProductivityEntry(entry: ProductivityEntry) {
        viewModelScope.launch {
            db.productivityEntryDao().delete(entry)
        }
    }

    fun deleteFoodEntry(entry: FoodEntry) {
        viewModelScope.launch {
            db.foodEntryDao().delete(entry)
        }
    }

    fun duplicateProductivityEntry(entry: ProductivityEntry) {
        addProductivityEntry(entry.categoryId, entry.hours, entry.minutes, entry.note, todayDateString())
    }

    fun duplicateFoodEntry(entry: FoodEntry) {
        addFoodEntry(entry.categoryId, entry.name, entry.note, todayDateString())
    }

    // Which month the Reports screen is showing ("yyyy-MM"); only the recent, visible months are allowed
    private val _reportMonth = MutableStateFlow(currentMonthKey())
    val reportMonth: StateFlow<String> = _reportMonth

    // Which week of that month the weekly graph shows (0 = days 1-7, and so on)
    private val _reportWeek = MutableStateFlow(defaultWeekIndex(currentMonthKey()))
    val reportWeek: StateFlow<Int> = _reportWeek

    fun setReportMonth(month: String) {
        if (month in recentMonthKeys()) {
            _reportMonth.value = month
            _reportWeek.value = defaultWeekIndex(month)   // the latest week of that month
        }
    }

    fun setReportWeek(index: Int) {
        _reportWeek.value = index.coerceIn(0, lastWeekIndexFor(_reportMonth.value))
    }

    // Tasks and meals per day for the chosen week (Reports graph)
    val weeklyActivity: StateFlow<List<DayActivity>> =
        combine(productivityEntries, foodEntries, _reportMonth, _reportWeek) { productivity, food, month, week ->
            buildWeeklyActivity(productivity, food, month, week)
        }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val productivityReportData: StateFlow<List<DonutSlice>> =
        combine(productivityEntries, categories, _reportMonth) { entries, cats, month ->
            val countByCategory = entries
                .filter { it.date.startsWith(month) }
                .groupBy { it.categoryId }
                .mapValues { (_, entriesForCategory) -> entriesForCategory.size }

            buildTopSlices(countByCategory, cats)
        }
            .flowOn(Dispatchers.Default)   // counted off the main thread
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val foodReportData: StateFlow<List<DonutSlice>> =
        combine(foodEntries, categories, _reportMonth) { entries, cats, month ->
            val countByCategory = entries
                .filter { it.date.startsWith(month) }
                .groupBy { it.categoryId }
                .mapValues { (_, entriesForCategory) -> entriesForCategory.size }

            buildTopSlices(countByCategory, cats)
        }
            .flowOn(Dispatchers.Default)   // counted off the main thread
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private fun buildTopSlices(valueByCategoryId: Map<Long, Int>, cats: Map<Long, Category>): List<DonutSlice> {
        val sorted = valueByCategoryId.entries.sortedByDescending { it.value }
        val top = sorted.take(5)
        val rest = sorted.drop(5)

        val slices = top.map { (categoryId, value) ->
            val category = cats[categoryId]
            DonutSlice(
                label = category?.name ?: "Unknown",
                icon = category?.icon ?: "❓",
                value = value.toFloat(),
                color = categoryColor(categoryId)
            )
        }

        val otherTotal = rest.sumOf { it.value }
        return if (otherTotal > 0) {
            slices + DonutSlice(
                label = "Other",
                icon = "➕",
                value = otherTotal.toFloat(),
                color = Color(0xFFB0B0B0)
            )
        } else {
            slices
        }
    }

    // ---- Promotion: happens the moment a unique activity reaches the threshold this month ----

    private suspend fun promoteIfThresholdReached(categoryId: Long) {
        val category = db.categoryDao().getActiveCategoriesOnce(LedgerType.PRODUCTIVITY)
            .firstOrNull { it.id == categoryId } ?: return

        // Default chores and anything moved by hand are left alone
        if (!category.autoManaged || category.section != TaskSection.UNIQUE) return

        val month = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
            .format(java.util.Date())
        val count = db.productivityEntryDao().countsByCategoryForMonth(month)
            .firstOrNull { it.categoryId == categoryId }?.taskCount ?: 0

        if (count >= _promotionThreshold.value) {
            db.categoryDao().update(category.copy(section = TaskSection.USUAL))
            _taskChanges.value = _taskChanges.value +
                    TaskChange(category.id, category.name, category.icon, promoted = true)
        }
    }

    // ---- Start-of-month check: demotion only ----

    // monthPrefix is the month being judged, e.g. "2026-12"
    private suspend fun applyMonthStartCheck(monthPrefix: String): List<TaskChange> {
        val counts = db.productivityEntryDao().countsByCategoryForMonth(monthPrefix)
            .associate { it.categoryId to it.taskCount }

        // Nothing logged that month at all (a break from the app): don't change anything
        if (counts.values.sum() == 0) return emptyList()

        val changes = mutableListOf<TaskChange>()

        db.categoryDao().getActiveCategoriesOnce(LedgerType.PRODUCTIVITY).forEach { category ->
            // Default chores and anything moved by hand are left alone
            if (!category.autoManaged) return@forEach

            if (category.section == TaskSection.USUAL && (counts[category.id] ?: 0) == 0) {
                db.categoryDao().update(category.copy(section = TaskSection.UNIQUE))
                changes += TaskChange(category.id, category.name, category.icon, promoted = false)
            }
        }
        return changes
    }

    private suspend fun runMonthlyCheckIfNeeded() {
        val monthFormat = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
        val currentMonth = monthFormat.format(java.util.Date())
        val lastChecked = prefs.getString("last_checked_month", null)

        if (lastChecked == null) {
            // First run with this feature: start counting from now, don't judge old data
            prefs.edit().putString("last_checked_month", currentMonth).apply()
            return
        }
        if (lastChecked >= currentMonth) return

        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.MONTH, -1)
        val changes = applyMonthStartCheck(monthFormat.format(calendar.time))

        prefs.edit().putString("last_checked_month", currentMonth).apply()
        if (changes.isNotEmpty()) _taskChanges.value = _taskChanges.value + changes
    }

    // ---- Daily quests and coins ----

    private val _today = MutableStateFlow(todayDateString())

    // Called when Rewards opens, so yesterday's ticks don't linger past midnight
    fun refreshToday() { _today.value = todayDateString() }

    // ---- Coin shop ----

    private val _ownedThemes = MutableStateFlow(loadOwnedThemes())
    val ownedThemes: StateFlow<Set<AppTheme>> = _ownedThemes

    private val _appTheme = MutableStateFlow(loadAppTheme())
    val appTheme: StateFlow<AppTheme> = _appTheme

    // Balance = everything earned from quests, minus what the owned themes cost
    val coins: StateFlow<Int> = combine(db.questDao().totalEarned(), _ownedThemes) { earned, owned ->
        earned - owned.sumOf { it.price }
    }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private fun loadOwnedThemes(): Set<AppTheme> {
        val saved = prefs.getString("owned_themes", "").orEmpty().split(",")
        return AppTheme.values().filter { it.price == 0 || it.name in saved }.toSet()
    }

    private fun loadAppTheme(): AppTheme {
        val saved = prefs.getString("app_theme", null)
        return AppTheme.values().firstOrNull { it.name == saved } ?: AppTheme.PURPLE
    }

    fun buyTheme(theme: AppTheme) {
        if (theme in _ownedThemes.value || coins.value < theme.price) return
        _ownedThemes.value = _ownedThemes.value + theme
        prefs.edit().putString("owned_themes", _ownedThemes.value.joinToString(",") { it.name }).apply()
        selectTheme(theme)
    }

    fun selectTheme(theme: AppTheme) {
        if (theme !in _ownedThemes.value) return
        _appTheme.value = theme
        prefs.edit().putString("app_theme", theme.name).apply()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val todayClaims = _today.flatMapLatest { day ->
        db.questDao().claimsFor(day).map { day to it }
    }

    val quests: StateFlow<List<QuestStatus>> =
        combine(todayClaims, productivityEntries, foodEntries, categories) { (day, claims), productivity, food, cats ->
            val claimed = claims.map { it.questKey }.toSet()
            val completed = completedQuests(day, productivity, food, cats)
            questsFor(day).map { quest ->
                QuestStatus(
                    quest = quest,
                    completed = quest in completed,
                    claimed = quest.name in claimed,
                    needsCategory = quest == Quest.READ && cats.values.none(::isReadingCategory)
                )
            }
        }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun claimQuests(toClaim: List<Quest>) {
        val day = _today.value
        // The screen was left open past midnight: refresh instead of paying for yesterday
        if (day != todayDateString()) {
            refreshToday()
            return
        }
        viewModelScope.launch {
            toClaim.forEach { db.questDao().claim(QuestClaim(day, it.name, it.coins)) }
        }
    }

    // ---- Weekly goal (Monday to Sunday) ----

    val goalDaysThisWeek: StateFlow<Int> = combine(productivityEntries, _today) { entries, today ->
        val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val calendar = java.util.Calendar.getInstance()
        // step back to this week's Monday
        val daysSinceMonday = (calendar.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -daysSinceMonday)
        val monday = format.format(calendar.time)
        // a day counts once it has at least TASKS_PER_GOAL_DAY tasks
        entries.filter { it.date >= monday && it.date <= today }
            .groupingBy { it.date }
            .eachCount()
            .count { it.value >= TASKS_PER_GOAL_DAY }
    }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    // ---- Backup and restore ----

    fun exportBackup(uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                val text = buildBackup(getApplication(), db)
                withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!
                        .use { it.write(text.toByteArray()) }
                }
            }
            onResult(if (result.isSuccess) "Backup saved" else "Couldn't save the backup")
        }
    }

    fun importBackup(uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = runCatching {
                val text = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)!!
                        .use { it.readBytes().decodeToString() }
                }
                restoreBackup(getApplication(), db, text)
            }
            if (result.isSuccess) {
                // Settings are held in memory too, so reload them
                _isDarkTheme.value = prefs.getBoolean("dark_theme", false)
                _promotionThreshold.value = prefs.getInt("promotion_threshold", 5)
                _notificationConfig.value = notificationSettings.load()
                _ownedThemes.value = loadOwnedThemes()
                _appTheme.value = loadAppTheme()
                NotificationScheduler.refresh(getApplication<Application>(), reset = true)
            }
            onResult(if (result.isSuccess) "Backup restored" else "That file couldn't be restored. Nothing was changed.")
        }
    }

    // Kept at the very end so every property above is ready before this runs
    // One time: the original default categories still carry the old emoji; give them icons from the new set
    private suspend fun convertOldDefaultIcons() {
        if (prefs.getBoolean("old_icons_converted", false)) return

        val newIconByName = mapOf(
            "Breakfast" to "FreeBreakfast",
            "Lunch" to "LunchDining",
            "Dinner" to "DinnerDining",
            "Snack" to "Cookie",
            "Exercise" to "FitnessCenter",
            "Coding" to "Code",
            "Studying" to "School",
            "Reading" to "MenuBook"
        )
        listOf(LedgerType.FOOD, LedgerType.PRODUCTIVITY).forEach { type ->
            db.categoryDao().getActiveCategoriesOnce(type).forEach { category ->
                val newIcon = newIconByName[category.name]
                if (newIcon != null && !CATEGORY_ICONS.containsKey(category.icon)) {
                    db.categoryDao().update(category.copy(icon = newIcon))
                }
            }
        }
        prefs.edit().putBoolean("old_icons_converted", true).apply()
    }

    init {
        viewModelScope.launch { convertOldDefaultIcons() }
        viewModelScope.launch { runMonthlyCheckIfNeeded() }
        // Make sure the next reminders are scheduled (e.g. after an app update)
        NotificationScheduler.refresh(getApplication<Application>(), reset = false)
    }
}