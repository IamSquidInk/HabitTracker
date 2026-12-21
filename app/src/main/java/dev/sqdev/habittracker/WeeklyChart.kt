package dev.sqdev.habittracker

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** How many tasks and meals were logged on one day. */
data class DayActivity(
    val label: String,       // M, T, W...
    val dayOfMonth: Int,
    val tasks: Int,
    val meals: Int,
    val isToday: Boolean,
    val isFuture: Boolean    // days that haven't happened yet get no point
)

/** The days of one week of the chosen month (see weekRanges). */
fun buildWeeklyActivity(
    productivity: List<ProductivityEntry>,
    food: List<FoodEntry>,
    monthKey: String,
    weekIndex: Int
): List<DayActivity> {
    val range = weekRanges(monthKey).getOrNull(weekIndex) ?: return emptyList()
    val parts = monthKey.split("-")
    val year = parts[0].toInt()
    val month = parts[1].toInt() - 1
    val labelFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date())

    return range.map { day ->
        val key = "$monthKey-${day.toString().padStart(2, '0')}"
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month, day)
        DayActivity(
            label = labelFormat.format(calendar.time),
            dayOfMonth = day,
            tasks = productivity.count { it.date == key },
            meals = food.count { it.date == key },
            isToday = key == todayKey,
            isFuture = key > todayKey
        )
    }
}

/**
 * Line graph of one week. A day with nothing logged sits on the bottom line,
 * and the line rises with more entries. Days that haven't happened yet get no point.
 */
@Composable
fun WeeklyActivityChart(
    data: List<DayActivity>,
    modifier: Modifier = Modifier
) {
    val c = StickerTheme.colors
    val taskColor = c.pink
    val mealColor = c.mint
    val outline = c.outline

    // The line grows up from the bottom each time the numbers change
    val progress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val animated = progress.value

    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(color = taskColor, label = "Tasks")
            LegendItem(color = mealColor, label = "Meals")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = data.size
            if (count == 0) return@Canvas

            // The scale always goes up to at least 4, so one entry doesn't look like a huge spike
            val maxValue = maxOf(4, data.maxOf { maxOf(it.tasks, it.meals) }).toFloat()
            val padTop = 14.dp.toPx()
            val padBottom = 10.dp.toPx()
            val chartHeight = size.height - padTop - padBottom
            val baseY = size.height - padBottom

            fun pointX(index: Int) = size.width * (index + 0.5f) / count
            fun pointY(value: Int) = baseY - chartHeight * (value * animated / maxValue)

            // Faint dashed guide lines at half and full height
            val dashed = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            listOf(0.5f, 1f).forEach { fraction ->
                val y = baseY - chartHeight * fraction
                drawLine(
                    color = outline.copy(alpha = 0.25f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dashed
                )
            }

            // The bottom line
            drawLine(
                color = outline,
                start = Offset(0f, baseY),
                end = Offset(size.width, baseY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            fun drawSeries(values: List<Int>, color: Color) {
                val path = Path()
                values.forEachIndexed { index, value ->
                    if (index == 0) path.moveTo(pointX(index), pointY(value))
                    else path.lineTo(pointX(index), pointY(value))
                }
                // Dark outline first, then the colored line on top, like the donut
                drawPath(
                    path = path,
                    color = outline,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                values.forEachIndexed { index, value ->
                    val center = Offset(pointX(index), pointY(value))
                    drawCircle(color = outline, radius = 7.dp.toPx(), center = center)
                    drawCircle(color = color, radius = 4.5.dp.toPx(), center = center)
                }
            }

            // Only up to today: later days in the current week are left empty
            val shown = data.takeWhile { !it.isFuture }
            drawSeries(shown.map { it.meals }, mealColor)
            drawSeries(shown.map { it.tasks }, taskColor)
        }

        // Day letter and date under each point
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEach { day ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (day.isToday) FontWeight.ExtraBold else null,
                        color = if (day.isToday) c.ink else c.muted,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.muted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${data.sumOf { it.tasks }} tasks and ${data.sumOf { it.meals }} meals this week",
            style = MaterialTheme.typography.bodySmall,
            color = c.muted
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    val c = StickerTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .stickerCard(
                    fill = color,
                    outline = c.outline,
                    shadow = c.shadow,
                    radius = 7.dp,
                    offset = 0.dp,
                    borderWidth = 2.dp
                )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.ink)
    }
}