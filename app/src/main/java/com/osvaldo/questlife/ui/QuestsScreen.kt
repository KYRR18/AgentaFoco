package com.osvaldo.questlife.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osvaldo.questlife.data.Quest
import com.osvaldo.questlife.data.QuestType
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuestsScreen() {
    val colors = MaterialTheme.colorScheme
    val repository = repo()
    val scope = rememberCoroutineScope()
    val perms = rememberPermState()
    val quests by remember(repository) { repository.observeQuests() }.collectAsStateWithLifecycle(null)
    val usage by remember(repository) { repository.observeTodayUsage() }.collectAsStateWithLifecycle(emptyMap())
    var creating by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val entries = quests
    val today by produceState(LocalDate.now().toEpochDay()) {
        while (true) {
            value = LocalDate.now().toEpochDay()
            delay(60_000L - Math.floorMod(System.currentTimeMillis(), 60_000L))
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            HeroQuestHeading("Misiones", "Registra hábitos y pon límites diarios a tus apps.")
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { creating = true },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
            ) {
                Icon(Icons.Outlined.Add, null, Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text("Nueva misión")
            }
        }
        if (entries == null) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        } else if (entries.isEmpty()) {
            item {
                HeroQuestEmpty(Icons.Outlined.Checklist, "Sin misiones", "Crea tu primera misión para empezar a ganar experiencia y oro.")
            }
        } else {
            itemsIndexed(entries, key = { _, quest -> quest.id }) { index, quest ->
                QuestCard(
                    quest = quest,
                    position = index + 1,
                    used = usage[quest.id].takeIf { perms.usage },
                    completedToday = quest.lastCompletedEpochDay == today,
                    failedToday = quest.lastFailedEpochDay == today,
                    onToggle = { active -> scope.launch { repository.upsertQuest(quest.copy(active = active)) } },
                    onComplete = { scope.launch { repository.completeQuest(quest.id) } },
                    onEdit = { editingId = quest.id },
                    onDelete = { deletingId = quest.id },
                )
            }
        }
    }
    val editing = entries?.find { it.id == editingId }
    if (creating || editing != null) {
        QuestDialog(editing, onDismiss = { creating = false; editingId = null }) { quest ->
            creating = false
            editingId = null
            scope.launch { repository.upsertQuest(quest) }
        }
    }
    entries?.find { it.id == deletingId }?.let { quest ->
        DeleteDialog("Eliminar misión", quest.title, onDismiss = { deletingId = null }) {
            deletingId = null
            scope.launch { repository.deleteQuest(quest.id) }
        }
    }
}

@Composable
private fun QuestCard(
    quest: Quest,
    position: Int,
    used: Int?,
    completedToday: Boolean,
    failedToday: Boolean,
    onToggle: (Boolean) -> Unit,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val appLimit = quest.type == QuestType.APP_LIMIT
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    HeroQuestPanel {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (appLimit) Icons.Outlined.PhoneAndroid else Icons.Outlined.CheckCircle,
                null, tint = colors.primary,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (appLimit) "Límite de app" else "Hábito",
                    color = colors.onSurfaceVariant,
                    style = type.labelLarge,
                )
                Text(quest.title, color = colors.onSurface, style = type.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text(position.toString().padStart(2, '0'), color = colors.onSurfaceVariant, style = type.labelSmall)
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.MoreVert, "Opciones de misión: ${quest.title}") }
                DropdownMenu(menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Editar") }, onClick = { menu = false; onEdit() })
                    DropdownMenuItem(
                        text = { Text(if (quest.active) "Pausar" else "Reactivar") },
                        onClick = { menu = false; onToggle(!quest.active) },
                    )
                    DropdownMenuItem(text = { Text("Eliminar") }, onClick = { menu = false; onDelete() })
                }
            }
        }
        Text(
            buildList {
                add("+${quest.xpReward} XP")
                if (appLimit) add("−${quest.hpPenalty} HP al superar el límite")
                if (quest.streakDays > 0) {
                    add(if (quest.streakDays == 1) "Racha de 1 día" else "Racha de ${quest.streakDays} días")
                }
            }.joinToString(" · "),
            color = colors.onSurface,
            style = type.bodyMedium,
        )
        HorizontalDivider(color = colors.outlineVariant)
        if (appLimit) {
            HeroQuestUsage(quest.targetAppLabel ?: "Uso de la app", used, quest.dailyLimitMinutes)
        } else {
            HeroQuestMeter(if (completedToday) 1f else 0f, colors.secondary, "Progreso de la misión")
        }
        val status = when {
            completedToday -> "Completada hoy"
            failedToday -> "Límite superado hoy"
            !quest.active -> "En pausa"
            !appLimit -> "Completar"
            else -> ""
        }
        Crossfade(targetState = status, modifier = Modifier.animateContentSize(), label = "Estado de misión") { state ->
            when (state) {
                "Completar" -> Button(
                    onClick = onComplete,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
                ) { Text("Completar") }
                "" -> Unit
                else -> Text(state, color = if (state == "Límite superado hoy") colors.error else colors.onSurface,
                    style = type.labelLarge, modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

@Composable
private fun QuestDialog(initial: Quest?, onDismiss: () -> Unit, onSave: (Quest) -> Unit) {
    val reader = usageReader()
    var title by rememberSaveable(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var type by rememberSaveable(initial?.id) { mutableStateOf(initial?.type ?: QuestType.APP_LIMIT) }
    var pkg by rememberSaveable(initial?.id) { mutableStateOf(initial?.targetPackage) }
    var label by rememberSaveable(initial?.id) { mutableStateOf(initial?.targetAppLabel) }
    var limit by rememberSaveable(initial?.id) {
        mutableStateOf((initial?.dailyLimitMinutes?.takeIf { it > 0 } ?: 60).toString())
    }
    var xp by rememberSaveable(initial?.id) { mutableStateOf((initial?.xpReward ?: 50).toString()) }
    var hp by rememberSaveable(initial?.id) { mutableStateOf((initial?.hpPenalty ?: 10).toString()) }
    var notif by rememberSaveable(initial?.id) { mutableStateOf(initial?.notificationsEnabled ?: true) }
    var search by rememberSaveable(initial?.id) { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    val appLimit = type == QuestType.APP_LIMIT
    LaunchedEffect(reader, appLimit) {
        if (appLimit && apps == null) {
            apps = withContext(Dispatchers.IO) { reader.launchableApps().sortedBy { it.second.lowercase() } }
        }
    }
    val dailyMinutes = limit.toIntOrNull()?.takeIf { it > 0 }
    val xpReward = xp.toIntOrNull()
    val hpPenalty = hp.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nueva misión" else "Editar misión") },
        text = {
            Column(Modifier.animateContentSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(modifier = Modifier.heightIn(min = 48.dp), selected = appLimit, onClick = { type = QuestType.APP_LIMIT }, label = { Text("Límite de app") })
                    FilterChip(modifier = Modifier.heightIn(min = 48.dp), selected = !appLimit, onClick = { type = QuestType.HABIT }, label = { Text("Hábito") })
                }
                if (appLimit) {
                    Text(label?.let { "App elegida · $it" } ?: "Selecciona una app", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(search, { search = it }, label = { Text("Buscar app") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    val filtered = apps?.filter { it.second.contains(search, ignoreCase = true) }.orEmpty()
                    if (apps == null) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    } else if (filtered.isEmpty()) {
                        HeroQuestEmpty(Icons.Outlined.Search, "No hay apps que coincidan.", "Prueba con otro nombre.")
                    } else {
                        Column(Modifier.heightIn(max = 152.dp).verticalScroll(rememberScrollState())) {
                            filtered.take(40).forEach { (packageName, appLabel) ->
                                val chosen = packageName == pkg
                                Row(
                                    Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).selectable(
                                        chosen,
                                        role = Role.RadioButton,
                                        onClick = {
                                            pkg = packageName
                                            label = appLabel
                                            if (title.isBlank()) title = "Máx. en $appLabel"
                                        },
                                    ).padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(appLabel, Modifier.weight(1f))
                                    if (chosen) Icon(Icons.Outlined.Check, null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    QuestNumberField(limit, { limit = it }, "Límite diario (min)", invalid = limit.isNotEmpty() && dailyMinutes == null)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 60, 120).forEach { minutes ->
                            androidx.compose.material3.AssistChip(
                                onClick = { limit = minutes.toString() },
                                label = { Text("$minutes min") },
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    labelColor = MaterialTheme.colorScheme.onTertiary,
                                ),
                            )
                        }
                    }
                }
                QuestNumberField(xp, { xp = it }, "XP de recompensa", invalid = xp.isNotEmpty() && xpReward == null)
                if (appLimit) {
                    QuestNumberField(hp, { hp = it }, "Penalización de HP", invalid = hp.isNotEmpty() && hpPenalty == null)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Notificaciones", Modifier.weight(1f))
                        Switch(notif, { notif = it }, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).semantics { contentDescription = "Notificaciones de la misión" })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
                enabled = title.isNotBlank() && xpReward != null &&
                    (!appLimit || (pkg != null && dailyMinutes != null && hpPenalty != null)),
                onClick = {
                    val base = initial ?: Quest(title = title, type = type)
                    onSave(
                        base.copy(
                            title = title.trim(),
                            type = type,
                            targetPackage = pkg.takeIf { appLimit },
                            targetAppLabel = label.takeIf { appLimit },
                            dailyLimitMinutes = if (appLimit) checkNotNull(dailyMinutes) else 0,
                            xpReward = checkNotNull(xpReward),
                            hpPenalty = if (appLimit) checkNotNull(hpPenalty) else base.hpPenalty,
                            notificationsEnabled = notif,
                        ),
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancelar") } },
    )
}

@Composable
private fun QuestNumberField(value: String, onChange: (String) -> Unit, label: String, invalid: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        isError = invalid,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
