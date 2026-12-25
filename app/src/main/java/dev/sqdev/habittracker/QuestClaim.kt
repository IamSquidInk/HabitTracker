package dev.sqdev.habittracker

import androidx.room.Entity

// One row per quest completed per day. The (date, questKey) key means a quest pays only once a day,
// and deleting the entry that completed it doesn't remove the coins.
@Entity(tableName = "quest_claims", primaryKeys = ["date", "questKey"])
data class QuestClaim(
    val date: String,
    val questKey: String,
    val coins: Int
)