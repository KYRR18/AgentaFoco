package com.osvaldo.questlife.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osvaldo.questlife.ui.components.FocusPageHeading
import com.osvaldo.questlife.ui.components.FocusPanel
import com.osvaldo.questlife.data.DayStat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Spanish = Locale.forLanguageTag("es")
private val FullDate = DateTimeFormatter.ofPattern("d 'de' MMMM", Spanish)

@Composable
fun StatsScreen() {
    val repository = repo()
    val stats by remember(repository) { repository.observeWeeklyStats() }.collectAsStateWithLifecycle(null)
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val days = stats

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { FocusPageHeading("Estadísticas", "Últimos 7 días") }
        if (days == null) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            return@LazyColumn
        }
        if (days.isEmpty() || days.all { it.minutesUsed == 0 && it.completed == 0 && it.failed == 0 && it.xpGained == 0 && it.goldGained == 0 && it.hpLost == 0 }) {
            item {
                FocusPanel {
                    Icon(Icons.Filled.BarChart, "Estadísticas vacías", tint = colors.secondary, modifier = Modifier.size(32.dp))
                    Text("Sin actividad esta semana", style = type.titleMedium)
                    Text("Completa una misión para ver tu progreso.", style = type.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            return@LazyColumn
        }

        item {
            FocusPanel {
                Text(
                    "Tiempo en apps",
                    Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = type.titleMedium,
                )
                Text("${days.sumOf { it.minutesUsed }} min en total", style = type.titleLarge)
                HorizontalDivider(color = colors.outlineVariant)
                WeekChart(days, listOf(ChartSeries("min", colors.primary, days.map { it.minutesUsed })))
                Text("Uso registrado en misiones con límite de app.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        item {
            FocusPanel {
                Text(
                    "Misiones",
                    Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = type.titleMedium,
                )
                val completed = ChartSeries("Completadas", colors.secondary, days.map { it.completed })
                val failed = ChartSeries("Fallidas", colors.error, days.map { it.failed })
                listOf(completed, failed).forEach { series ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(8.dp).background(series.color, MaterialTheme.shapes.extraSmall))
                        Text("${series.label} · ${series.values.sum()}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
                WeekChart(days, listOf(completed, failed))
            }
        }
        item {
            FocusPanel {
                Text(
                    "Balance semanal",
                    Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = type.titleMedium,
                )
                HorizontalDivider(color = colors.outlineVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.align(Alignment.CenterVertically).size(8.dp).background(colors.tertiary, MaterialTheme.shapes.extraSmall))
                    Text("+${days.sumOf { it.xpGained }} XP")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.align(Alignment.CenterVertically).size(8.dp).background(colors.tertiary, MaterialTheme.shapes.extraSmall))
                    Text("+${days.sumOf { it.goldGained }} de oro")
                }
                Text("−${days.sumOf { it.hpLost }} HP")
            }
        }
    }
}

private data class ChartSeries(val label: String, val color: Color, val values: List<Int>)

@Composable
private fun WeekChart(days: List<DayStat>, series: List<ChartSeries>) {
    val dates = days.map { LocalDate.ofEpochDay(it.epochDay) }
    val domain = series.maxOf { it.values.maxOrNull() ?: 0 }.coerceAtLeast(1)
    val grid = MaterialTheme.colorScheme.outlineVariant
    val description = dates.mapIndexed { index, date ->
        val values = series.joinToString(", ") { "${it.values[index]} ${it.label.lowercase(Spanish)}" }
        "${date.format(FullDate)}, $values"
    }.joinToString(". ")
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val axisWidth = 40.dp * fontScale
    val labelSpace = 64.dp * fontScale

    val entry = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entry.animateTo(1f, tween(600)) }
    val weekday = remember { DateTimeFormatter.ofPattern("EEE", Spanish) }
    val half = if (domain % 2 == 0) "${domain / 2}" else "${domain / 2},5"

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (series.size == 1) "Minutos por día" else "Misiones por día",
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
        )
        // Each day keeps enough room for both values at large font sizes; the chart can scroll.
        BoxWithConstraints(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description }) {
            val chartWidth = maxOf(maxWidth, axisWidth + 8.dp + (days.size * series.size * 48).dp * fontScale)
            Row(
                Modifier.horizontalScroll(rememberScrollState()).width(chartWidth),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    Modifier.width(axisWidth).padding(top = labelSpace).height(128.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    Text("$domain", color = labelColor, style = MaterialTheme.typography.bodySmall)
                    Text(half, color = labelColor, style = MaterialTheme.typography.bodySmall)
                    Text("0", color = labelColor, style = MaterialTheme.typography.bodySmall)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth().height(labelSpace + 128.dp)) {
                        Canvas(Modifier.matchParentSize()) {
                            repeat(3) { line ->
                                val y = labelSpace.toPx() + 128.dp.toPx() * line / 2
                                drawLine(grid, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            }
                        }
                        Row(Modifier.fillMaxSize()) {
                            dates.indices.forEach { day ->
                                Row(
                                    Modifier.weight(1f).fillMaxHeight().padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    series.forEach { data ->
                                        Column(
                                            Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(data.values[day].toString(), style = MaterialTheme.typography.labelSmall, color = labelColor, maxLines = 1, softWrap = false)
                                            Box(
                                                Modifier.width(24.dp)
                                                    .height(128.dp * (data.values[day].toFloat() / domain) * entry.value)
                                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                    .background(data.color),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth()) {
                        dates.forEach { date ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(date.format(weekday).trimEnd('.'), color = labelColor, style = MaterialTheme.typography.labelSmall)
                                Text(date.dayOfMonth.toString(), color = labelColor, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
