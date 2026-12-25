package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sqdev.habittracker.ui.theme.StickerSky
import dev.sqdev.habittracker.ui.theme.StickerTheme

// A clear green for days that count, so a logged day never looks like a miss
private val LoggedGreen = Color(0xFF8EE0A6)

// A thicker check mark than the standard icon
@Composable
private fun BoldCheck(modifier: Modifier = Modifier, color: Color = LocalContentColor.current) {
    Canvas(modifier = modifier.semantics { contentDescription = "Logged" }) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.54f)
            lineTo(w * 0.42f, h * 0.76f)
            lineTo(w * 0.84f, h * 0.26f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RewardsScreen(
    streakDays: Int,
    loggedDates: Set<String>,
    coins: Int,
    quests: List<QuestStatus>,
    onCreateReading: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors

    val week = remember(loggedDates) { lastSevenDays(loggedDates) }
    val loggedToday = loggedDates.contains(todayDateString())

    val numberSize = when {
        streakDays >= 100 -> 32.sp
        streakDays >= 10 -> 44.sp
        else -> 50.sp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Rewards")

        // Streak card: number badge + 7-day strip
        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            fill = StickerSky,
            contentColor = c.onPastel,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {

                // Round number badge with a little flame sticker on its corner
                Box(modifier = Modifier.size(100.dp)) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(88.dp)
                            .stickerCard(
                                fill = c.pink,
                                outline = c.outline,
                                shadow = c.shadow,
                                radius = 44.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = streakDays.toString(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = numberSize,
                                lineHeight = numberSize
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(40.dp)
                            .rotate(12f)
                            .stickerCard(
                                fill = c.butter,
                                outline = c.outline,
                                shadow = c.shadow,
                                radius = 20.dp,
                                offset = 0.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(18.dp))

                Column {
                    Text(
                        "DAY STREAK",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = when {
                            streakDays == 0 -> "Let's start!"
                            loggedToday -> "Nice work!"
                            else -> "Keep it going!"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = when {
                            loggedToday -> "You've logged today."
                            streakDays > 0 -> "Log a task today."
                            else -> "Log a task to start a streak."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Last 7 days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                week.forEach { day ->
                    val fill = when (day.status) {
                        DayStatus.LOGGED, DayStatus.TODAY_LOGGED -> LoggedGreen
                        DayStatus.REST -> c.butter
                        DayStatus.MISSED -> Color.White.copy(alpha = 0.45f)
                        DayStatus.TODAY_OPEN -> Color.White
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .stickerCard(
                                fill = fill,
                                outline = c.outline,
                                shadow = c.shadow,
                                radius = 14.dp,
                                offset = 0.dp,
                                borderWidth = if (day.isToday) 3.5.dp else 2.5.dp
                            )
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(day.label, style = MaterialTheme.typography.labelMedium)
                        when (day.status) {
                            DayStatus.LOGGED, DayStatus.TODAY_LOGGED ->
                                BoldCheck(modifier = Modifier.size(24.dp))
                            DayStatus.REST ->
                                Icon(Icons.Default.Bedtime, contentDescription = "Rest day", modifier = Modifier.size(20.dp))
                            else -> Spacer(modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        // Daily quests and coin balance
        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Daily quests", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(if (coins == 1) "1 coin" else "$coins coins", style = MaterialTheme.typography.titleMedium)
            }

            quests.forEach { status ->
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StickerSwatch(emoji = status.quest.icon, color = if (status.done) LoggedGreen else c.lilac)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(status.quest.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (status.needsCategory && !status.done) "No reading category yet"
                            else "+${status.quest.coins} coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.muted
                        )
                    }
                    when {
                        status.done -> BoldCheck(modifier = Modifier.size(24.dp))
                        status.needsCategory -> StickerButton(onClick = onCreateReading, fill = c.mint) {
                            Text("Create", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Placeholder: the sticker collection and milestone path will go here
        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerSwatch(emoji = "Star", color = c.lilac)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Coming soon", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Your sticker collection will live here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
            }
        }
    }
}