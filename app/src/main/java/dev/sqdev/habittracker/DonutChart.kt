package dev.sqdev.habittracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

data class DonutSlice(
    val label: String,
    val icon: String,
    val value: Float,
    val color: Color
)

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    centerLabel: String? = null
) {
    val c = StickerTheme.colors
    val total = slices.sumOf { it.value.toDouble() }.toFloat()
    val outlineColor = c.outline

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            if (total > 0f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerWidth = 40.dp.toPx()
                    val innerWidth = 33.dp.toPx()
                    val arcSize = Size(size.width - outerWidth, size.height - outerWidth)
                    val topLeft = Offset(outerWidth / 2f, outerWidth / 2f)

                    // Outline ring first; the colored slices sit on top with small gaps
                    drawArc(
                        color = outlineColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = outerWidth)
                    )

                    val gap = if (slices.size > 1) 4f else 0f
                    var startAngle = -90f
                    slices.forEach { slice ->
                        val sweep = (slice.value / total) * 360f
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle + gap / 2f,
                            sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = innerWidth)
                        )
                        startAngle += sweep
                    }
                }
                if (centerLabel != null) {
                    Text(
                        text = centerLabel,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = c.ink
                    )
                }
            } else {
                Text("No data", style = MaterialTheme.typography.bodyMedium, color = c.muted)
            }
        }

        Spacer(modifier = Modifier.size(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slices.forEach { slice ->
                val percent = if (total > 0f) (slice.value / total * 100).toInt() else 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .stickerCard(
                                fill = slice.color,
                                outline = c.outline,
                                shadow = c.shadow,
                                radius = 6.dp,
                                offset = 0.dp,
                                borderWidth = 2.dp
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    CategoryIcon(slice.icon, tint = c.ink, size = 20.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = slice.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = c.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text("$percent%", style = MaterialTheme.typography.titleSmall, color = c.ink)
                }
            }
        }
    }
}