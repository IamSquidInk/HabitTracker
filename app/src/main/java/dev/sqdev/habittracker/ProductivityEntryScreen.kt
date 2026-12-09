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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlaylistAdd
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.sqdev.habittracker.ui.theme.StickerTheme

@Composable
fun ProductivityEntryScreen(
    categories: List<Category>,
    onCategorySelected: (Category) -> Unit,
    selectedCategory: Category?,
    editingEntry: ProductivityEntry? = null,
    onSave: (Long, Int, Int, String?, String) -> Unit,
    onSaveAndAddAnother: ((Long, Int, Int, String?, String) -> Unit)? = null,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var hours by remember { mutableStateOf(editingEntry?.hours?.toString() ?: "") }
    var minutes by remember { mutableStateOf(editingEntry?.minutes?.toString() ?: "") }
    var remark by remember { mutableStateOf(editingEntry?.note ?: "") }
    var activeField by remember { mutableStateOf(NumpadField.HOURS) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var entryDate by remember { mutableStateOf(editingEntry?.date ?: todayDateString()) }

    val focusManager = LocalFocusManager.current
    val c = StickerTheme.colors

    fun validated(): Pair<Int, Int>? {
        val h = hours.toIntOrNull() ?: 0
        val m = minutes.toIntOrNull() ?: 0
        return when {
            h !in 0..23 -> { errorMessage = "Hours must be between 0 and 23"; null }
            m !in 0..59 -> { errorMessage = "Minutes must be between 0 and 59"; null }
            else -> { errorMessage = null; Pair(h, m) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        StickerHeader(
            title = if (editingEntry == null) "New entry" else "Edit entry",
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text("Select Category", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            CategoryGrid(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected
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

                // Left column: Hrs/Min fields + numpad
                Column(modifier = Modifier.weight(0.62f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StickerValueField(
                            label = "Hrs",
                            value = hours,
                            active = activeField == NumpadField.HOURS,
                            onClick = { activeField = NumpadField.HOURS },
                            modifier = Modifier.weight(1f)
                        )
                        StickerValueField(
                            label = "Min",
                            value = minutes,
                            active = activeField == NumpadField.MINUTES,
                            onClick = { activeField = NumpadField.MINUTES },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TimeNumpad(
                        onDigitPress = { digit ->
                            if (activeField == NumpadField.HOURS) {
                                val newValue = (hours + digit).toIntOrNull() ?: 0
                                hours = if (newValue > 23) "23" else newValue.toString()
                            } else {
                                val newValue = (minutes + digit).toIntOrNull() ?: 0
                                minutes = if (newValue > 59) "59" else newValue.toString()
                            }
                        },
                        onBackspace = {
                            if (activeField == NumpadField.HOURS) hours = hours.dropLast(1) else minutes = minutes.dropLast(1)
                        }
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right column: Remark + Date + Save buttons
                Column(
                    modifier = Modifier.weight(0.38f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StickerTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        label = "Remark",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DatePickerField(date = entryDate, onDateChange = { entryDate = it })

                    Spacer(modifier = Modifier.height(12.dp))

                    StickerButton(
                        onClick = {
                            val h = hours.toIntOrNull() ?: 0
                            val m = minutes.toIntOrNull() ?: 0
                            when {
                                h !in 0..23 -> errorMessage = "Hours must be between 0 and 23"
                                m !in 0..59 -> errorMessage = "Minutes must be between 0 and 59"
                                else -> {
                                    errorMessage = null
                                    selectedCategory?.let { category ->
                                        onSave(category.id, h, m, remark.ifBlank { null }, entryDate)
                                    }
                                }
                            }
                        },
                        enabled = selectedCategory != null && (hours.isNotEmpty() || minutes.isNotEmpty()),
                        modifier = Modifier.fillMaxWidth(),
                        fill = c.mint
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }

                    if (editingEntry == null && onSaveAndAddAnother != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        StickerButton(
                            onClick = {
                                validated()?.let { (h, m) ->
                                    selectedCategory?.let { category ->
                                        onSaveAndAddAnother(category.id, h, m, remark.ifBlank { null }, entryDate)
                                        hours = ""
                                        minutes = ""
                                        remark = ""
                                        activeField = NumpadField.HOURS
                                    }
                                }
                            },
                            enabled = selectedCategory != null && (hours.isNotEmpty() || minutes.isNotEmpty()),
                            modifier = Modifier.fillMaxWidth(),
                            fill = c.lilac
                        ) {
                            Icon(Icons.Default.PlaylistAdd, contentDescription = "Save and add another")
                        }
                    }
                }
            }
        }
    }
}