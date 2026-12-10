package dev.sqdev.habittracker

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LedgerType {
    PRODUCTIVITY,
    FOOD
}

enum class TaskSection {
    USUAL,   // Usual chores
    UNIQUE   // Unique activities
}

@Entity(tableName = "categories")

data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String,
    val ledgerType: LedgerType,
    val isCustom: Boolean = true,
    val isDeleted: Boolean = false,
    val section: TaskSection = TaskSection.UNIQUE,
    // false = the monthly promote/demote check leaves this task alone (default chores, or moved by hand)
    val autoManaged: Boolean = true
)