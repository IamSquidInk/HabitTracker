package dev.sqdev.habittracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onManageCategories: () -> Unit,
    promotionThreshold: Int,
    onPromotionThresholdChange: (Int) -> Unit,
    notificationConfig: NotificationConfig,
    onNotificationConfigChange: (NotificationConfig) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors
    val context = LocalContext.current

    // Android 13+ asks for permission before an app can show notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onNotificationConfigChange(notificationConfig.copy(enabled = true))
        } else {
            Toast.makeText(
                context,
                "Notifications are blocked for this app. You can allow them in your phone's settings.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Tapping the card turns notifications on the first time; after that it opens their settings
    val onNotificationsTap: () -> Unit = {
        if (notificationConfig.enabled) {
            onOpenNotificationSettings()
        } else {
            val needsPermission = Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
            if (needsPermission) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onNotificationConfigChange(notificationConfig.copy(enabled = true))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = "Settings", onBack = onBack)

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            SettingRow(icon = "Bedtime", color = c.lilac, title = "Dark theme") {
                StickerToggle(checked = isDarkTheme, onCheckedChange = { onToggleTheme() })
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            onClick = onManageCategories
        ) {
            SettingRow(icon = "Category", color = c.mint, title = "Manage categories") {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            SettingRow(icon = "Star", color = c.butter, title = "Promote after", subtitle = "logs in a month") {
                Stepper(
                    value = promotionThreshold,
                    min = 1,
                    max = 30,
                    onChange = onPromotionThresholdChange
                )
            }
        }

        StickerCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            onClick = onNotificationsTap
        ) {
            SettingRow(
                icon = "Notifications",
                color = c.pink,
                title = "Notifications",
                subtitle = if (notificationConfig.enabled) "Tap to adjust" else "Tap to turn on"
            ) {
                if (notificationConfig.enabled) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                } else {
                    Text("Off", style = MaterialTheme.typography.labelLarge, color = c.muted)
                }
            }
        }
    }
}