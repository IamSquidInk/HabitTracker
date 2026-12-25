package dev.sqdev.habittracker

enum class Quest(val title: String, val coins: Int, val icon: String) {
    CHORE("Record 1 chore", 2, "CleaningServices"),
    MEAL("Log 1 meal", 2, "LunchDining"),
    UNIQUE("Do 1 unique activity", 3, "FitnessCenter"),
    READ("Read a book", 5, "MenuBook")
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
    val tasks = productivity.filter { it.date == today }.mapNotNull { categories[it.categoryId] }
    return buildList {
        if (tasks.any { it.section == TaskSection.USUAL }) add(Quest.CHORE)
        if (food.any { it.date == today }) add(Quest.MEAL)
        if (tasks.any { it.section == TaskSection.UNIQUE }) add(Quest.UNIQUE)
        if (tasks.any(::isReadingCategory)) add(Quest.READ)
    }
}