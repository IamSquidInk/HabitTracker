package dev.sqdev.habittracker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerButter
import dev.sqdev.habittracker.ui.theme.StickerLilac
import dev.sqdev.habittracker.ui.theme.StickerMint
import dev.sqdev.habittracker.ui.theme.StickerPeach
import dev.sqdev.habittracker.ui.theme.StickerPink
import dev.sqdev.habittracker.ui.theme.StickerSky
import dev.sqdev.habittracker.ui.theme.StickerTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ConfettiPiece(
    val angle: Float,      // direction it flies, in radians
    val speed: Float,      // fraction of the screen width per second
    val size: Float,       // in dp
    val color: Color,
    val spin: Float,       // total degrees it turns
    val isCircle: Boolean
)

/** A burst of confetti. progress goes from 0 to 1 over the animation. */
@Composable
fun ConfettiBurst(
    progress: Float,
    outline: Color,
    modifier: Modifier = Modifier,
    pieceCount: Int = 48
) {
    val colors = listOf(StickerMint, StickerPeach, StickerButter, StickerPink, StickerSky, StickerLilac)
    val pieces = remember {
        List(pieceCount) {
            ConfettiPiece(
                angle = Random.nextFloat() * (Math.PI.toFloat() * 2f),
                speed = 0.35f + Random.nextFloat() * 0.75f,
                size = 7f + Random.nextFloat() * 8f,
                color = colors.random(),
                spin = (Random.nextFloat() - 0.5f) * 720f,
                isCircle = Random.nextBoolean()
            )
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val seconds = progress * 1.4f
        val originX = size.width / 2f
        val originY = size.height * 0.42f
        val gravity = width * 1.6f
        val alpha = (1f - ((progress - 0.65f) / 0.35f)).coerceIn(0f, 1f)
        val outlinePx = 1.5.dp.toPx()

        pieces.forEach { piece ->
            val x = originX + cos(piece.angle) * piece.speed * width * seconds
            val y = originY + sin(piece.angle) * piece.speed * width * seconds +
                    0.5f * gravity * seconds * seconds
            val s = piece.size.dp.toPx()

            rotate(degrees = piece.spin * progress, pivot = Offset(x, y)) {
                if (piece.isCircle) {
                    drawCircle(color = outline.copy(alpha = alpha), radius = s / 2f + outlinePx, center = Offset(x, y))
                    drawCircle(color = piece.color.copy(alpha = alpha), radius = s / 2f, center = Offset(x, y))
                } else {
                    drawRect(
                        color = outline.copy(alpha = alpha),
                        topLeft = Offset(x - s / 2f - outlinePx, y - s / 4f - outlinePx),
                        size = Size(s + outlinePx * 2f, s / 2f + outlinePx * 2f)
                    )
                    drawRect(
                        color = piece.color.copy(alpha = alpha),
                        topLeft = Offset(x - s / 2f, y - s / 4f),
                        size = Size(s, s / 2f)
                    )
                }
            }
        }
    }
}

/**
 * Full-screen "pop": a big sticker bounces in with confetti. When the confetti is done,
 * it asks "Add another entry?" and calls onYes or onNo. With askAnother = false it skips the
 * question and calls onYes by itself right after the confetti. It blocks taps while it's showing.
 */
@Composable
fun CelebrationOverlay(
    icon: String,
    color: Color,
    text: String,
    onYes: () -> Unit,
    onNo: () -> Unit,
    askAnother: Boolean = true
) {
    val c = StickerTheme.colors
    val scale = remember { Animatable(0.4f) }
    val progress = remember { Animatable(0f) }
    var showQuestion by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        progress.animateTo(1f, tween(1400, easing = LinearEasing))
        if (askAnother) {
            // The confetti is finished, now ask
            showQuestion = true
        } else {
            delay(150)
            onYes()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg.copy(alpha = 0.92f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { },
        contentAlignment = Alignment.Center
    ) {
        ConfettiBurst(
            progress = progress.value,
            outline = c.outline,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier.scale(scale.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .stickerCard(
                        fill = color,
                        outline = c.outline,
                        shadow = c.shadow,
                        radius = 60.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                CategoryIcon(icon, tint = c.onPastel, size = 60.dp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text, style = MaterialTheme.typography.headlineSmall, color = c.ink)
        }

        // Under the icon; it has its own spot so the icon never moves when this appears
        AnimatedVisibility(
            visible = showQuestion,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 160.dp),
            enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 2 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Add another entry?",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StickerButton(
                        onClick = onNo,
                        modifier = Modifier.width(110.dp),
                        fill = c.card,
                        contentColor = c.ink
                    ) {
                        Text("No", style = MaterialTheme.typography.labelLarge)
                    }
                    StickerButton(
                        onClick = onYes,
                        modifier = Modifier.width(110.dp),
                        fill = c.mint
                    ) {
                        Text("Yes", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}