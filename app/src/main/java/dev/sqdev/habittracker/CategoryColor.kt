package dev.sqdev.habittracker

import androidx.compose.ui.graphics.Color
import dev.sqdev.habittracker.ui.theme.OnPastel
import dev.sqdev.habittracker.ui.theme.StickerCategoryPalette

// Each category gets one of the sticker pastels, cycling by id.
fun categoryColor(categoryId: Long): Color =
    StickerCategoryPalette[categoryId.mod(StickerCategoryPalette.size)]

val CategoryEntryTextColor: Color = OnPastel