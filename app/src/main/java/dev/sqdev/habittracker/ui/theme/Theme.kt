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
    val lilac: Color = StickerLilac,
    val sky: Color = StickerSky
)

private val LightStickerColors = StickerColors(
    bg = LightBg, card = LightCard, ink = LightInk, muted = LightMuted,
    outline = LightInk, shadow = LightInk, onPastel = OnPastel
)

private val DarkStickerColors = StickerColors(
    bg = DarkBg, card = DarkCard, ink = DarkInk, muted = DarkMuted,
    outline = DarkOutline, shadow = DarkShadow, onPastel = OnPastel
)

private val BerryColors = StickerColors(
    bg = Color(0xFFFFE3EC), card = Color(0xFFFFFFFF), ink = Color(0xFF3D1024), muted = Color(0xFF7A4A5E),
    outline = Color(0xFF8A2E55), shadow = Color(0xFF8A2E55), onPastel = Color(0xFF3D1024),
    mint = Color(0xFFFF9EBC), peach = Color(0xFFFFCBB8), butter = Color(0xFFFFD1DE),
    pink = Color(0xFFFF8FB3), lilac = Color(0xFFF3C4E8), sky = Color(0xFFFFC2D6)
)
private val MatchaColors = StickerColors(
    bg = Color(0xFFE4F0D8), card = Color(0xFFFFFDF4), ink = Color(0xFF1F2E1A), muted = Color(0xFF55684B),
    outline = Color(0xFF3F5E35), shadow = Color(0xFF3F5E35), onPastel = Color(0xFF1F2E1A),
    mint = Color(0xFFB5D99A), peach = Color(0xFFF5D3A8), butter = Color(0xFFF3E7A9),
    pink = Color(0xFFF5C6B8), lilac = Color(0xFFD6E5BE), sky = Color(0xFFC9E3AC)
)
private val ReefColors = StickerColors(
    bg = Color(0xFFD5F1F4), card = Color(0xFFFFFFFF), ink = Color(0xFF07303D), muted = Color(0xFF3D6672),
    outline = Color(0xFF135E75), shadow = Color(0xFF135E75), onPastel = Color(0xFF07303D),
    mint = Color(0xFF8FE0D6), peach = Color(0xFFFFC4B0), butter = Color(0xFFFFE3A3),
    pink = Color(0xFFFFB0A0), lilac = Color(0xFFBFE3FF), sky = Color(0xFFFFC4B0)
)
// A shadow that is not fully opaque is drawn as a soft glow (see stickerCard)
private val DeepSeaColors = StickerColors(
    bg = Color(0xFF14181D), card = Color(0xFF222831), ink = Color(0xFFEAFBFF), muted = Color(0xFF9CC9D6),
    outline = Color(0xFF35D6FF), shadow = Color(0xFD35D6FF), onPastel = Color(0xFF07242C),
    mint = Color(0xFF4DF3E0), peach = Color(0xFF6FF2C4), butter = Color(0xFF35D6FF),
    pink = Color(0xFF8AB8FF), lilac = Color(0xFF7FE7FF), sky = Color(0xFF9AE9FF)
)

/** The colors for a theme. Also used by the shop to preview them. */
fun stickerColorsFor(theme: AppTheme, darkTheme: Boolean): StickerColors = when (theme) {
    AppTheme.PURPLE -> if (darkTheme) DarkStickerColors else LightStickerColors
    AppTheme.BERRY -> BerryColors
    AppTheme.MATCHA -> MatchaColors
    AppTheme.REEF -> if (darkTheme) DeepSeaColors else ReefColors
}

// Material components (dialogs, text fields, switches) get matching colors
private fun schemeFor(c: StickerColors, dark: Boolean) =
    (if (dark) DarkScheme else LightScheme).copy(
        primary = c.outline, onPrimary = c.card,
        primaryContainer = c.butter, onPrimaryContainer = c.onPastel,
        secondary = c.muted, onSecondary = c.card,
        background = c.bg, onBackground = c.ink,
        surface = c.card, onSurface = c.ink,
        surfaceVariant = if (dark) c.card else c.bg, onSurfaceVariant = c.muted,
        outline = c.outline, outlineVariant = c.muted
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
    theme: AppTheme = AppTheme.PURPLE,
    content: @Composable () -> Unit
) {
    val colors = stickerColorsFor(theme, darkTheme)
    // Only Purple and Coral Reef have a dark version
    val dark = darkTheme && (theme == AppTheme.PURPLE || theme == AppTheme.REEF)
    val scheme = when {
        theme != AppTheme.PURPLE -> schemeFor(colors, dark)
        dark -> DarkScheme
        else -> LightScheme
    }
    CompositionLocalProvider(LocalStickerColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = StickerTypography,
            shapes = StickerShapes,
            content = content
        )
    }
}