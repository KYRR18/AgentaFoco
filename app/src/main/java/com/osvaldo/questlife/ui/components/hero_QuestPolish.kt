package com.osvaldo.questlife.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Presentation shared only by the hero and quest screens.
@Composable
internal fun HeroQuestPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
    }
}

@Composable
internal fun HeroQuestHeading(title: String, description: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, Modifier.semantics { heading() }, color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineMedium)
        description?.let {
            Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun HeroQuestSection(title: String) {
    Text(title, Modifier.semantics { heading() }, color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleMedium)
}

@Composable
internal fun HeroQuestEmpty(icon: ImageVector, title: String, description: String) {
    HeroQuestPanel {
        // The adjacent heading conveys the icon's meaning to accessibility services.
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun HeroQuestMeter(fraction: Float, color: Color, label: String) {
    val colors = MaterialTheme.colorScheme
    val fillColor = if (color == colors.secondary && colors.surface.luminance() < 0.5f) colors.primary else color
    val progress by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(450), label = label)
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp).semantics { contentDescription = label },
        color = fillColor,
        trackColor = if (color == colors.tertiary) Color(0xFF0B2A5B) else colors.outlineVariant,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

@Composable
internal fun HeroQuestUsage(name: String, minutes: Int?, limit: Int) {
    val colors = MaterialTheme.colorScheme
    val fraction = if (limit > 0 && minutes != null) minutes / limit.toFloat() else 0f
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(name, color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
        Text(
            if (minutes == null) "Sin medición hoy · Límite de ${limit} min" else "${minutes} / ${limit} min hoy",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        HeroQuestMeter(fraction, if (fraction > 1f) colors.error else colors.secondary, "Uso de la app")
    }
}
