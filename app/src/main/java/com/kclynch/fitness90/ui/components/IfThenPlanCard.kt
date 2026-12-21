package com.kclynch.fitness90.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * An editable "implementation intention" (if-then plan) — research on goal
 * achievement credits these with real adherence gains, though they rely on
 * being revisited, which is why this lives as a persistent, always-visible
 * card rather than a one-time setup step.
 */
@Composable
fun IfThenPlanCard(plan: String, onSave: (String) -> Unit, modifier: Modifier = Modifier) {
    var showEditDialog by remember { mutableStateOf(false) }

    Card(
        onClick = { showEditDialog = true },
        modifier = modifier
            .fillMaxWidth()
            .dashedBorder(color = Color(0xFFD1D5DB), cornerRadius = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.onSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Your if-then plan",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = plan.ifBlank { "Tap to set a plan, e.g. \"If it's Mon/Wed/Fri, then I train.\"" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (plan.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }

    if (showEditDialog) {
        TaskEditDialog(
            title = "Edit your if-then plan",
            initialValue = plan,
            confirmLabel = "Save",
            onDismiss = { showEditDialog = false },
            onConfirm = { newPlan ->
                onSave(newPlan)
                showEditDialog = false
            }
        )
    }
}
