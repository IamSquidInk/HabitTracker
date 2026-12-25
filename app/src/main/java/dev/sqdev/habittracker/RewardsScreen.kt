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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.clip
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
    onClaim: (List<Quest>) -> Unit,
    goalDays: Int,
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

    // Flying coins: remember where the counter and the claim buttons are on screen
    var rootPos by remember { mutableStateOf(Offset.Zero) }
    var counterPos by remember { mutableStateOf(Offset.Zero) }
    val buttonPos = remember { mutableMapOf<Quest, Offset>() }
    var claimAllPos by remember { mutableStateOf(Offset.Zero) }
    val flying = remember { mutableStateListOf<FlyingCoin>() }
    var nextCoinId by remember { mutableStateOf(0) }
    // Stops a fast double tap from launching the same coins twice
    val tapped = remember(quests) { mutableSetOf<Quest>() }
    // The number ticks up as the coins arrive
    val shownCoins by animateIntAsState(coins, tween(durationMillis = 500, delayMillis = 600), label = "coins")
    var showShop by remember { mutableStateOf(false) }

    fun claim(items: List<Quest>, from: (Quest) -> Offset) {
        val fresh = items.filter { tapped.add(it) }
        if (fresh.isEmpty()) return
        var order = 0
        fresh.forEach { quest ->
            repeat(quest.coins) {
                flying.add(FlyingCoin(nextCoinId++, from(quest), order++))
            }
        }
        onClaim(fresh)
    }

    if (showShop) {
        StickerDialog(
            onDismissRequest = { showShop = false },
            title = "Coin shop",
            buttons = {
                StickerButton(onClick = { showShop = false }, fill = c.mint) {
                    Text("Okay", style = MaterialTheme.typography.labelLarge)
                }
            }
        ) {
            Text("Themes are coming soon. Keep saving your coins!")
        }
    }

    Box(modifier = Modifier.fillMaxSize().onGloballyPositioned { rootPos = it.positionInRoot() }) {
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

            // Weekly goal
            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weekly goal", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (goalDays >= WEEKLY_GOAL) "Goal reached!"
                            else "$goalDays of $WEEKLY_GOAL days ($TASKS_PER_GOAL_DAY+ tasks a day)",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.muted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val progress by animateFloatAsState(
                    (goalDays.toFloat() / WEEKLY_GOAL).coerceIn(0f, 1f),
                    tween(durationMillis = 600),
                    label = "weeklyGoal"
                )
                val barShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(barShape)
                        .border(3.dp, c.outline, barShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(LoggedGreen, barShape)
                            .border(3.dp, if (progress > 0f) c.outline else Color.Transparent, barShape)
                    )
                }
            }

            // Coin total and shop
            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Total:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.width(8.dp))
                    Coin(modifier = Modifier.size(28.dp).onGloballyPositioned { counterPos = it.center() })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(shownCoins.toString(), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    StickerButton(onClick = { showShop = true }, fill = c.butter) {
                        Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shop", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Daily quests
            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text("Daily quests", style = MaterialTheme.typography.titleMedium)

                quests.forEach { status ->
                    val quest = status.quest
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StickerSwatch(
                            emoji = quest.icon,
                            color = when (quest) {
                                Quest.CHORE -> StickerSky
                                Quest.MEAL -> c.butter
                                Quest.UNIQUE -> c.pink
                                Quest.READ -> c.mint
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quest.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (status.needsCategory && !status.claimed) "No reading category yet"
                                else "+${quest.coins} coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.muted
                            )
                        }
                        when {
                            // takes the same space as the Claim button so nothing shifts
                            status.claimed -> Box(
                                modifier = Modifier
                                    .width(CLAIM_WIDTH)
                                    .padding(end = 4.dp, bottom = 4.dp)
                                    .height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                DoneStamp()
                            }
                            status.needsCategory -> StickerButton(onClick = onCreateReading, fill = c.mint) {
                                Text("Create", style = MaterialTheme.typography.labelLarge)
                            }
                            else -> StickerButton(
                                onClick = { claim(listOf(quest)) { buttonPos[it] ?: counterPos } },
                                enabled = status.completed,
                                fill = c.mint,
                                modifier = Modifier.width(CLAIM_WIDTH).onGloballyPositioned { buttonPos[quest] = it.center() }
                            ) {
                                Text("Claim", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                val ready = quests.filter { it.claimable }.map { it.quest }
                if (ready.size > CLAIM_ALL_ABOVE) {
                    Spacer(modifier = Modifier.height(14.dp))
                    StickerButton(
                        onClick = { claim(ready) { claimAllPos } },
                        fill = c.butter,
                        modifier = Modifier.align(Alignment.End).onGloballyPositioned { claimAllPos = it.center() }
                    ) {
                        Text("Claim all", style = MaterialTheme.typography.labelLarge)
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

        flying.forEach { coin ->
            key(coin.id) {
                val progress = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    progress.animateTo(1f, tween(durationMillis = 650, delayMillis = coin.order * 60))
                    flying.remove(coin)
                }
                val half = with(LocalDensity.current) { 11.dp.toPx() }
                Coin(
                    modifier = Modifier
                        .offset {
                            val t = progress.value
                            val start = coin.start - rootPos
                            val end = counterPos - rootPos
                            // A curved path: swings sideways on the way up
                            val bend = Offset((start.x + end.x) / 2f + (coin.order % 3 - 1) * 90f, (start.y + end.y) / 2f)
                            val p = start * ((1 - t) * (1 - t)) + bend * (2 * (1 - t) * t) + end * (t * t)
                            IntOffset((p.x - half).roundToInt(), (p.y - half).roundToInt())
                        }
                        .size(22.dp)
                        // hidden while waiting for its turn
                        .alpha(if (progress.value == 0f) 0f else 1f)
                )
            }
        }
    }
}

// "Claim all" shows when more than this many quests are waiting to be claimed
private const val CLAIM_ALL_ABOVE = 3

// Fixed on purpose: every day of the week
private const val WEEKLY_GOAL = 7

private val CLAIM_WIDTH = 88.dp

private data class FlyingCoin(val id: Int, val start: Offset, val order: Int)

private fun LayoutCoordinates.center(): Offset =
    positionInRoot() + Offset(size.width / 2f, size.height / 2f)

// A tilted double-outlined "DONE!" stamp
@Composable
private fun DoneStamp(modifier: Modifier = Modifier) {
    // a lighter pink in dark theme so it stays readable
    val ink = if (StickerTheme.colors.card.luminance() < 0.5f) Color(0xFFFF9EC7) else Color(0xFF8E2555)
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .rotate(-10f)
            .border(1.5.dp, ink, shape)
            .padding(3.dp)
            .border(1.5.dp, ink, RoundedCornerShape(5.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text("DONE!", style = MaterialTheme.typography.labelLarge, color = ink)
    }
}

@Composable
private fun Coin(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFFFFD54F), CircleShape)
            .border(2.dp, StickerTheme.colors.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.Star,
            contentDescription = "Coin",
            tint = Color(0xFF8A5A00),
            modifier = Modifier.fillMaxSize(0.65f)
        )
    }
}