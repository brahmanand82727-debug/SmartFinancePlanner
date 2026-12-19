package com.smartfinance.planner.presentation.common.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = { if (enabled) onClick() },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled
    ) {
        Text(text = text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = { if (enabled) onClick() },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text = text, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityChip(priority: String) {
    val color = when (priority.uppercase()) {
        "CRITICAL" -> androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
        "HIGH" -> androidx.compose.material3.MaterialTheme.colorScheme.tertiaryContainer
        "MEDIUM" -> androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
        "LOW" -> androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
        else -> androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val textColor = when (priority.uppercase()) {
        "CRITICAL" -> androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
        "HIGH" -> androidx.compose.material3.MaterialTheme.colorScheme.onTertiaryContainer
        "MEDIUM" -> androidx.compose.material3.MaterialTheme.colorScheme.onSecondaryContainer
        "LOW" -> androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
        else -> androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    }
    AssistChip(
        onClick = {},
        label = { Text(text = priority.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
        colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
            containerColor = color,
            labelColor = textColor
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedWantChip(needWant: String) {
    val (color, textColor) = if (needWant.uppercase() == "NEED") {
        androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer to androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        androidx.compose.material3.MaterialTheme.colorScheme.tertiaryContainer to androidx.compose.material3.MaterialTheme.colorScheme.onTertiaryContainer
    }
    FilterChip(
        selected = false,
        onClick = {},
        label = { Text(text = needWant.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            containerColor = color,
            labelColor = textColor
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusChip(status: String) {
    val (color, textColor) = when (status.uppercase()) {
        "PLANNED" -> androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer to androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
        "RECOMMENDED" -> androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer to androidx.compose.material3.MaterialTheme.colorScheme.onSecondaryContainer
        "PURCHASED" -> androidx.compose.material3.MaterialTheme.colorScheme.tertiaryContainer to androidx.compose.material3.MaterialTheme.colorScheme.onTertiaryContainer
        "DEFERRED" -> androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest to androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        "CANCELLED" -> androidx.compose.material3.MaterialTheme.colorScheme.errorContainer to androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
        else -> androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest to androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    }
    SuggestionChip(
        onClick = {},
        label = { Text(text = status.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Medium) },
        colors = androidx.compose.material3.SuggestionChipDefaults.suggestionChipColors(
            containerColor = color,
            labelColor = textColor
        )
    )
}

@Composable
fun EmptyState(
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        actionText?.let { text ->
            androidx.compose.material3.TextButton(
                onClick = onAction!!,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(text = text, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RequirementCard(
    name: String,
    price: Long,
    quantity: Int,
    priority: String,
    needWant: String,
    status: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                PriorityChip(priority)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "₹${price / 100} × $quantity = ₹${price * quantity / 100}", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                NeedWantChip(needWant)
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusChip(status)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun PlanItemRow(
    name: String,
    quantity: Int,
    unitPrice: Int,
    isSelected: Boolean,
    onSelectionChange: (Boolean) -> Unit,
    onQtyChange: (Int) -> Unit,
    onPriceChange: (Int) -> Unit,
    plannedQty: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer else androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                androidx.compose.material3.Checkbox(
                    checked = isSelected,
                    onCheckedChange = onSelectionChange
                )
                Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                androidx.compose.material3.OutlinedTextField(
                    value = quantity.toString(),
                    onValueChange = { onQtyChange(it.toIntOrNull() ?: 0) },
                    label = { Text("Bought qty", fontSize = 10.sp) },
                    modifier = Modifier.width(80.dp),
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                androidx.compose.material3.OutlinedTextField(
                    value = unitPrice.toString(),
                    onValueChange = { onPriceChange(it.toIntOrNull() ?: 0) },
                    label = { Text("Actual ₹/unit", fontSize = 10.sp) },
                    modifier = Modifier.width(100.dp),
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                Text(text = "Planned: $plannedQty", fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}