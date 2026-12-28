package dev.sqdev.habittracker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.AppTheme
import dev.sqdev.habittracker.ui.theme.StickerColors
import dev.sqdev.habittracker.ui.theme.StickerTheme
import dev.sqdev.habittracker.ui.theme.stickerColorsFor

/** Buy themes with coins, and switch between the ones you own. */
@Composable
fun ThemeShopDialog(
    coins: Int,
    active: AppTheme,
    owned: Set<AppTheme>,
    darkMode: Boolean,
    onBuy: (AppTheme) -> Unit,
    onSelect: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    val c = StickerTheme.colors
    // The first tap on a price asks to confirm, so coins aren't spent by accident
    var confirming by remember { mutableStateOf<AppTheme?>(null) }

    StickerDialog(
        onDismissRequest = onDismiss,
        title = "Coin shop",
        dashedBorder = true,
        buttons = {
            // takes the whole button row, so Close can sit in the middle
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                StickerButton(
                    onClick = onDismiss,
                    modifier = Modifier.width(160.dp),
                    fill = c.card,
                    contentColor = c.ink
                ) { Text("Close") }
            }
        }
    ) {
        Column(
            modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("You have $coins coins", style = MaterialTheme.typography.titleSmall)

            // Two themes per row: preview on top, then name, note and button
            AppTheme.values().toList().chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { theme ->
                        // Each theme sits on its own outlined card
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .stickerCard(
                                    fill = c.card,
                                    outline = c.outline,
                                    shadow = c.shadow,
                                    radius = 18.dp,
                                    offset = 0.dp
                                )
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ThemePreview(stickerColorsFor(theme, darkMode))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(theme.title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                            Text(theme.note, style = MaterialTheme.typography.bodySmall, color = c.muted, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(6.dp))
                            when {
                                theme == active -> Text("In use", style = MaterialTheme.typography.labelLarge, color = c.muted)
                                theme in owned -> StickerButton(onClick = { onSelect(theme) }, fill = c.mint) { Text("Use") }
                                else -> StickerButton(
                                    onClick = {
                                        if (confirming == theme) {
                                            onBuy(theme)
                                            confirming = null
                                        } else confirming = theme
                                    },
                                    enabled = coins >= theme.price,
                                    fill = if (confirming == theme) c.pink else c.butter
                                ) {
                                    Text(if (confirming == theme) "Buy?" else "${theme.price} coins")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A tiny drawing of the Rewards screen in a theme's colors. */
@Composable
private fun ThemePreview(colors: StickerColors) {
    val frame = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .size(width = 96.dp, height = 150.dp)
            .background(colors.bg, frame)
            .border(2.dp, colors.outline, frame)
            .padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Title and coin button
        Row(verticalAlignment = Alignment.CenterVertically) {
            Block(colors.ink, Modifier.width(30.dp).height(6.dp))
            Spacer(Modifier.weight(1f))
            Block(colors.butter, Modifier.width(20.dp).height(10.dp), colors.outline)
        }
        // Streak card
        MiniCard(colors.sky, colors.outline) {
            Block(colors.onPastel, Modifier.width(34.dp).height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(7) { Block(if (it < 5) colors.mint else colors.card, Modifier.weight(1f).height(10.dp), colors.outline) }
            }
        }
        // Quest card with its progress bar
        MiniCard(colors.card, colors.outline) {
            repeat(2) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Block(if (it == 0) colors.pink else colors.butter, Modifier.size(10.dp), colors.outline)
                    Spacer(Modifier.width(4.dp))
                    Block(colors.ink, Modifier.width(22.dp).height(4.dp))
                    Spacer(Modifier.weight(1f))
                    Block(colors.mint, Modifier.width(18.dp).height(9.dp), colors.outline)
                }
            }
            Block(colors.mint, Modifier.fillMaxWidth(0.6f).height(6.dp), colors.outline)
        }
        Spacer(Modifier.weight(1f))
        // Bottom bar
        Block(colors.card, Modifier.fillMaxWidth().height(12.dp), colors.outline)
    }
}

@Composable
private fun MiniCard(fill: Color, outline: Color, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(7.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(fill, shape)
            .border(1.5.dp, outline, shape)
            .padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content
    )
}

@Composable
private fun Block(fill: Color, modifier: Modifier, outline: Color? = null) {
    val shape = RoundedCornerShape(3.dp)
    Box(modifier.background(fill, shape).then(if (outline != null) Modifier.border(1.dp, outline, shape) else Modifier))
}