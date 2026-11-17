package com.osvaldo.questlife.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osvaldo.questlife.data.PlayerStats
import com.osvaldo.questlife.data.Quest
import com.osvaldo.questlife.data.QuestType
import com.osvaldo.questlife.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

fun titleForLevel(level: Int): String = when {
    level >= 20 -> "Leyenda"
    level >= 12 -> "Paladín"
    level >= 6 -> "Caballero"
    level >= 3 -> "Escudero"
    else -> "Novato"
}

fun usageColor(fraction: Float): Color = when {
    fraction > 1f -> HpRed
    fraction >= 0.8f -> Amber
    else -> OkGreen
}

@Composable
fun Emblem(level: Int, modifier: Modifier = Modifier) {
    val tier = when { level >= 20 -> 4; level >= 12 -> 3; level >= 6 -> 2; level >= 3 -> 1; else -> 0 }
    val gold = MaterialTheme.colorScheme.primary
    val fill = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier.size(96.dp)) {
        val w = size.width; val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.1f, h * 0.1f); lineTo(w * 0.9f, h * 0.1f)
            lineTo(w * 0.9f, h * 0.55f)
            quadraticTo(w * 0.9f, h * 0.85f, w * 0.5f, h * 0.97f)
            quadraticTo(w * 0.1f, h * 0.85f, w * 0.1f, h * 0.55f); close()
        }
        drawPath(shield, fill)
        drawPath(shield, gold, style = Stroke(width = 5f + tier * 2f))
        // estrellas = tier + 1
        val n = tier + 1
        val r = w * 0.07f
        for (i in 0 until n) {
            val cx = w * (0.5f + (i - (n - 1) / 2f) * 0.17f)
            val star = Path()
            for (k in 0 until 10) {
                val rad = if (k % 2 == 0) r * 1.6f else r * 0.7f
                val a = Math.PI / 5 * k - Math.PI / 2
                val p = Offset(cx + (rad * Math.cos(a)).toFloat(), h * 0.38f + (rad * Math.sin(a)).toFloat())
                if (k == 0) star.moveTo(p.x, p.y) else star.lineTo(p.x, p.y)
            }
            star.close(); drawPath(star, gold)
        }
        // espada
        drawLine(gold, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.82f), strokeWidth = 6f)
        drawLine(gold, Offset(w * 0.4f, h * 0.58f), Offset(w * 0.6f, h * 0.58f), strokeWidth = 6f)
    }
}

@Composable
fun CharacterScreen() {
    val repo = repo()
    val reader = usageReader()
    val perms = rememberPermState()
    val player by repo.observePlayer().collectAsStateWithLifecycle(PlayerStats())
    val quests by repo.observeQuests().collectAsStateWithLifecycle(emptyList<Quest>())
    var usage by remember { mutableStateOf(mapOf<String, Int>()) }
    val limitQuests = quests.filter { it.type == QuestType.APP_LIMIT && it.active && it.targetPackage != null }
    val pkgs = limitQuests.mapNotNull { it.targetPackage }
    LaunchedEffect(pkgs, perms.usage) {
        while (true) {
            usage = withContext(Dispatchers.IO) {
                if (perms.usage) pkgs.associateWith { reader.minutesUsedToday(it) } else emptyMap()
            }
            delay(60_000)
        }
    }
    val need = 100 * player.level
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PermissionCards(perms)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Emblem(player.level)
                Spacer(Modifier.height(8.dp))
                Text(player.name, style = MaterialTheme.typography.headlineMedium)
                Text("${titleForLevel(player.level)} · Nivel ${player.level}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Bar("XP", player.xp, need, XpGreen)
                Spacer(Modifier.height(8.dp))
                Bar("HP", player.hp, player.maxHp, HpRed)
                Spacer(Modifier.height(8.dp))
                Text("🪙 ${player.gold} de oro", style = MaterialTheme.typography.titleMedium)
            }
        }
        val streaks = quests.filter { it.streakDays > 0 }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Rachas activas", style = MaterialTheme.typography.titleMedium)
                if (streaks.isEmpty()) Text("Aún sin rachas. ¡Cumple una misión hoy!")
                streaks.sortedByDescending { it.streakDays }.forEach {
                    Text("🔥 ${it.streakDays} días · ${it.title}")
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Uso de hoy", style = MaterialTheme.typography.titleMedium)
                if (limitQuests.isEmpty()) Text("Sin límites de apps activos.")
                limitQuests.forEach { q ->
                    val used = usage[q.targetPackage] ?: 0
                    val f = if (q.dailyLimitMinutes > 0) used / q.dailyLimitMinutes.toFloat() else 0f
                    Text("${q.targetAppLabel ?: q.title}: $used / ${q.dailyLimitMinutes} min")
                    LinearProgressIndicator(
                        progress = { f.coerceIn(0f, 1f) },
                        color = usageColor(f),
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Bar(label: String, value: Int, max: Int, color: Color) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text("$value / $max")
        }
        LinearProgressIndicator(
            progress = { if (max > 0) (value / max.toFloat()).coerceIn(0f, 1f) else 0f },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(12.dp),
        )
    }
}
