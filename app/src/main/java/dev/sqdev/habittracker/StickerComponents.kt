package dev.sqdev.habittracker

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.sqdev.habittracker.ui.theme.StickerSky
import dev.sqdev.habittracker.ui.theme.StickerTheme

/**
 * The sticker look: fill + thick outline + a hard offset shadow drawn behind.
 * Leave a few dp of space to the right/bottom, because the shadow draws outside the bounds.
 */
fun Modifier.stickerCard(
    fill: Color,
    outline: Color,
    shadow: Color,
    radius: Dp = 20.dp,
    offset: Dp = 4.dp,
    borderWidth: Dp = 3.dp
): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .drawBehind {
            if (offset > 0.dp && shadow.alpha < 1f) {
                // Soft glow: a few faint, growing outlines around the card
                for (ring in 4 downTo 1) {
                    val spread = (ring * 2).dp.toPx()
                    drawRoundRect(
                        color = shadow.copy(alpha = 0.07f),
                        topLeft = Offset(-spread, -spread),
                        size = Size(size.width + spread * 2, size.height + spread * 2),
                        cornerRadius = CornerRadius(radius.toPx() + spread)
                    )
                }
            } else if (offset > 0.dp) {
                drawRoundRect(
                    color = shadow,
                    topLeft = Offset(offset.toPx(), offset.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(radius.toPx())
                )
            }
        }
        .background(fill, shape)
        .border(borderWidth, outline, shape)
}

@Composable
fun Modifier.sticker(
    fill: Color = StickerTheme.colors.card,
    radius: Dp = 20.dp,
    offset: Dp = 4.dp,
    borderWidth: Dp = 3.dp
): Modifier {
    val c = StickerTheme.colors
    return stickerCard(fill, c.outline, c.shadow, radius, offset, borderWidth)
}

@Composable
fun StickerCard(
    modifier: Modifier = Modifier,
    fill: Color = StickerTheme.colors.card,
    contentColor: Color = StickerTheme.colors.ink,
    radius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickModifier =
        if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .sticker(fill = fill, radius = radius)
            .clip(RoundedCornerShape(radius))
            .then(clickModifier)
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/** Pushes flat when pressed, like a sticker being pressed down. */
@Composable
fun StickerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fill: Color = StickerTheme.colors.butter,
    contentColor: Color = StickerTheme.colors.onPastel,
    radius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val c = StickerTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shadowOffset by animateDpAsState(if (pressed) 0.dp else 4.dp, label = "stickerPress")
    val shift = 4.dp - shadowOffset
    val fade = if (enabled) 1f else 0.45f

    Box(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .offset(x = shift, y = shift)
            .stickerCard(
                fill = fill.copy(alpha = fade),
                outline = c.outline.copy(alpha = fade),
                shadow = c.shadow.copy(alpha = fade),
                radius = radius,
                offset = shadowOffset
            )
            .clip(RoundedCornerShape(radius))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .defaultMinSize(minHeight = 48.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = if (enabled) 1f else 0.6f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/** The little colored square with an emoji in it. */
@Composable
fun StickerSwatch(
    emoji: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val c = StickerTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .stickerCard(
                fill = color,
                outline = c.outline,
                shadow = c.shadow,
                radius = 12.dp,
                offset = 0.dp,
                borderWidth = 2.5.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        CategoryIcon(emoji, tint = c.onPastel)
    }
}

@Composable
fun StickerHeader(title: String, onBack: (() -> Unit)? = null) {
    val c = StickerTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            StickerButton(
                onClick = onBack,
                modifier = Modifier.size(52.dp),
                fill = c.card,
                contentColor = c.ink,
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.ink)
    }
}

@Composable
fun StickerSwitcher(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = StickerTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            StickerButton(
                onClick = { onSelect(index) },
                modifier = Modifier.weight(1f),
                fill = if (selected) c.butter else c.card,
                contentColor = if (selected) c.onPastel else c.ink,
                radius = 24.dp
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun StickerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val c = StickerTheme.colors
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.muted)
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.ink),
            cursorBrush = SolidColor(c.ink),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .stickerCard(
                            fill = c.card,
                            outline = c.outline,
                            shadow = c.shadow,
                            radius = 14.dp,
                            offset = 0.dp,
                            borderWidth = 2.5.dp
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    inner()
                }
            }
        )
    }
}

/** Read-only value box used for the Hrs / Min fields (tap to make it the numpad target). */
@Composable
fun StickerValueField(
    label: String,
    value: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = StickerTheme.colors
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.muted)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .stickerCard(
                    fill = if (active) c.butter else c.card,
                    outline = c.outline,
                    shadow = c.shadow,
                    radius = 14.dp,
                    offset = 0.dp,
                    borderWidth = 2.5.dp
                )
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = if (active) c.onPastel else c.ink
            )
        }
    }
}

/** 3-per-row category picker shared by both entry screens. Pass onAddNew to show a "+ New" tile at the end. */
@Composable
fun CategoryGrid(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category) -> Unit,
    onAddNew: (() -> Unit)? = null
) {
    val c = StickerTheme.colors
    // A null cell is the "+ New" tile
    val cells: List<Category?> = categories + (if (onAddNew != null) listOf(null) else emptyList())

    cells.chunked(3).forEach { rowCells ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowCells.forEach { category ->
                if (category == null) {
                    StickerButton(
                        onClick = { onAddNew?.invoke() },
                        modifier = Modifier.weight(1f),
                        fill = StickerTheme.colors.sky,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                } else {
                    val selected = category.id == selectedCategory?.id
                    StickerButton(
                        onClick = { onCategorySelected(category) },
                        modifier = Modifier.weight(1f),
                        fill = if (selected) categoryColor(category.id) else c.card,
                        contentColor = if (selected) c.onPastel else c.ink,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        CategoryIcon(category.icon, size = 22.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            category.name,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
            }
            repeat(3 - rowCells.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun StickerToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = StickerTheme.colors
    val knobOffset by animateDpAsState(if (checked) 22.dp else 0.dp, label = "toggleKnob")
    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .stickerCard(
                fill = if (checked) c.mint else c.card,
                outline = c.outline,
                shadow = c.shadow,
                radius = 15.dp,
                offset = 0.dp,
                borderWidth = 2.5.dp
            )
            .clip(RoundedCornerShape(15.dp))
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = knobOffset)
                .size(18.dp)
                .background(if (checked) c.onPastel else c.ink, CircleShape)
        )
    }
}

@Composable
fun StickerDialog(
    onDismissRequest: () -> Unit,
    title: String,
    buttons: @Composable RowScope.() -> Unit,
    dashedBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val dashColor = StickerTheme.colors.outline
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        StickerCard(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .then(if (dashedBorder) Modifier.dashedInnerBorder(dashColor) else Modifier),
            // a little more room so nothing touches the dashes
            contentPadding = PaddingValues(if (dashedBorder) 20.dp else 16.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            content()
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                buttons()
            }
        }
    }
}

// A dashed line just inside a card's outline
private fun Modifier.dashedInnerBorder(color: Color) = drawWithContent {
    drawContent()
    val inset = 8.dp.toPx()
    val shadow = 4.dp.toPx() // the card's shadow takes this much off the right and bottom
    drawRoundRect(
        color = color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - shadow - inset * 2, size.height - shadow - inset * 2),
        cornerRadius = CornerRadius(13.dp.toPx()),
        style = Stroke(
            width = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
        )
    )
}

enum class StickerTab { LEDGER, REPORTS, REWARDS, PROFILE }

@Composable
fun StickerNavBar(
    active: StickerTab,
    onSelect: (StickerTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = StickerTheme.colors
    val tabs = StickerTab.values()
    val spacing = 6.dp

    StickerCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
        contentPadding = PaddingValues(6.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val itemWidth = (maxWidth - spacing * (tabs.size - 1)) / tabs.size
            val indicatorX by animateDpAsState(
                targetValue = (itemWidth + spacing) * active.ordinal,
                animationSpec = tween(250),
                label = "navIndicator"
            )

            // One highlight that slides to the selected tab
            Box(
                modifier = Modifier
                    .offset(x = indicatorX)
                    .width(itemWidth)
                    .height(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.butter)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                tabs.forEach { tab ->
                    val label = when (tab) {
                        StickerTab.LEDGER -> "Ledger"
                        StickerTab.REPORTS -> "Reports"
                        StickerTab.REWARDS -> "Rewards"
                        StickerTab.PROFILE -> "Profile"
                    }
                    val icon = when (tab) {
                        StickerTab.LEDGER -> Icons.Default.Menu
                        StickerTab.REPORTS -> Icons.Default.PieChart
                        StickerTab.REWARDS -> Icons.Default.EmojiEvents
                        StickerTab.PROFILE -> Icons.Default.Person
                    }
                    NavItem(label, icon, tab == active) { onSelect(tab) }
                }
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = StickerTheme.colors
    val tint by animateColorAsState(
        targetValue = if (selected) c.onPastel else c.ink,
        animationSpec = tween(250),
        label = "navTint"
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}

/** Screen content on top, sticker nav bar at the bottom. */
@Composable
fun ScreenWithNav(
    active: StickerTab,
    onTab: (StickerTab) -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) { content() }
        StickerNavBar(active = active, onSelect = onTab)
    }
}