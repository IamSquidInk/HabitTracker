package dev.sqdev.habittracker

import android.content.Context
import android.content.SharedPreferences
import androidx.room.*
import org.json.JSONArray
import org.json.JSONObject

@Dao
interface BackupDao {
    // Includes deleted categories, because old entries still point to them
    @Query("SELECT * FROM categories") suspend fun categories(): List<Category>
    @Query("SELECT * FROM productivity_entries") suspend fun productivity(): List<ProductivityEntry>
    @Query("SELECT * FROM food_entries") suspend fun food(): List<FoodEntry>
    @Query("SELECT * FROM quest_claims") suspend fun claims(): List<QuestClaim>

    @Insert suspend fun addCategories(items: List<Category>)
    @Insert suspend fun addProductivity(items: List<ProductivityEntry>)
    @Insert suspend fun addFood(items: List<FoodEntry>)
    @Insert suspend fun addClaims(items: List<QuestClaim>)

    @Query("DELETE FROM productivity_entries") suspend fun clearProductivity()
    @Query("DELETE FROM food_entries") suspend fun clearFood()
    @Query("DELETE FROM categories") suspend fun clearCategories()
    @Query("DELETE FROM quest_claims") suspend fun clearClaims()
}

private const val BACKUP_VERSION = 1
private val PREF_FILES = listOf("habit_tracker_prefs", "notification_settings")

/** Everything in the app, as one JSON text. */
suspend fun buildBackup(context: Context, db: AppDatabase): String {
    val dao = db.backupDao()
    val root = JSONObject().put("app", "habittracker").put("version", BACKUP_VERSION)

    db.withTransaction {
        root.put("categories", JSONArray(dao.categories().map {
            JSONObject().put("id", it.id).put("name", it.name).put("icon", it.icon)
                .put("ledgerType", it.ledgerType.name).put("isCustom", it.isCustom)
                .put("isDeleted", it.isDeleted).put("section", it.section.name)
                .put("autoManaged", it.autoManaged)
        }))
        root.put("productivity", JSONArray(dao.productivity().map {
            JSONObject().put("id", it.id).put("categoryId", it.categoryId).put("date", it.date)
                .put("time", it.time).put("hours", it.hours).put("minutes", it.minutes)
                .put("note", it.note ?: JSONObject.NULL)
        }))
        root.put("food", JSONArray(dao.food().map {
            JSONObject().put("id", it.id).put("categoryId", it.categoryId).put("name", it.name)
                .put("date", it.date).put("time", it.time).put("note", it.note ?: JSONObject.NULL)
        }))
        root.put("claims", JSONArray(dao.claims().map {
            JSONObject().put("date", it.date).put("questKey", it.questKey).put("coins", it.coins)
        }))
    }

    val settings = JSONObject()
    PREF_FILES.forEach { file ->
        val values = JSONObject()
        context.getSharedPreferences(file, Context.MODE_PRIVATE).all.forEach { (key, value) -> values.put(key, value) }
        settings.put(file, values)
    }
    return root.put("settings", settings).toString(2)
}

private fun <T> JSONArray.items(read: (JSONObject) -> T): List<T> = List(length()) { read(getJSONObject(it)) }
private fun JSONObject.textOrNull(key: String): String? = if (isNull(key)) null else getString(key)

/** Replaces everything with the backup. Throws without changing anything if the file isn't a valid backup. */
suspend fun restoreBackup(context: Context, db: AppDatabase, text: String) {
    val root = JSONObject(text)
    require(root.getString("app") == "habittracker" && root.getInt("version") == BACKUP_VERSION)

    // Read the whole file before touching anything
    val categories = root.getJSONArray("categories").items {
        Category(
            id = it.getLong("id"), name = it.getString("name"), icon = it.getString("icon"),
            ledgerType = LedgerType.valueOf(it.getString("ledgerType")), isCustom = it.getBoolean("isCustom"),
            isDeleted = it.getBoolean("isDeleted"), section = TaskSection.valueOf(it.getString("section")),
            autoManaged = it.getBoolean("autoManaged")
        )
    }
    val productivity = root.getJSONArray("productivity").items {
        ProductivityEntry(
            id = it.getLong("id"), categoryId = it.getLong("categoryId"), date = it.getString("date"),
            time = it.getString("time"), hours = it.getInt("hours"), minutes = it.getInt("minutes"),
            note = it.textOrNull("note")
        )
    }
    val food = root.getJSONArray("food").items {
        FoodEntry(
            id = it.getLong("id"), categoryId = it.getLong("categoryId"), name = it.getString("name"),
            date = it.getString("date"), time = it.getString("time"), note = it.textOrNull("note")
        )
    }
    val claims = root.getJSONArray("claims").items {
        QuestClaim(it.getString("date"), it.getString("questKey"), it.getInt("coins"))
    }
    val settings = root.getJSONObject("settings")

    val dao = db.backupDao()
    db.withTransaction {
        dao.clearProductivity()
        dao.clearFood()
        dao.clearCategories()
        dao.clearClaims()
        dao.addCategories(categories)
        dao.addProductivity(productivity)
        dao.addFood(food)
        dao.addClaims(claims)
    }

    PREF_FILES.forEach { file ->
        val values = settings.optJSONObject(file) ?: return@forEach
        val editor: SharedPreferences.Editor = context.getSharedPreferences(file, Context.MODE_PRIVATE).edit().clear()
        values.keys().forEach { key ->
            when (val value = values.get(key)) {
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is String -> editor.putString(key, value)
            }
        }
        editor.apply()
    }
}