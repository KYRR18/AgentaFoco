package com.osvaldo.questlife.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osvaldo.questlife.data.PlayerStats
import com.osvaldo.questlife.data.QuestType
import com.osvaldo.questlife.data.RpgRules
import kotlinx.coroutines.launch

private val CoverNavy = Color(0xFF0B2A5B)
private val CoverSubtitle = Color(0xFFCADCFC)

private fun titleForLevel(level: Int): String = when {
    level >= 20 -> "Leyenda"
    level >= 12 -> "Paladín"
    level >= 6 -> "Caballero"
    level >= 3 -> "Escudero"
    else -> "Novato"
}

private fun streakDuration(days: Int): String = if (days == 1) "1 día" else "$days días"

@Composable
fun CharacterScreen() {
    val repository = repo()
    val scope = rememberCoroutineScope()
    val perms = rememberPermState()
    val player by remember(repository) { repository.observePlayer() }.collectAsStateWithLifecycle(null)
    val quests by remember(repository) { repository.observeQuests() }.collectAsStateWithLifecycle(emptyList())
    val usage by remember(repository) { repository.observeTodayUsage() }.collectAsStateWithLifecycle(emptyMap())
    var editing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }

    val streaks = quests.filter { it.active && it.streakDays > 0 }.sortedByDescending { it.streakDays }
    val limits = quests.filter { it.active && it.type == QuestType.APP_LIMIT }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        item { HeroQuestHeading("Héroe") }
        item {
            val current = player
            Crossfade(targetState = current != null, modifier = Modifier.animateContentSize(), label = "Carga del héroe") { loaded ->
                if (!loaded) LinearProgressIndicator(Modifier.fillMaxWidth())
                else if (current != null) HeroCard(current, streaks.firstOrNull()?.streakDays ?: 0) {
                    draft = current.name
                    editing = true
                }
            }
        }
        if (!perms.usage || !perms.notif) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { PermissionCards(perms) }
            }
        }
        item { HeroQuestSection("Rachas activas") }
        item {
            Crossfade(targetState = streaks.isEmpty(), modifier = Modifier.animateContentSize(), label = "Rachas activas") { empty ->
                if (empty) {
                    HeroQuestEmpty(Icons.Outlined.LocalFireDepartment, "Sin rachas activas", "Completa una misión para empezar una racha.")
                } else {
                    HeroQuestPanel {
                        streaks.forEachIndexed { index, quest ->
                            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocalFireDepartment, null, tint = MaterialTheme.colorScheme.primary)
                                Text(quest.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                                Text(streakDuration(quest.streakDays), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
        if (limits.isNotEmpty()) {
            item { HeroQuestSection("Uso de hoy") }
            item {
                HeroQuestPanel {
                    limits.forEachIndexed { index, quest ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        HeroQuestUsage(quest.targetAppLabel ?: quest.title, usage[quest.id].takeIf { perms.usage }, quest.dailyLimitMinutes)
                    }
                }
            }
        }
    }
    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Cambiar nombre") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Nombre del héroe") },
                    supportingText = { Text("${draft.trim().length} / 24 caracteres") },
                    isError = draft.trim().length > 24,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                    enabled = draft.trim().length in 1..24,
                    onClick = {
                        val name = draft.trim()
                        editing = false
                        scope.launch { repository.renamePlayer(name) }
                    },
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editing = false }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun HeroCard(player: PlayerStats, streakDays: Int, onEdit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography

    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            color = CoverNavy,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val tile = Modifier.size(8.dp)
                    val shape = MaterialTheme.shapes.extraSmall
                    Box(tile.background(colors.secondary, shape))
                    Box(tile.background(colors.tertiary, shape))
                    Box(tile.background(colors.secondary, shape))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(player.name, Modifier.semantics { heading() }, style = type.headlineLarge)
                        Text(titleForLevel(player.level), color = CoverSubtitle, style = type.bodyLarge)
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)) {
                        Icon(Icons.Outlined.Edit, "Cambiar nombre")
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroStat("Nivel", "${player.level}", Modifier.weight(1f))
            HeroStat("Oro", "${player.gold}", Modifier.weight(1f), accented = true)
        }
        HeroMeter("Vida (HP)", player.hp, player.maxHp,
            if (player.maxHp <= 0 || player.hp <= player.maxHp * 0.25f) colors.error else colors.secondary)
        HeroMeter("Experiencia (XP)", player.xp, RpgRules.xpForLevel(player.level), colors.tertiary)
        HeroStat("Mejor racha activa", streakDuration(streakDays), Modifier.fillMaxWidth(), accented = true)
    }
}

@Composable
private fun HeroStat(label: String, value: String, modifier: Modifier, accented: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceVariant,
        contentColor = colors.onSurface,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = colors.onSurfaceVariant, style = type.labelLarge)
            if (accented) {
                Surface(color = colors.tertiary, contentColor = colors.onTertiary, shape = MaterialTheme.shapes.small) {
                    Text(value, Modifier.padding(8.dp), style = type.titleLarge)
                }
            } else {
                Text(value, style = type.titleLarge, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun HeroMeter(label: String, value: Int, max: Int, color: Color) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    HeroQuestPanel {
        Text(label, color = colors.onSurfaceVariant, style = type.labelLarge)
        Text("$value / $max", style = type.bodyMedium)
        val fraction = if (max > 0) value / max.toFloat() else 0f
        HeroQuestMeter(fraction, color, label)
    }
}
