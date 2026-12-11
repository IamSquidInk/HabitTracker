package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onManageCategories: () -> Unit,
    promotionThreshold: Int,
    onPromotionThresholdChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Settings")

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerSwatch(emoji = "Bedtime", color = c.lilac)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Dark theme",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                StickerToggle(checked = isDarkTheme, onCheckedChange = { onToggleTheme() })
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            onClick = onManageCategories
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerSwatch(emoji = "Category", color = c.mint)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Manage categories",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerSwatch(emoji = "Star", color = c.butter)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Promote after", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "logs in a month",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.muted
                    )
                }
                StickerButton(
                    onClick = { onPromotionThresholdChange(promotionThreshold - 1) },
                    enabled = promotionThreshold > 1,
                    fill = c.card,
                    contentColor = c.ink,
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Fewer")
                }
                Text(
                    "$promotionThreshold",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                StickerButton(
                    onClick = { onPromotionThresholdChange(promotionThreshold + 1) },
                    enabled = promotionThreshold < 30,
                    fill = c.card,
                    contentColor = c.ink,
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "More")
                }
            }
        }

    }
}