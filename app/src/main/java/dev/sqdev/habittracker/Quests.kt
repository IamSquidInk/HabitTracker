package dev.sqdev.habittracker

// Each day shows one quest from every slot
enum class QuestSlot { CHORE, MEAL, ACTIVITY, BONUS }

// The names are saved with each claim, so don't rename an existing one
enum class Quest(val title: String, val coins: Int, val icon: String, val slot: QuestSlot) {
    CHORE("Record 1 chore", 2, "CleaningServices", QuestSlot.CHORE),
    TWO_CHORES("Record 2 chores", 3, "CleaningServices", QuestSlot.CHORE),

    MEAL("Log 1 meal", 2, "LunchDining", QuestSlot.MEAL),
    TWO_MEALS("Log 2 meals", 3, "DinnerDining", QuestSlot.MEAL),
    THREE_MEALS("Log 3 meals", 4, "FreeBreakfast", QuestSlot.MEAL),

    UNIQUE("Do 1 unique activity", 3, "FitnessCenter", QuestSlot.ACTIVITY),
    TWO_DIFFERENT("Do 2 different tasks", 3, "School", QuestSlot.ACTIVITY),
    THREE_TASKS("Finish 3 tasks", 4, "Code", QuestSlot.ACTIVITY),

    READ("Read a book", 5, "MenuBook", QuestSlot.BONUS),
    EARLY_BIRD("Record a task before noon", 4, "FreeBreakfast", QuestSlot.BONUS),
    MEAL_REMARK("Add a remark to a meal", 3, "Cookie", QuestSlot.BONUS)
}

/** The quests for a date. Same date, same quests; the next day, every slot moves to its next one. */
fun questsFor(date: String): List<Quest> {
    val dayNumber = dateStringToMillis(date) / 86_400_000L
    return QuestSlot.values().map { slot ->
        val pool = Quest.values().filter { it.slot == slot }
        pool[(dayNumber % pool.size).toInt()]
    }
}

data class QuestStatus(val quest: Quest, val completed: Boolean, val claimed: Boolean, val needsCategory: Boolean) {
    val claimable: Boolean get() = completed && !claimed
}

fun isReadingCategory(category: Category): Boolean =
    category.ledgerType == LedgerType.PRODUCTIVITY &&
            (category.name.contains("read", ignoreCase = true) ||
                    category.name.contains("book", ignoreCase = true))

/** Which quests today's entries have completed. */
fun completedQuests(
    today: String,
    productivity: List<ProductivityEntry>,
    food: List<FoodEntry>,
    categories: Map<Long, Category>
): List<Quest> {
    val todayEntries = productivity.filter { it.date == today }
    val tasks = todayEntries.mapNotNull { categories[it.categoryId] }
    val meals = food.filter { it.date == today }
    val chores = tasks.count { it.section == TaskSection.USUAL }

    return buildList {
        if (chores >= 1) add(Quest.CHORE)
        if (chores >= 2) add(Quest.TWO_CHORES)
        if (meals.size >= 1) add(Quest.MEAL)
        if (meals.size >= 2) add(Quest.TWO_MEALS)
        if (meals.size >= 3) add(Quest.THREE_MEALS)
        if (tasks.any { it.section == TaskSection.UNIQUE }) add(Quest.UNIQUE)
        if (tasks.distinctBy { it.id }.size >= 2) add(Quest.TWO_DIFFERENT)
        if (tasks.size >= 3) add(Quest.THREE_TASKS)
        if (tasks.any(::isReadingCategory)) add(Quest.READ)
        if (todayEntries.any { it.time < "12:00" }) add(Quest.EARLY_BIRD)
        if (meals.any { !it.note.isNullOrBlank() }) add(Quest.MEAL_REMARK)
    }
}