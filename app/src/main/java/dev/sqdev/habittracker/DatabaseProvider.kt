package dev.sqdev.habittracker

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val STARTER_CHORES = listOf(
        "Wash dishes" to "Restaurant",
        "Do laundry" to "LocalLaundryService",
        "Clean litter box" to "Pets",
        "Take out trash" to "Delete",
        "Tidy room" to "CleaningServices"
    )

    // v1 -> v2: tasks get a section and an "autoManaged" flag, plus the starter chores
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE categories ADD COLUMN section TEXT NOT NULL DEFAULT 'UNIQUE'")
            db.execSQL("ALTER TABLE categories ADD COLUMN autoManaged INTEGER NOT NULL DEFAULT 1")
            STARTER_CHORES.forEach { (name, icon) ->
                db.execSQL(
                    "INSERT INTO categories (name, icon, ledgerType, isCustom, isDeleted, section, autoManaged) " +
                            "VALUES (?, ?, 'PRODUCTIVITY', 0, 0, 'USUAL', 0)",
                    arrayOf<Any>(name, icon)
                )
            }
        }
    }
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "habit_tracker_db"
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedDefaults(getDatabase(context).categoryDao())
                        }
                    }
                })
                .build()
            INSTANCE = instance
            instance
        }
    }

    private suspend fun seedDefaults(dao: CategoryDao) {
        val foodDefaults = listOf(
            "Breakfast" to "FreeBreakfast",
            "Lunch" to "LunchDining",
            "Dinner" to "DinnerDining",
            "Snack" to "Cookie"
        )
        val uniqueDefaults = listOf(
            "Exercise" to "FitnessCenter",
            "Coding" to "Code",
            "Studying" to "School",
            "Reading" to "MenuBook"
        )

        foodDefaults.forEach { (name, icon) ->
            dao.insert(Category(name = name, icon = icon, ledgerType = LedgerType.FOOD, isCustom = false))
        }
        STARTER_CHORES.forEach { (name, icon) ->
            dao.insert(
                Category(
                    name = name, icon = icon, ledgerType = LedgerType.PRODUCTIVITY,
                    isCustom = false, section = TaskSection.USUAL, autoManaged = false
                )
            )
        }
        uniqueDefaults.forEach { (name, icon) ->
            dao.insert(
                Category(
                    name = name, icon = icon, ledgerType = LedgerType.PRODUCTIVITY,
                    isCustom = false, section = TaskSection.UNIQUE
                )
            )
        }
    }
}