package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun CategorySettingsScreen(
    categories: List<Category>,
    onDeleteCategory: (Category) -> Unit,
    onEditCategory: (Category, String, String) -> Unit,
    onAddCategory: (String, String, LedgerType, TaskSection) -> Unit,
    onMoveCategory: (Category, TaskSection) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val usualChores = categories.filter { it.ledgerType == LedgerType.PRODUCTIVITY && it.section == TaskSection.USUAL }
    val uniqueActivities = categories.filter { it.ledgerType == LedgerType.PRODUCTIVITY && it.section == TaskSection.UNIQUE }
    val foodCategories = categories.filter { it.ledgerType == LedgerType.FOOD }

    Column(modifier = Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp)) {

        Spacer(modifier = Modifier.height(16.dp))
        StickerHeader(title = "Categories", onBack = onBack)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                CategorySection(
                    title = "Usual chores",
                    categories = usualChores,
                    ledgerType = LedgerType.PRODUCTIVITY,
                    taskSection = TaskSection.USUAL,
                    onDeleteCategory = onDeleteCategory,
                    onEditCategory = onEditCategory,
                    onAddCategory = onAddCategory,
                    onMoveCategory = onMoveCategory
                )
            }

            item {
                CategorySection(
                    title = "Unique activities",
                    categories = uniqueActivities,
                    ledgerType = LedgerType.PRODUCTIVITY,
                    taskSection = TaskSection.UNIQUE,
                    onDeleteCategory = onDeleteCategory,
                    onEditCategory = onEditCategory,
                    onAddCategory = onAddCategory,
                    onMoveCategory = onMoveCategory
                )
            }

            item {
                CategorySection(
                    title = "Food",
                    categories = foodCategories,
                    ledgerType = LedgerType.FOOD,
                    taskSection = null,
                    onDeleteCategory = onDeleteCategory,
                    onEditCategory = onEditCategory,
                    onAddCategory = onAddCategory,
                    onMoveCategory = onMoveCategory
                )
            }
        }
    }
}

@Composable
fun CategorySection(
    title: String,
    categories: List<Category>,
    ledgerType: LedgerType,
    taskSection: TaskSection?,
    onDeleteCategory: (Category) -> Unit,
    onEditCategory: (Category, String, String) -> Unit,
    onAddCategory: (String, String, LedgerType, TaskSection) -> Unit,
    onMoveCategory: (Category, TaskSection) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryIcon by remember { mutableStateOf("Star") }
    var showIconPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val c = StickerTheme.colors

    if (showIconPicker) {
        IconPickerDialog(
            onIconSelected = { newCategoryIcon = it },
            onDismiss = { showIconPicker = false }
        )
    }

    StickerCard(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))

        categories.forEach { category ->
            key(category.id) {
                var isEditing by remember { mutableStateOf(false) }
                var editedName by remember { mutableStateOf(category.name) }
                var editedIcon by remember { mutableStateOf(category.icon) }
                var showEditIconPicker by remember { mutableStateOf(false) }

                if (showEditIconPicker) {
                    IconPickerDialog(
                        onIconSelected = { editedIcon = it },
                        onDismiss = { showEditIconPicker = false }
                    )
                }

                if (isEditing) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            StickerButton(
                                onClick = { showEditIconPicker = true },
                                modifier = Modifier.size(56.dp),
                                fill = categoryColor(category.id),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                CategoryIcon(editedIcon, size = 30.dp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            StickerTextField(
                                value = editedName,
                                onValueChange = { editedName = it },
                                label = "Name",
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (taskSection != null) {
                            val target = if (taskSection == TaskSection.USUAL) TaskSection.UNIQUE else TaskSection.USUAL
                            StickerButton(
                                onClick = {
                                    onMoveCategory(category, target)
                                    isEditing = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                fill = c.lilac
                            ) {
                                Text(
                                    if (target == TaskSection.USUAL) "Move to Usual chores" else "Move to Unique activities",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            StickerButton(
                                onClick = {
                                    editedName = category.name
                                    editedIcon = category.icon
                                    isEditing = false
                                },
                                fill = c.card,
                                contentColor = c.ink
                            ) {
                                Text("Cancel", style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StickerButton(
                                onClick = {
                                    if (editedName.isNotBlank()) {
                                        onEditCategory(category, editedName.trim(), editedIcon)
                                    }
                                    isEditing = false
                                },
                                fill = c.mint
                            ) {
                                Text("Save", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StickerSwatch(emoji = category.icon, color = categoryColor(category.id))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        StickerButton(
                            onClick = { isEditing = true },
                            fill = c.card,
                            contentColor = c.ink,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Edit", style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        StickerButton(
                            onClick = { onDeleteCategory(category) },
                            fill = c.pink,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Delete", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            StickerButton(
                onClick = { showIconPicker = true },
                modifier = Modifier.size(56.dp),
                fill = c.lilac,
                contentPadding = PaddingValues(0.dp)
            ) {
                CategoryIcon(newCategoryIcon, size = 30.dp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            StickerTextField(
                value = newCategoryName,
                onValueChange = { newCategoryName = it },
                label = "New category",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )
            Spacer(modifier = Modifier.width(8.dp))
            StickerButton(
                onClick = {
                    if (newCategoryName.isNotBlank()) {
                        onAddCategory(newCategoryName.trim(), newCategoryIcon, ledgerType, taskSection ?: TaskSection.UNIQUE)
                        newCategoryName = ""
                        newCategoryIcon = "Star"
                    }
                },
                fill = c.mint
            ) {
                Text("Add", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}