package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerSky
import dev.sqdev.habittracker.ui.theme.StickerTheme

// Rename the two books here; the tiles and page titles both use these
private const val STICKERS_TITLE = "Sticker book"
private const val SCRAPBOOK_TITLE = "Scrapbook"

enum class ProfilePage { HOME, SETTINGS, STICKERS, SCRAPBOOK, ABOUT }

@Composable
fun ProfileScreen(viewModel: LedgerViewModel, onOpen: (ProfilePage) -> Unit, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val c = StickerTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) { StickerHeader(title = "Profile") }
            StickerButton(
                onClick = { onOpen(ProfilePage.SETTINGS) },
                modifier = Modifier.size(52.dp),
                fill = c.card,
                contentColor = c.ink,
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }

        ProfileTile(STICKERS_TITLE, "Your collection", "Star", c.butter) { onOpen(ProfilePage.STICKERS) }
        ProfileTile(SCRAPBOOK_TITLE, "Decorate your month", "MenuBook", c.pink) { onOpen(ProfilePage.SCRAPBOOK) }
        BackupCards(viewModel)
        ProfileTile("About", "Version and privacy", "School", StickerSky) { onOpen(ProfilePage.ABOUT) }
    }
}

@Composable
private fun ProfileTile(title: String, subtitle: String, icon: String, color: Color, onClick: () -> Unit) {
    StickerCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StickerSwatch(emoji = icon, color = color)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StickerTheme.colors.muted)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun SubPage(title: String, onBack: () -> Unit, body: String) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StickerHeader(title = title, onBack = onBack)
        StickerCard(modifier = Modifier.fillMaxWidth()) {
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun ComingSoonScreen(page: ProfilePage, onBack: () -> Unit) {
    SubPage(
        title = if (page == ProfilePage.STICKERS) STICKERS_TITLE else SCRAPBOOK_TITLE,
        onBack = onBack,
        body = "Coming soon!"
    )
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val appName = remember { context.applicationInfo.loadLabel(context.packageManager).toString() }
    val version = "1.0.19"
    SubPage(
        title = "About",
        onBack = onBack,
        body = "$appName\nVersion $version\n\nEverything you log stays on your phone."
    )
}