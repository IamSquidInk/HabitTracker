package dev.sqdev.habittracker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun FoodEntryScreen(
    categories: List<Category>,
    onCategorySelected: (Category) -> Unit,
    selectedCategory: Category?,
    editingEntry: FoodEntry? = null,
    onSave: (Long, String, String?, String) -> Unit,
    onSaveAndAddAnother: ((Long, String, String?, String) -> Unit)? = null,
    onCreateCategory: (String, String, (Category) -> Unit) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var mealName by remember { mutableStateOf(editingEntry?.name ?: "") }
    var remark by remember { mutableStateOf(editingEntry?.note ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showNewMealType by remember { mutableStateOf(false) }
    // Set right after a new meal is saved: the pop and confetti play for this
    var celebration by remember { mutableStateOf<FoodCelebration?>(null) }
    var entryDate by remember { mutableStateOf(editingEntry?.date ?: todayDateString()) }

    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // Called before saving, so the keyboard is gone when the confetti plays
    fun closeKeyboard() {
        keyboard?.hide()
        focusManager.clearFocus()
    }
    val c = StickerTheme.colors

    // imePadding lifts the whole screen above the keyboard
    if (showNewMealType) {
        NewCategoryDialog(
            title = "New meal type",
            defaultIcon = "Restaurant",
            onDismiss = { showNewMealType = false },
            onCreate = { name, icon, _ ->
                showNewMealType = false
                onCreateCategory(name, icon) { created -> onCategorySelected(created) }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().imePadding().padding(16.dp)) {

            StickerHeader(
                title = if (editingEntry == null) "New meal" else "Edit meal",
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Select Meal Type", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                CategoryGrid(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected,
                    onAddNew = { showNewMealType = true }
                )
            }

            errorMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            StickerCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {

                    // Left column: meal name + remark
                    Column(modifier = Modifier.weight(0.62f)) {
                        StickerTextField(
                            value = mealName,
                            onValueChange = { mealName = it },
                            label = "What did you eat?",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        StickerTextField(
                            value = remark,
                            onValueChange = { remark = it },
                            label = "Remark",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Right column: Date + Save buttons
                    Column(
                        modifier = Modifier.weight(0.38f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DatePickerField(date = entryDate, onDateChange = { entryDate = it })

                        Spacer(modifier = Modifier.height(12.dp))

                        StickerButton(
                            onClick = {
                                when {
                                    selectedCategory == null -> errorMessage = "Please select a meal type"
                                    mealName.isBlank() -> errorMessage = "Please enter what you ate"
                                    else -> {
                                        errorMessage = null
                                        closeKeyboard()
                                        onSave(selectedCategory.id, mealName.trim(), remark.ifBlank { null }, entryDate)
                                        if (editingEntry != null) {
                                            // Editing: just go back
                                            onDone()
                                        } else {
                                            mealName = ""
                                            remark = ""
                                            celebration = FoodCelebration(selectedCategory, askAnother = true)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            fill = c.mint
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Save")
                        }

                        if (editingEntry == null && onSaveAndAddAnother != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            StickerButton(
                                onClick = {
                                    when {
                                        selectedCategory == null -> errorMessage = "Please select a meal type"
                                        mealName.isBlank() -> errorMessage = "Please enter what you ate"
                                        else -> {
                                            errorMessage = null
                                            closeKeyboard()
                                            onSaveAndAddAnother(selectedCategory.id, mealName.trim(), remark.ifBlank { null }, entryDate)
                                            mealName = ""
                                            remark = ""
                                            // Same pop, but no question: it returns to this screen by itself
                                            celebration = FoodCelebration(selectedCategory, askAnother = false)
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                fill = c.lilac
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = "Save and add another")
                            }
                        }
                    }
                }
            }
        }

        celebration?.let { shown ->
            CelebrationOverlay(
                icon = shown.category.icon,
                color = categoryColor(shown.category.id),
                text = "Saved!",
                askAnother = shown.askAnother,
                onYes = { celebration = null },   // stay on this screen for the next meal
                onNo = onDone                      // back to the ledger
            )
        }
    }
}

private data class FoodCelebration(val category: Category, val askAnother: Boolean)