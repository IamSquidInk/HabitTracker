package dev.sqdev.habittracker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun LedgerScreen(viewModel: LedgerViewModel = viewModel()) {
    val selectedLedger by viewModel.selectedLedger.collectAsState()
    val allProductivityEntries by viewModel.productivityEntries.collectAsState()
    val allFoodEntries by viewModel.foodEntries.collectAsState()
    // Only the recent months are shown. Older entries stay in the database, just hidden.
    val productivityEntries = remember(allProductivityEntries) {
        val since = visibleSinceDate()
        allProductivityEntries.filter { it.date >= since }
    }
    val foodEntries = remember(allFoodEntries) {
        val since = visibleSinceDate()
        allFoodEntries.filter { it.date >= since }
    }
    val categories by viewModel.categories.collectAsState()
    val showEntryScreen by viewModel.showEntryScreen.collectAsState()
    val showSettingsScreen by viewModel.showSettingsScreen.collectAsState()
    val showCategoryManagement by viewModel.showCategoryManagement.collectAsState()
    val pendingDeleteCategory by viewModel.pendingDeleteCategory.collectAsState()
    val pendingDeleteCount by viewModel.pendingDeleteCount.collectAsState()
    val taskChanges by viewModel.taskChanges.collectAsState()

    var selectedProductivityEntry by remember { mutableStateOf<ProductivityEntry?>(null) }
    var selectedFoodEntry by remember { mutableStateOf<FoodEntry?>(null) }
    var editingProductivityEntry by remember { mutableStateOf<ProductivityEntry?>(null) }
    var editingFoodEntry by remember { mutableStateOf<FoodEntry?>(null) }
    var showReportsScreen by remember { mutableStateOf(false) }
    var showRewardsScreen by remember { mutableStateOf(false) }
    var showNotificationSettings by remember { mutableStateOf(false) }
    var profilePage by remember { mutableStateOf(ProfilePage.HOME) }

    val c = StickerTheme.colors

    // Bottom nav: Ledger / Reports / Settings
    val onTab: (StickerTab) -> Unit = { tab ->
        profilePage = ProfilePage.HOME
        when (tab) {
            StickerTab.LEDGER -> {
                showNotificationSettings = false
                showReportsScreen = false
                showRewardsScreen = false
                viewModel.closeSettingsScreen()
            }
            StickerTab.REPORTS -> {
                viewModel.setReportMonth(currentMonthKey())
                showNotificationSettings = false
                viewModel.closeSettingsScreen()
                showRewardsScreen = false
                showReportsScreen = true
            }
            StickerTab.REWARDS -> {
                showNotificationSettings = false
                viewModel.closeSettingsScreen()
                showReportsScreen = false
                showRewardsScreen = true
            }
            StickerTab.PROFILE -> {
                showNotificationSettings = false
                showReportsScreen = false
                showRewardsScreen = false
                viewModel.openSettingsScreen()
            }
        }
    }

    pendingDeleteCategory?.let { category ->
        StickerDialog(
            onDismissRequest = { viewModel.cancelDeleteCategory() },
            title = "Delete \"${category.name}\"?",
            buttons = {
                StickerButton(
                    onClick = { viewModel.cancelDeleteCategory() },
                    fill = c.card,
                    contentColor = c.ink
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.width(8.dp))
                StickerButton(
                    onClick = { viewModel.confirmDeleteCategory() },
                    fill = c.pink
                ) {
                    Text("Delete", style = MaterialTheme.typography.labelLarge)
                }
            }
        ) {
            if (pendingDeleteCount > 0) {
                Text("This category has $pendingDeleteCount entries. They'll be kept, but the category will be hidden.")
            } else {
                Text("This category has no entries and will be permanently removed.")
            }
        }
    }

    if (taskChanges.isNotEmpty()) {
        StickerDialog(
            onDismissRequest = { viewModel.dismissTaskChanges() },
            title = when {
                taskChanges.all { it.promoted } -> "Level up!"
                taskChanges.none { it.promoted } -> "New month, fresh start"
                else -> "Routine update"
            },
            buttons = {
                StickerButton(onClick = { viewModel.dismissTaskChanges() }, fill = c.mint) {
                    Text("Nice!", style = MaterialTheme.typography.labelLarge)
                }
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                taskChanges.forEach { change ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StickerSwatch(emoji = change.icon, color = categoryColor(change.categoryId))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (change.promoted) "${change.name} is now a usual chore!"
                            else "${change.name} moved back to unique activities",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    selectedProductivityEntry?.let { entry ->
        val category = categories[entry.categoryId]
        EntryDetailDialog(
            icon = category?.icon ?: "❓",
            accent = categoryColor(entry.categoryId),
            title = category?.name ?: "Unknown",
            trailing = legacyDuration(entry),
            details = listOfNotNull(
                "Date" to entry.date,
                "Time" to entry.time,
                // new task entries have no remark; older ones may still have one
                entry.note?.takeIf { it.isNotBlank() }?.let { "Remark" to it }
            ),
            onEdit = {
                editingProductivityEntry = entry
                selectedProductivityEntry = null
                viewModel.openEntryScreen()
            },
            onDuplicate = {
                viewModel.duplicateProductivityEntry(entry)
                selectedProductivityEntry = null
            },
            onDelete = {
                viewModel.deleteProductivityEntry(entry)
                selectedProductivityEntry = null
            },
            onDismiss = { selectedProductivityEntry = null }
        )
    }

    selectedFoodEntry?.let { entry ->
        val category = categories[entry.categoryId]
        EntryDetailDialog(
            icon = category?.icon ?: "❓",
            accent = categoryColor(entry.categoryId),
            title = entry.name,
            trailing = "",
            details = listOf(
                "Date" to entry.date,
                "Time" to entry.time,
                "Meal Type" to (category?.name ?: "Unknown"),
                "Remark" to (entry.note ?: "-")
            ),
            onEdit = {
                editingFoodEntry = entry
                selectedFoodEntry = null
                viewModel.openEntryScreen()
            },
            onDuplicate = {
                viewModel.duplicateFoodEntry(entry)
                selectedFoodEntry = null
            },
            onDelete = {
                viewModel.deleteFoodEntry(entry)
                selectedFoodEntry = null
            },
            onDismiss = { selectedFoodEntry = null }
        )
    }

    if (showEntryScreen) {
        var selectedCategory by remember(editingProductivityEntry, editingFoodEntry) {
            mutableStateOf(
                when (selectedLedger) {
                    SelectedLedger.PRODUCTIVITY -> editingProductivityEntry?.let { categories[it.categoryId] }
                    SelectedLedger.FOOD -> editingFoodEntry?.let { categories[it.categoryId] }
                }
            )
        }

        when (selectedLedger) {
            SelectedLedger.PRODUCTIVITY -> {
                val productivityCategories = categories.values.filter { it.ledgerType == LedgerType.PRODUCTIVITY }
                ProductivityEntryScreen(
                    categories = productivityCategories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    editingEntry = editingProductivityEntry,
                    onRecord = { categoryId -> viewModel.logTask(categoryId) },
                    onDone = {
                        editingProductivityEntry = null
                        viewModel.closeEntryScreen()
                    },
                    onCreateCategory = { name, icon, section, onCreated ->
                        viewModel.createCategory(name, icon, LedgerType.PRODUCTIVITY, section, onCreated)
                    },
                    onSaveEdit = { categoryId, date ->
                        editingProductivityEntry?.let { entry ->
                            viewModel.updateProductivityEntry(entry, categoryId, entry.hours, entry.minutes, entry.note, date)
                        }
                        editingProductivityEntry = null
                        viewModel.closeEntryScreen()
                    },
                    onBack = {
                        editingProductivityEntry = null
                        viewModel.closeEntryScreen()
                    }
                )
            }
            SelectedLedger.FOOD -> {
                val foodCategories = categories.values.filter { it.ledgerType == LedgerType.FOOD }
                FoodEntryScreen(
                    categories = foodCategories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    editingEntry = editingFoodEntry,
                    onSave = { categoryId, name, note, date ->
                        val entry = editingFoodEntry
                        if (entry != null) {
                            viewModel.updateFoodEntry(entry, categoryId, name, note, date)
                        } else {
                            viewModel.addFoodEntry(categoryId, name, note, date)
                        }
                    },
                    onDone = {
                        editingFoodEntry = null
                        viewModel.closeEntryScreen()
                    },
                    onSaveAndAddAnother = { categoryId, name, note, date ->
                        viewModel.addFoodEntry(categoryId, name, note, date)
                    },
                    onCreateCategory = { name, icon, onCreated ->
                        viewModel.createCategory(name, icon, LedgerType.FOOD, TaskSection.UNIQUE, onCreated)
                    },
                    onBack = {
                        editingFoodEntry = null
                        viewModel.closeEntryScreen()
                    }
                )
            }
        }
        return
    }

    // Managing categories is a full page without the bottom bar
    if (showSettingsScreen && showCategoryManagement) {
        CategorySettingsScreen(
            categories = categories.values.toList(),
            onDeleteCategory = { category -> viewModel.requestDeleteCategory(category) },
            onEditCategory = { category, newName, newIcon -> viewModel.updateCategory(category, newName, newIcon) },
            onAddCategory = { name, icon, ledgerType, section -> viewModel.addCategory(name, icon, ledgerType, section) },
            onMoveCategory = { category, section -> viewModel.setCategorySection(category, section) },
            onBack = { viewModel.closeCategoryManagement() }
        )
        return
    }

    // The four main tabs share one bottom bar; only the content above it slides
    val currentTab = when {
        showReportsScreen -> StickerTab.REPORTS
        showRewardsScreen -> StickerTab.REWARDS
        showSettingsScreen -> StickerTab.PROFILE
        else -> StickerTab.LEDGER
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                // Swipe left or right anywhere on the screen to change tabs
                .pointerInput(currentTab) {
                    val swipeDistance = 80.dp.toPx()
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onDragCancel = { totalDrag = 0f },
                        onDragEnd = {
                            val tabs = StickerTab.values()
                            val index = currentTab.ordinal
                            if (totalDrag < -swipeDistance && index < tabs.size - 1) {
                                onTab(tabs[index + 1])
                            } else if (totalDrag > swipeDistance && index > 0) {
                                onTab(tabs[index - 1])
                            }
                        },
                        onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount }
                    )
                }
        ) {
            AnimatedContent(
                targetState = currentTab,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    // Moving to a tab on the right slides left, and the other way around
                    val forward = targetState.ordinal > initialState.ordinal
                    (fadeIn(animationSpec = tween(250)) +
                            slideInHorizontally(animationSpec = tween(250)) { width -> if (forward) width / 3 else -width / 3 })
                        .togetherWith(
                            fadeOut(animationSpec = tween(250)) +
                                    slideOutHorizontally(animationSpec = tween(250)) { width -> if (forward) -width / 3 else width / 3 }
                        )
                },
                label = "tabSwitch"
            ) { tab ->
                when (tab) {
                    StickerTab.LEDGER -> {
                        Column(modifier = Modifier.fillMaxSize()) {

                            Column(
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StickerSwitcher(
                                    options = listOf("Productivity", "Food"),
                                    selectedIndex = if (selectedLedger == SelectedLedger.PRODUCTIVITY) 0 else 1,
                                    onSelect = { index ->
                                        viewModel.selectLedger(
                                            if (index == 0) SelectedLedger.PRODUCTIVITY else SelectedLedger.FOOD
                                        )
                                    }
                                )

                                SummaryCard(ledger = selectedLedger, viewModel = viewModel)
                            }

                            Box(modifier = Modifier.weight(1f)) {

                                AnimatedContent(
                                    targetState = selectedLedger,
                                    modifier = Modifier.fillMaxSize(),
                                    transitionSpec = {
                                        (fadeIn(animationSpec = tween(220)) + slideInHorizontally(animationSpec = tween(220)) { width -> width / 4 })
                                            .togetherWith(fadeOut(animationSpec = tween(220)) + slideOutHorizontally(animationSpec = tween(220)) { width -> -width / 4 })
                                    },
                                    label = "ledgerSwitch"
                                ) { ledger ->
                                    when (ledger) {
                                        SelectedLedger.PRODUCTIVITY -> {
                                            // Grouped once per change to the entries, not on every redraw
                                            val groupedByDate = remember(productivityEntries) {
                                                productivityEntries.groupBy { it.date }
                                                    .mapValues { (_, day) -> day.groupBy { it.time.substring(0, 2) } }
                                            }
                                            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
                                                groupedByDate.forEach { (date, groupedByHour) ->
                                                    item(key = "date-$date", contentType = "date") { DateHeader(date) }
                                                    groupedByHour.forEach { (hour, hourEntries) ->
                                                        item(key = "hour-$date-$hour", contentType = "hour") { HourHeader(hour) }
                                                        item(key = "group-$date-$hour", contentType = "group") {
                                                            EntryGroup(
                                                                entries = hourEntries.map { entry ->
                                                                    {
                                                                        val category = categories[entry.categoryId]
                                                                        EntryContent(
                                                                            categoryId = entry.categoryId,
                                                                            icon = category?.icon ?: "❓",
                                                                            categoryName = category?.name ?: "Unknown",
                                                                            note = entry.note,
                                                                            trailing = legacyDuration(entry),
                                                                            onClick = { selectedProductivityEntry = entry }
                                                                        )
                                                                    }
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        SelectedLedger.FOOD -> {
                                            // Grouped once per change to the entries, not on every redraw
                                            val groupedByDate = remember(foodEntries) {
                                                foodEntries.groupBy { it.date }
                                                    .mapValues { (_, day) -> day.groupBy { it.time.substring(0, 2) } }
                                            }
                                            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
                                                groupedByDate.forEach { (date, groupedByHour) ->
                                                    item(key = "date-$date", contentType = "date") { DateHeader(date) }
                                                    groupedByHour.forEach { (hour, hourEntries) ->
                                                        item(key = "hour-$date-$hour", contentType = "hour") { HourHeader(hour) }
                                                        item(key = "group-$date-$hour", contentType = "group") {
                                                            EntryGroup(
                                                                entries = hourEntries.map { entry ->
                                                                    {
                                                                        val category = categories[entry.categoryId]
                                                                        EntryContent(
                                                                            categoryId = entry.categoryId,
                                                                            icon = category?.icon ?: "❓",
                                                                            categoryName = "${category?.name ?: "Unknown"} - ${entry.name}",
                                                                            note = entry.note,
                                                                            trailing = "",
                                                                            onClick = { selectedFoodEntry = entry }
                                                                        )
                                                                    }
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                StickerButton(
                                    onClick = { viewModel.openEntryScreen() },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 16.dp, bottom = 8.dp)
                                        .size(64.dp),
                                    fill = c.mint,
                                    radius = 18.dp,
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add entry", modifier = Modifier.size(32.dp))
                                }
                            }

                        }
                    }

                    StickerTab.REPORTS -> {
                        val productivitySlices by viewModel.productivityReportData.collectAsState()
                        val foodSlices by viewModel.foodReportData.collectAsState()
                        val reportMonth by viewModel.reportMonth.collectAsState()
                        val weeklyActivity by viewModel.weeklyActivity.collectAsState()
                        val reportWeek by viewModel.reportWeek.collectAsState()
                        val reportEntries by viewModel.productivityEntries.collectAsState()
                        ReportsScreen(
                            productivitySlices = productivitySlices,
                            foodSlices = foodSlices,
                            weeklyActivity = weeklyActivity,
                            taskDates = remember(reportEntries) { reportEntries.map { it.date } },
                            reportWeek = reportWeek,
                            onWeekChange = { viewModel.setReportWeek(it) },
                            selectedMonth = reportMonth,
                            onMonthChange = { viewModel.setReportMonth(it) },
                            onBack = { showReportsScreen = false }
                        )
                    }

                    StickerTab.REWARDS -> {
                        val streakDays by viewModel.streakDays.collectAsState()
                        val loggedDates by viewModel.loggedDates.collectAsState()
                        val coins by viewModel.coins.collectAsState()
                        val quests by viewModel.quests.collectAsState()
                        LaunchedEffect(Unit) { viewModel.refreshToday() }
                        val goalDays by viewModel.goalDaysThisWeek.collectAsState()
                        val appTheme by viewModel.appTheme.collectAsState()
                        val ownedThemes by viewModel.ownedThemes.collectAsState()
                        val darkMode by viewModel.isDarkTheme.collectAsState()
                        RewardsScreen(
                            activeTheme = appTheme,
                            ownedThemes = ownedThemes,
                            darkMode = darkMode,
                            onBuyTheme = { viewModel.buyTheme(it) },
                            onSelectTheme = { viewModel.selectTheme(it) },
                            coins = coins,
                            quests = quests,
                            goalDays = goalDays,
                            onClaim = { viewModel.claimQuests(it) },
                            onCreateReading = {
                                viewModel.addCategory("Reading", "MenuBook", LedgerType.PRODUCTIVITY, TaskSection.UNIQUE)
                            },
                            streakDays = streakDays,
                            loggedDates = loggedDates,
                            onBack = { showRewardsScreen = false }
                        )
                    }

                    StickerTab.PROFILE -> {
                        val notificationConfig by viewModel.notificationConfig.collectAsState()
                        when (profilePage) {
                            ProfilePage.HOME -> ProfileScreen(
                                viewModel = viewModel,
                                onOpen = { profilePage = it },
                                onBack = { viewModel.closeSettingsScreen() }
                            )
                            ProfilePage.STICKERS, ProfilePage.SCRAPBOOK -> ComingSoonScreen(
                                page = profilePage,
                                onBack = { profilePage = ProfilePage.HOME }
                            )
                            ProfilePage.ABOUT -> AboutScreen(onBack = { profilePage = ProfilePage.HOME })
                            ProfilePage.SETTINGS -> {
                                if (showNotificationSettings) {
                                    NotificationSettingsScreen(
                                        config = notificationConfig,
                                        onConfigChange = { viewModel.updateNotificationConfig(it) },
                                        onTurnOff = {
                                            viewModel.updateNotificationConfig(notificationConfig.copy(enabled = false))
                                            showNotificationSettings = false
                                        },
                                        onBack = { showNotificationSettings = false }
                                    )
                                } else {
                                    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
                                    val promotionThreshold by viewModel.promotionThreshold.collectAsState()
                                    SettingsScreen(
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = { viewModel.toggleTheme() },
                                        onManageCategories = { viewModel.openCategoryManagement() },
                                        promotionThreshold = promotionThreshold,
                                        onPromotionThresholdChange = { viewModel.setPromotionThreshold(it) },
                                        notificationConfig = notificationConfig,
                                        onNotificationConfigChange = { viewModel.updateNotificationConfig(it) },
                                        onOpenNotificationSettings = { showNotificationSettings = true },
                                        onBack = { profilePage = ProfilePage.HOME }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        StickerNavBar(active = currentTab, onSelect = onTab)
    }
}

@Composable
fun SummaryCard(ledger: SelectedLedger, viewModel: LedgerViewModel) {
    val c = StickerTheme.colors
    val monthLabel = remember {
        java.text.SimpleDateFormat("MMM", java.util.Locale.getDefault()).format(java.util.Date()).uppercase()
    }

    StickerCard(
        modifier = Modifier.fillMaxWidth(),
        fill = c.pink,
        contentColor = c.onPastel
    ) {
        when (ledger) {
            SelectedLedger.PRODUCTIVITY -> {
                val count = viewModel.currentMonthProductivityCount.collectAsState().value
                Text("$monthLabel - TASKS DONE", style = MaterialTheme.typography.labelMedium)
                Text(
                    if (count == 1) "1 TASK" else "$count TASKS",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            SelectedLedger.FOOD -> {
                val count = viewModel.currentMonthFoodCount.collectAsState().value
                Text("$monthLabel - MEALS", style = MaterialTheme.typography.labelMedium)
                Text("TOTAL MEAL LOGGED | $count", style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}

@Composable
fun DateHeader(date: String) {
    Text(
        text = formatDateForDisplay(date),
        style = MaterialTheme.typography.titleMedium,
        color = StickerTheme.colors.muted,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun HourHeader(hour: String) {
    Text(
        text = "$hour:00",
        style = MaterialTheme.typography.labelLarge,
        color = StickerTheme.colors.muted,
        modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 2.dp)
    )
}

@Composable
fun EntryGroup(entries: List<@Composable () -> Unit>) {
    val c = StickerTheme.colors
    val lineColor = c.outline.copy(alpha = 0.35f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            // The side line is drawn directly, so the row doesn't have to be measured twice
            .drawBehind { drawRect(lineColor, size = Size(3.dp.toPx(), size.height)) }
            .padding(start = 15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        entries.forEach { it() }
    }
}

@Composable
fun EntryContent(
    categoryId: Long,
    icon: String,
    categoryName: String,
    note: String?,
    trailing: String,
    onClick: () -> Unit
) {
    StickerCard(
        modifier = Modifier.fillMaxWidth(),
        radius = 16.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StickerSwatch(emoji = icon, color = categoryColor(categoryId))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(categoryName, style = MaterialTheme.typography.titleSmall)
                if (!note.isNullOrBlank()) {
                    Text(
                        note,
                        style = MaterialTheme.typography.bodySmall,
                        color = StickerTheme.colors.muted
                    )
                }
            }
            if (trailing.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(trailing, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

// Entries logged before the switch to task counting still carry a duration; new ones have none
fun legacyDuration(entry: ProductivityEntry): String =
    if (entry.hours > 0 || entry.minutes > 0) "${entry.hours}h ${entry.minutes}m" else ""