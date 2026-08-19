package com.aura.habittracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aura.habittracker.domain.model.Category
import com.aura.habittracker.domain.model.FrequencyType
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.model.HabitTimeOfDay
import com.aura.habittracker.presentation.theme.parseColorHex

val PresetColors = listOf(
    "#6366F1", "#8B5CF6", "#EC4899", "#F43F5E",
    "#10B981", "#06B6D4", "#3B82F6", "#F59E0B"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditHabitBottomSheet(
    habitToEdit: Habit?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
    onDelete: ((Habit) -> Unit)? = null
) {
    var title by remember { mutableStateOf(habitToEdit?.title ?: "") }
    var description by remember { mutableStateOf(habitToEdit?.description ?: "") }
    var selectedCategoryId by remember { mutableStateOf(habitToEdit?.categoryId ?: (categories.firstOrNull()?.id ?: 1L)) }
    var selectedFrequency by remember { mutableStateOf(habitToEdit?.frequencyType ?: FrequencyType.DAILY) }
    var targetValueStr by remember { mutableStateOf(habitToEdit?.targetValue?.toInt()?.toString() ?: "1") }
    var unit by remember { mutableStateOf(habitToEdit?.unit ?: "times") }
    var reminderEnabled by remember { mutableStateOf(habitToEdit?.reminderEnabled ?: false) }
    var reminderHour by remember { mutableStateOf(habitToEdit?.reminderHour ?: 8) }
    var reminderMinute by remember { mutableStateOf(habitToEdit?.reminderMinute ?: 0) }
    var selectedColor by remember { mutableStateOf(habitToEdit?.colorHex ?: PresetColors.first()) }
    var timeOfDay by remember { mutableStateOf(habitToEdit?.timeOfDay ?: HabitTimeOfDay.ANYTIME) }

    var showTimeDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (habitToEdit == null) "Create Habit" else "Edit Habit",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Habit Title") },
                placeholder = { Text("e.g. Read 20 Pages, Morning Run") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description Field
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Why is this habit important? (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Category Selection
            Text(
                text = "Category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = category.id == selectedCategoryId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) parseColorHex(category.colorHex) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { selectedCategoryId = category.id }
                    ) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Color Palette
            Text(
                text = "Theme Color",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PresetColors.forEach { colorHex ->
                    val color = parseColorHex(colorHex)
                    val isSelected = colorHex.equals(selectedColor, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = colorHex }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Reminder Switch & Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Reminder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (reminderEnabled) String.format("%02d:%02d", reminderHour, reminderMinute) else "Off",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it }
                )
            }

            if (reminderEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showTimeDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Change Reminder Time (${String.format("%02d:%02d", reminderHour, reminderMinute)})")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons (Save / Delete)
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val category = categories.find { it.id == selectedCategoryId }
                        val habit = (habitToEdit ?: Habit(title = title)).copy(
                            title = title.trim(),
                            description = description.trim(),
                            categoryId = selectedCategoryId,
                            categoryName = category?.name ?: "General",
                            categoryColor = category?.colorHex ?: selectedColor,
                            frequencyType = selectedFrequency,
                            targetValue = targetValueStr.toDoubleOrNull() ?: 1.0,
                            unit = unit.trim(),
                            reminderEnabled = reminderEnabled,
                            reminderHour = if (reminderEnabled) reminderHour else null,
                            reminderMinute = if (reminderEnabled) reminderMinute else null,
                            colorHex = selectedColor,
                            timeOfDay = timeOfDay
                        )
                        onSave(habit)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (habitToEdit == null) "Create Habit" else "Save Changes",
                    fontWeight = FontWeight.Bold
                )
            }

            if (habitToEdit != null && onDelete != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onDelete(habitToEdit)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Delete Habit")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
