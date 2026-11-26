package com.osvaldo.questlife.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.osvaldo.questlife.ui.components.FocusPageHeading
import com.osvaldo.questlife.ui.components.FocusPanel
import com.osvaldo.questlife.data.Reward
import kotlinx.coroutines.launch

@Composable
fun RewardsScreen() {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val repository = repo()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val rewards by remember(repository) { repository.observeRewards() }.collectAsStateWithLifecycle(null)
    val player by remember(repository) { repository.observePlayer() }.collectAsStateWithLifecycle(null)
    var creating by rememberSaveable { mutableStateOf(false) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var redeemingId by remember { mutableStateOf<Long?>(null) }

    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { FocusPageHeading("Tienda", "Canjea el oro de tus misiones por recompensas que tú elijas.") }
            item {
                FocusPanel {
                    Text("Saldo", color = colors.onSurface, style = type.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Paid, "Oro disponible", tint = colors.secondary)
                        Text(player?.let { "${it.gold} de oro disponible" } ?: "Cargando saldo…", style = type.titleLarge)
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                    Button(
                        onClick = { creating = true },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
                    ) {
                        Icon(Icons.Filled.Add, "Añadir", Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Nueva recompensa")
                    }
                }
            }
            val entries = rewards
            when {
                entries == null -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                entries.isEmpty() -> item {
                    FocusPanel {
                        Icon(Icons.Filled.Storefront, "Tienda vacía", tint = colors.secondary, modifier = Modifier.size(32.dp))
                        Text("Sin recompensas", style = type.titleMedium)
                        Text("Crea tu primera recompensa con el botón de arriba.", style = type.bodyMedium, color = colors.onSurfaceVariant)
                    }
                }
                else -> items(entries, key = { it.id }) { reward ->
                    RewardCard(
                        reward,
                        canRedeem = redeemingId == null && player?.gold?.let { it >= reward.costGold } == true,
                        gold = player?.gold,
                        onDelete = { deletingId = reward.id },
                    ) {
                        if (redeemingId != null) return@RewardCard
                        redeemingId = reward.id
                        scope.launch {
                            val redeemed = try {
                                repository.redeemReward(reward.id)
                            } finally {
                                redeemingId = null
                            }
                            snackbar.currentSnackbarData?.dismiss()
                            snackbar.showSnackbar(if (redeemed) "Recompensa canjeada" else "Oro insuficiente")
                        }
                    }
                }
            }
        }
    }
    if (creating) {
        RewardDialog(onDismiss = { creating = false }) { reward ->
            creating = false
            scope.launch { repository.upsertReward(reward) }
        }
    }
    rewards?.find { it.id == deletingId }?.let { reward ->
        DeleteDialog("Eliminar recompensa", reward.title, onDismiss = { deletingId = null }) {
            deletingId = null
            scope.launch { repository.deleteReward(reward.id) }
        }
    }
}

@Composable
private fun RewardCard(reward: Reward, canRedeem: Boolean, gold: Int?, onDelete: () -> Unit, onRedeem: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    FocusPanel {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(RewardIcon.fromKey(reward.emoji).drawable),
                contentDescription = RewardIcon.fromKey(reward.emoji).contentDescription,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(reward.title, color = colors.onSurface, style = type.titleMedium)
                Text("${reward.costGold} de oro", style = type.bodyMedium)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.DeleteOutline, "Eliminar ${reward.title}")
            }
        }
        HorizontalDivider(color = colors.outlineVariant)
        if (reward.timesRedeemed > 0) {
            val times = reward.timesRedeemed
            Text(
                if (times == 1) "Canjeada 1 vez" else "Canjeada $times veces",
                color = colors.onSurfaceVariant,
                style = type.bodySmall,
            )
        }
        Button(
            onClick = onRedeem,
            modifier = Modifier.heightIn(min = 48.dp),
            enabled = canRedeem,
            colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
        ) { Text("Canjear") }
        if (gold == null || gold < reward.costGold) {
            Text(
                if (gold == null) "Cargando saldo…" else "Te faltan ${reward.costGold - gold} de oro. Completa misiones para ganar más.",
                style = type.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RewardDialog(onDismiss: () -> Unit, onSave: (Reward) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var cost by rememberSaveable { mutableStateOf("") }
    var iconKey by rememberSaveable { mutableStateOf(RewardIcon.Gift.key) }
    val price = cost.toIntOrNull()?.takeIf { it > 0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva recompensa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    cost, { cost = it.filter(Char::isDigit) },
                    label = { Text("Precio en oro") },
                    isError = cost.isNotEmpty() && price == null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Icono", style = MaterialTheme.typography.labelLarge)
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RewardIcon.entries.chunked(4).forEach { icons ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            icons.forEach { icon ->
                                val selected = icon.key == iconKey
                                Surface(
                                    modifier = Modifier.weight(1f)
                                        .heightIn(min = 56.dp)
                                        .selectable(selected, role = Role.RadioButton, onClick = { iconKey = icon.key }),
                                    shape = MaterialTheme.shapes.small,
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(icon.drawable),
                                            contentDescription = icon.label,
                                            modifier = Modifier.size(32.dp),
                                            tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
                enabled = title.isNotBlank() && price != null,
                modifier = Modifier.heightIn(min = 48.dp),
                onClick = { onSave(Reward(title = title.trim(), costGold = checkNotNull(price), emoji = iconKey)) },
            ) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancelar") } },
    )
}
