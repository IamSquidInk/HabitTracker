package dev.sqdev.habittracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import androidx.compose.ui.graphics.Color

enum class SelectedLedger { PRODUCTIVITY, FOOD }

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

    fun updateProductivityEntry(entry: ProductivityEntry, categoryId: Long, hours: Int, minutes: Int, note: String?) {
        viewModelScope.launch {
            db.productivityEntryDao().update(entry.copy(categoryId = categoryId, hours = hours, minutes = minutes, note = note))
        }
    }

    fun updateFoodEntry(entry: FoodEntry, categoryId: Long, name: String, note: String?) {
        viewModelScope.launch {
            db.foodEntryDao().update(entry.copy(categoryId = categoryId, name = name, note = note))
        }
    }

    val productivityReportData: StateFlow<List<DonutSlice>> = productivityEntries
        .combine(categories) { entries, cats -> Pair(entries, cats) }
        .map { (entries, cats) ->
            val currentMonth = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
                .format(java.util.Date())
            val thisMonthEntries = entries.filter { it.date.startsWith(currentMonth) }

            val countByCategory = thisMonthEntries
                .groupBy { it.categoryId }
                .mapValues { (_, entriesForCategory) -> entriesForCategory.size }

            buildTopSlices(countByCategory, cats)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val foodReportData: StateFlow<List<DonutSlice>> = foodEntries
        .combine(categories) { entries, cats -> Pair(entries, cats) }
        .map { (entries, cats) ->
            val currentMonth = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault())
                .format(java.util.Date())
            val thisMonthEntries = entries.filter { it.date.startsWith(currentMonth) }

            val countByCategory = thisMonthEntries
                .groupBy { it.categoryId }
                .mapValues { (_, entriesForCategory) -> entriesForCategory.size }

            buildTopSlices(countByCategory, cats)
        }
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

}