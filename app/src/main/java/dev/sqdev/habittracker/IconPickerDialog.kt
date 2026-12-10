package dev.sqdev.habittracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

data class IconCategory(val label: String, val icons: List<String>)

val ICON_CATEGORIES = listOf(
    IconCategory("Activities", listOf("🏃‍➡️", "💃", "🧗", "🧘", "🏇", "🏌️", "🏄", "🚣", "🏊‍♀️", "🤽‍♀️", "🤾‍♀️", "⛹️", "🏋️", "🚴", "🚵", "🤸", "🤼")),
    IconCategory("Sports", listOf("⚽", "⚾", "🥎", "🏀", "🏐", "🏈", "🏉", "🎱", "🎳", "🥌", "⛳", "⛸️", "🎣", "🤿", "🛶", "🎿", "🏒", "🏓", "🏸", "🎾", "🥏", "🎯", "🥊", "🥋")),
    IconCategory("Games", listOf("🎮", "🕹️", "🎲", "🧩")),
    IconCategory("Creative", listOf("🎼", "🎙️", "🎤", "📯", "🥁", "🪘", "🪇", "🪈", "🪉", "🎷", "🪗", "🎺", "🎸", "🪕", "🎻", "🎹")),
    IconCategory("Tools", listOf("🪓", "🔨", "⛏️", "⚒️", "🛠️", "🔧", "🪛", "🔩", "⚗️", "🧪", "🧬", "🩺", "🧫", "💉", "🔬", "🔭")),

    IconCategory("Work, Study & Creative", listOf("💻", "🖥️", "📷", "📽️", "👩‍💻", "📚", "📑", "📖", "✏️", "✒️", "🖋️", "🖊️", "🖍️", "📝", "🎓", "🧠", "🖌️", "🎨", "🫟", "🖼️",)),

    IconCategory("Food", listOf("🍕", "🍔", "🍟", "🌭", "🍿", "🥓", "🥚", "🧇", "🥞", "🍞", "🥐", "🥖", "🫓", "🧀", "🥗", "🥙", "🥪", "🌮", "🌯", "🫔", "🍖", "🍗", "🥟", "🥠", "🥡", "🍱", "🍘", "🍙", "🍚", "🍛", "🍜", "🍣", "🍤", "🍥", "🥮", "🍢", "🥘", "🍲", "🫕", "🍝")),
    IconCategory("Dessert", listOf("🥨", "🥯", "🥧", "🍦", "🍧", "🍨", "🍩", "🍪", "🎂", "🍰", "🧁", "🍫", "🍬", "🍭", "🍡", "🍮", "🍯")),
    IconCategory("Drinks", listOf("🥛", "🧃", "☕", "🫖", "🍵", "🧉", "🍶", "🍾", "🍷", "🍸", "🍹", "🍺", "🍻", "🥂", "🥃", "🥤", "🧋" )),
    IconCategory("Fruit", listOf("🥝", "🥥", "🍇", "🍈", "🍉", "🍊", "🍋" , "🍍", "🥭", "🍎", "🍏", "🍐", "🍑", "🍒", "🍓", "🫐", "🍅", "🫒", "🍆", "🌽", "🌶️", "🫑", "🥑")),
    IconCategory("Vegetable", listOf("🥬", "🥒", "🥦", "🥔", "🧄", "🧅", "🥕", "🌰", "🫚", "🫛", "🍄‍", "🫜", "🥜", "🫘")),

    IconCategory("Chores & Health", listOf("🧹", "🧺", "🛒", "💤", "🧴", "💊")),
    IconCategory("Other", listOf("🌱", "🐾", "🎮", "✈️", "💰", "📌"))
)

@Composable
fun IconPickerDialog(
    onIconSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = StickerTheme.colors

    StickerDialog(
        onDismissRequest = onDismiss,
        title = "Choose an icon",
        buttons = {
            StickerButton(onClick = onDismiss, fill = c.card, contentColor = c.ink) {
                Text("Close", style = MaterialTheme.typography.labelLarge)
            }
        }
    ) {
        LazyColumn(modifier = Modifier.height(360.dp)) {

            // Material icons first
            MATERIAL_ICON_SECTIONS.forEach { (label, names) ->
                item {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.muted,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        modifier = Modifier.height((56 * ((names.size + 5) / 6)).dp)
                    ) {
                        items(names) { name ->
                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.bg)
                                    .clickable {
                                        onIconSelected(name)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CategoryIcon(name, tint = c.ink, size = 28.dp)
                            }
                        }
                    }
                }
            }

            // Then your emoji sections
            ICON_CATEGORIES.forEach { section ->
                item {
                    Text(
                        text = "Emoji: ${section.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.muted,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        modifier = Modifier.height((56 * ((section.icons.size + 5) / 6)).dp)
                    ) {
                        items(section.icons) { icon ->
                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.bg)
                                    .clickable {
                                        onIconSelected(icon)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CategoryIcon(icon, tint = c.ink, size = 30.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}