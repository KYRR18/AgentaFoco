package com.osvaldo.questlife.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.AssistChip as MaterialAssistChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.osvaldo.questlife.ui.theme.E4Colors

internal val PagePadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)

@Composable
internal fun PageHeading(title: String, description: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            title,
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium,
        )
        description?.let {
            Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun SectionHeading(title: String) {
    Text(
        title,
        Modifier.semantics { heading() },
        color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
internal fun LedgerPanel(content: @Composable ColumnScope.() -> Unit) {
    Panel(Modifier, content)
}

@Composable
fun E4Header(title: String, subtitle: String?, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = E4Colors.navy,
        contentColor = Color.White,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val tile = Modifier.size(12.dp)
                val shape = MaterialTheme.shapes.extraSmall
                Box(tile.background(E4Colors.blue, shape))
                Box(tile.background(E4Colors.amber, shape))
                Box(tile.background(E4Colors.blue, shape))
            }
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            subtitle?.let {
                Text(it, color = E4Colors.lightBlue, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun E4Card(label: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Panel(modifier) {
        SectionHeading(label)
        content()
    }
}

@Composable
fun E4SectionNumber(text: String) {
    Text(
        text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall,
    )
}

@Composable
private fun Panel(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceVariant,
        contentColor = colors.onSurface,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
internal fun AssistChip(onClick: () -> Unit, label: @Composable () -> Unit) {
    MaterialAssistChip(
        onClick = onClick,
        label = label,
        shape = MaterialTheme.shapes.small,
        border = null,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = E4Colors.amber,
            labelColor = E4Colors.navy,
        ),
    )
}

@Composable
internal fun EmptyPanel(icon: ImageVector, title: String, description: String) {
    LedgerPanel {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.secondary)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionHeading(title)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun Meter(
    fraction: Float,
    color: Color,
    track: Color = E4Colors.lightBlue,
) {
    val target = fraction.coerceIn(0f, 1f)
    val progress by animateFloatAsState(target, tween(450), label = "Progreso")
    val colors = MaterialTheme.colorScheme
    val trackColor = if (track == colors.outlineVariant) E4Colors.lightBlue else track
    // The hero screen passes primary for HP and tertiary for XP.
    val fillColor = if (color == colors.primary) {
        if (target <= 0.25f) E4Colors.danger else E4Colors.success
    } else {
        color
    }
    Canvas(
        Modifier.fillMaxWidth().height(9.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f)
        },
    ) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(trackColor, cornerRadius = radius)
        if (progress > 0f) {
            drawRoundRect(fillColor, size = Size(width = size.width * progress, height = size.height), cornerRadius = radius)
        }
    }
}

@Composable
internal fun UsageMeter(name: String, minutes: Int?, limit: Int) {
    val fraction = if (limit > 0 && minutes != null) minutes / limit.toFloat() else 0f
    val colors = MaterialTheme.colorScheme
    val tint = if (fraction > 1f) E4Colors.danger else colors.secondary
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(name, color = colors.secondary, style = MaterialTheme.typography.labelLarge)
        Text(
            if (minutes == null) "Sin medición hoy · Límite de ${limit} min" else "${minutes} / ${limit} min hoy",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        Meter(fraction, tint)
    }
}

@Composable
internal fun DeleteDialog(title: String, item: String, onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text("¿Eliminar «$item»?") },
        confirmButton = {
            TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text("Eliminar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
