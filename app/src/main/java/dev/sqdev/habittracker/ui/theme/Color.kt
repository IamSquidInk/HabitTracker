package dev.sqdev.habittracker.ui.theme

import androidx.compose.ui.graphics.Color

// Sticker pastels
val StickerMint = Color(0xFFA8EBD0)
val StickerPeach = Color(0xFFFFC9A8)
val StickerButter = Color(0xFFFFE98A)
val StickerPink = Color(0xFFFFB8D9)
val StickerSky = Color(0xFFB8DFFF)
val StickerLilac = Color(0xFFD4C2FF)
val StickerLime = Color(0xFFD8F2A0)
val StickerCoral = Color(0xFFFFB3A7)

// Category colors cycle through this list (see categoryColor)
val StickerCategoryPalette = listOf(
    StickerMint, StickerPeach, StickerButter, StickerPink,
    StickerSky, StickerLilac, StickerLime, StickerCoral
)

// Light theme
val LightBg = Color(0xFFE6DAFF)
val LightCard = Color(0xFFFFFFFF)
val LightInk = Color(0xFF2E1F5E)
val LightMuted = Color(0xFF5A4A8A)

// Dark theme
val DarkBg = Color(0xFF1B1430)
val DarkCard = Color(0xFF2B2148)
val DarkInk = Color(0xFFF4EEFF)
val DarkMuted = Color(0xFFC9BCF0)
val DarkOutline = Color(0xFFBBA8F5)
val DarkShadow = Color(0xFF0B0718)

// Text/icons that sit on top of pastel fills always use this dark purple
val OnPastel = Color(0xFF2E1F5E)