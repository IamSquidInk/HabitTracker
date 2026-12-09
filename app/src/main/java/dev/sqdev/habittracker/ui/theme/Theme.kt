package dev.sqdev.habittracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StickerColors(
    val bg: Color,
    val card: Color,
    val ink: Color,        // main text color
    val muted: Color,      // secondary text
    val outline: Color,    // sticker border
    val shadow: Color,     // hard offset shadow
    val onPastel: Color,   // text/icons on pastel fills
    val mint: Color = StickerMint,
    val peach: Color = StickerPeach,
    val butter: Color = StickerButter,
    val pink: Color = StickerPink,
    val lilac: Color = StickerLilac
)

private val LightStickerColors = StickerColors(
    bg = LightBg, card = LightCard, ink = LightInk, muted = LightMuted,
    outline = LightInk, shadow = LightInk, onPastel = OnPastel
)

private val DarkStickerColors = StickerColors(
    bg = DarkBg, card = DarkCard, ink = DarkInk, muted = DarkMuted,
    outline = DarkOutline, shadow = DarkShadow, onPastel = OnPastel
)

val LocalStickerColors = staticCompositionLocalOf { LightStickerColors }

object StickerTheme {
    val colors: StickerColors
        @Composable
        @ReadOnlyComposable
        get() = LocalStickerColors.current
}

private val StickerShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF6B4FD8),
    onPrimary = Color.White,
    primaryContainer = StickerButter,
    onPrimaryContainer = LightInk,
    secondary = LightMuted,
    onSecondary = Color.White,
    background = LightBg,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightBg,
    onSurfaceVariant = LightMuted,
    outline = LightInk,
    outlineVariant = Color(0xFFB9A8E8),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = DarkOutline,
    onPrimary = OnPastel,
    primaryContainer = StickerButter,
    onPrimaryContainer = OnPastel,
    secondary = DarkMuted,
    onSecondary = OnPastel,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF4A3D78),
    error = Color(0xFFFF8A8A),
    onError = OnPastel
)

@Composable
fun HabitTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalStickerColors provides (if (darkTheme) DarkStickerColors else LightStickerColors)
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = StickerTypography,
            shapes = StickerShapes,
            content = content
        )
    }
}