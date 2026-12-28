package dev.sqdev.habittracker.ui.theme

/** The themes in the coin shop. PURPLE is free. */
enum class AppTheme(val title: String, val price: Int, val note: String) {
    PURPLE("Classic Purple", 0, "Light and dark"),
    BERRY("Strawberry Milk", 40, "Light only"),
    MATCHA("Matcha Garden", 40, "Light only"),
    REEF("Coral Reef", 60, "Dark mode: Deep Sea Glow")
}