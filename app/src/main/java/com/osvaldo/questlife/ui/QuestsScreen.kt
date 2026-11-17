package com.osvaldo.questlife.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osvaldo.questlife.data.Quest
import com.osvaldo.questlife.data.QuestType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuestsScreen() {
    val repo = repo()
    val reader = usageReader()
    val scope = rememberCoroutineScope()
    val perms = rememberPermState()
    val quests by repo.observeQuests().collectAsStateWithLifecycle(emptyList<Quest>())
    var editing by remember { mutableStateOf<Quest?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Quest?>(null) }
    var usage by remember { mutableStateOf(mapOf<String, Int>()) }
    val pkgs = quests.filter { it.type == QuestType.APP_LIMIT }.mapNotNull { it.targetPackage }
    LaunchedEffect(pkgs, perms.usage) {
        while (true) {
            usage = withContext(Dispatchers.IO) {
                if (perms.usage) pkgs.associateWith { reader.minutesUsedToday(it) } else emptyMap()
            }
            delay(60_000)
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }) { Icon(Icons.Filled.Add, "Nueva misión") }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text("Misiones", style = MaterialTheme.typography.headlineMedium) }
            item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { PermissionCards(perms) } }
            if (quests.isEmpty()) item { Text("No hay misiones. Pulsa + para crear la primera.") }
            items(quests, key = { it.id }) { q ->
                QuestCard(
                    q, usage[q.targetPackage] ?: 0,
                    onToggle = { scope.launch { repo.upsertQuest(q.copy(active = it)) } },
                    onComplete = { scope.launch { repo.completeQuest(q.id) } },
                    onEdit = { editing = q; showDialog = true },
                    onDelete = { toDelete = q },
                )
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
    if (showDialog) {
        QuestDialog(editing, onDismiss = { showDialog = false }) { q ->
            showDialog = false
            scope.launch { repo.upsertQuest(q) }
        }
    }
    toDelete?.let { q ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Eliminar misión") },
            text = { Text("¿Eliminar \"${q.title}\"?") },
            confirmButton = { TextButton(onClick = { scope.launch { repo.deleteQuest(q.id) }; toDelete = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun QuestCard(
    q: Quest, used: Int,
    onToggle: (Boolean) -> Unit, onComplete: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (q.type == QuestType.APP_LIMIT) Icons.Filled.PhoneAndroid else Icons.Filled.CheckCircle,
                    null, tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(q.title, style = MaterialTheme.typography.titleMedium)
                    Text("+${q.xpReward} XP · -${q.hpPenalty} HP", style = MaterialTheme.typography.bodySmall)
                }
                if (q.streakDays > 0) Text("🔥${q.streakDays}", style = MaterialTheme.typography.titleMedium)
                Switch(checked = q.active, onCheckedChange = onToggle)
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Menú") }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text("Editar") }, onClick = { menu = false; onEdit() })
                        DropdownMenuItem(text = { Text("Eliminar") }, onClick = { menu = false; onDelete() })
                    }
                }
            }
            if (q.type == QuestType.APP_LIMIT) {
                val f = if (q.dailyLimitMinutes > 0) used / q.dailyLimitMinutes.toFloat() else 0f
                Text("${q.targetAppLabel ?: "App"}: $used / ${q.dailyLimitMinutes} min")
                LinearProgressIndicator(
                    progress = { f.coerceIn(0f, 1f) },
                    color = usageColor(f),
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                )
            } else {
                Button(onClick = onComplete, enabled = q.active) { Text("Completar") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestDialog(initial: Quest?, onDismiss: () -> Unit, onSave: (Quest) -> Unit) {
    val reader = usageReader()
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: QuestType.APP_LIMIT) }
    var pkg by remember { mutableStateOf(initial?.targetPackage) }
    var label by remember { mutableStateOf(initial?.targetAppLabel) }
    var limit by remember { mutableFloatStateOf((initial?.dailyLimitMinutes?.takeIf { it > 0 } ?: 60).toFloat()) }
    var xp by remember { mutableStateOf((initial?.xpReward ?: 50).toString()) }
    var hp by remember { mutableStateOf((initial?.hpPenalty ?: 10).toString()) }
    var notif by remember { mutableStateOf(initial?.notificationsEnabled ?: true) }
    var apps by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { reader.launchableApps().sortedBy { it.second.lowercase() } }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nueva misión" else "Editar misión") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(type == QuestType.APP_LIMIT, { type = QuestType.APP_LIMIT }, label = { Text("Límite de app") })
                    FilterChip(type == QuestType.HABIT, { type = QuestType.HABIT }, label = { Text("Hábito") })
                }
                if (type == QuestType.APP_LIMIT) {
                    Text("App: ${label ?: "ninguna"}", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(search, { search = it }, label = { Text("Buscar app") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    val filtered = apps.filter { it.second.contains(search, true) }.take(40)
                    Column(Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState())) {
                        filtered.forEach { (p, l) ->
                            Text(
                                l,
                                modifier = Modifier.fillMaxWidth()
                                    .clickable2 { pkg = p; label = l; if (title.isBlank()) title = "Máx. en $l" }
                                    .padding(vertical = 8.dp),
                                color = if (p == pkg) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Text("Límite diario: ${limit.toInt()} min")
                    Slider(limit, { limit = it }, valueRange = 5f..240f)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 30, 60, 120).forEach { m ->
                            AssistChip(onClick = { limit = m.toFloat() }, label = { Text("$m") })
                        }
                    }
                }
                OutlinedTextField(xp, { xp = it.filter(Char::isDigit) }, label = { Text("XP de recompensa") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hp, { hp = it.filter(Char::isDigit) }, label = { Text("Penalización de HP") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Notificaciones", Modifier.weight(1f))
                    Switch(notif, { notif = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && (type == QuestType.HABIT || pkg != null),
                onClick = {
                    val base = initial ?: Quest(title = title, type = type)
                    onSave(
                        base.copy(
                            title = title.trim(), type = type,
                            targetPackage = if (type == QuestType.APP_LIMIT) pkg else null,
                            targetAppLabel = if (type == QuestType.APP_LIMIT) label else null,
                            dailyLimitMinutes = if (type == QuestType.APP_LIMIT) limit.toInt() else 0,
                            xpReward = xp.toIntOrNull() ?: 50,
                            hpPenalty = hp.toIntOrNull() ?: 10,
                            notificationsEnabled = notif,
                        )
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

private fun Modifier.clickable2(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))
