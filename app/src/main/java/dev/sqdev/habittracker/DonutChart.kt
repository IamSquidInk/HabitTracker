package dev.sqdev.habittracker

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import dev.sqdev.habittracker.ui.theme.StickerTheme

data class DonutSlice(
    val label: String,
    val icon: String,
    val value: Float,
    val color: Color
)

/** Donut with a legend beside it (top 3 + Others), then the top 3 with their counts underneath. */
@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    centerLabel: String? = null,
    centerNumber: Int? = null,      // when set, the middle counts up to this number
    centerUnit: String = "",        // e.g. "tasks"
    donutSize: Dp = 140.dp
) {
    val c = StickerTheme.colors
    val total = slices.sumOf { it.value.toDouble() }.toFloat()
    val outlineColor = c.outline

    // At most four segments: the three biggest, and everything else as "Others".
    // A category of your own called "Other"/"Others" takes that fourth spot, so it's never listed twice.
    val (own, named) = slices.partition { it.label.trim().lowercase() in listOf("other", "others") }
    val ranked = named.sortedByDescending { it.value }
    val top = ranked.take(3)
    val rest = (own + ranked.drop(3)).sumOf { it.value.toDouble() }.toFloat()
    val others = if (rest > 0f) {
        own.firstOrNull()?.copy(value = rest) ?: DonutSlice("Others", "", rest, Color(0xFFB9B3C6))
    } else null
    val shown = top + listOfNotNull(others)
    // Always three top spots; an empty one shows as dashes
    val ranks: List<DonutSlice?> = List(3) { top.getOrNull(it) }

    // 0 -> 1 every time the slices change (opening Reports, switching months)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(slices) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val animated = progress.value

    if (total <= 0f) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No data yet", style = MaterialTheme.typography.bodyMedium, color = c.muted)
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The donut
            Box(
                modifier = Modifier.size(donutSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Ring thickness scales with the donut size
                    val outerWidth = size.width * 0.20f
                    val innerWidth = size.width * 0.165f
                    val arcSize = Size(size.width - outerWidth, size.height - outerWidth)
                    val topLeft = Offset(outerWidth / 2f, outerWidth / 2f)

                    val limit = 360f * animated

                    // Outline ring first; it grows around the circle with the slices
                    drawArc(
                        color = outlineColor,
                        startAngle = -90f,
                        sweepAngle = limit,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = outerWidth)
                    )

                    val gap = if (shown.size > 1) 4f else 0f
                    var cumulative = 0f
                    shown.forEach { slice ->
                        val sweep = (slice.value / total) * 360f
                        val visible = (limit - cumulative).coerceIn(0f, sweep)
                        if (visible > 0f) {
                            val fraction = visible / sweep
                            drawArc(
                                color = slice.color,
                                startAngle = -90f + cumulative + gap / 2f,
                                sweepAngle = ((sweep - gap) * fraction).coerceAtLeast(0.5f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = innerWidth)
                            )
                        }
                        cumulative += sweep
                    }
                }
                val centerText = if (centerNumber != null) {
                    "${(centerNumber * animated).roundToInt()} $centerUnit".trim()
                } else {
                    centerLabel
                }
                if (centerText != null) {
                    Text(
                        text = centerText,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        color = c.ink,
                        modifier = Modifier.padding(horizontal = donutSize * 0.22f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Legend: top three and Others, with percentages
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (ranks + listOfNotNull(others)).forEach { slice ->
                    if (slice == null) EmptyRank() else Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .stickerCard(
                                    fill = slice.color,
                                    outline = c.outline,
                                    shadow = c.shadow,
                                    radius = 8.dp,
                                    offset = 0.dp,
                                    borderWidth = 2.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (slice.icon.isNotEmpty()) CategoryIcon(slice.icon, tint = c.onPastel, size = 16.dp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            slice.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "${(slice.value / total * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.ink,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(NUMBER_WIDTH)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Top three: name ---- count, with the percentage under the count
        ranks.forEach { slice ->
            if (slice == null) EmptyRank() else Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(slice.label, style = MaterialTheme.typography.titleSmall, color = c.ink, maxLines = 1)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp, end = 8.dp, top = 11.dp)
                        .height(2.dp)
                        .background(c.muted.copy(alpha = 0.4f))
                )
                // count and percentage share one centre line, matching the percentages above
                Column(modifier = Modifier.width(NUMBER_WIDTH), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(slice.value.roundToInt().toString(), style = MaterialTheme.typography.titleSmall, color = c.ink)
                    Text(
                        "${(slice.value / total * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
            }
        }
    }
}

private val NUMBER_WIDTH = 44.dp

/** Placeholder for a top spot with nothing in it yet. */
@Composable
private fun EmptyRank() {
    Text(
        "-----------",
        style = MaterialTheme.typography.bodySmall,
        color = StickerTheme.colors.muted.copy(alpha = 0.6f),
        modifier = Modifier.padding(vertical = 3.dp)
    )
}