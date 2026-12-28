package dev.sqdev.habittracker

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

/** Covers the app while it starts up. */
@Composable
fun LoadingScreen() {
    val c = StickerTheme.colors
    val bounce by rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = 0f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "bounce"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            // swallow taps so nothing underneath gets pressed
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Star,
            contentDescription = null,
            tint = c.outline,
            modifier = Modifier.size(72.dp).graphicsLayer { translationY = bounce.dp.toPx() }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Getting your stickers ready...", style = MaterialTheme.typography.titleMedium, color = c.ink)
    }
}