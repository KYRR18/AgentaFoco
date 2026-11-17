package com.osvaldo.questlife.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.osvaldo.questlife.QuestLifeApp
import com.osvaldo.questlife.data.QuestRepository
import com.osvaldo.questlife.data.UsageReader
import com.osvaldo.questlife.usage.openUsageAccessSettings

@Composable
fun repo(): QuestRepository =
    (LocalContext.current.applicationContext as QuestLifeApp).repository

@Composable
fun usageReader(): UsageReader =
    (LocalContext.current.applicationContext as QuestLifeApp).usageReader

fun notificationsGranted(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

class PermState(val usage: Boolean, val notif: Boolean, val requestNotif: () -> Unit)

/** Re-evalúa permisos en cada ON_RESUME. */
@Composable
fun rememberPermState(): PermState {
    val context = LocalContext.current
    val reader = usageReader()
    var usage by remember { mutableStateOf(reader.hasPermission()) }
    var notif by remember { mutableStateOf(notificationsGranted(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notif = notificationsGranted(context)
    }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                usage = reader.hasPermission()
                notif = notificationsGranted(context)
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    return PermState(usage, notif) {
        if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
fun PermissionCards(state: PermState) {
    val context = LocalContext.current
    if (!state.usage) {
        PermCard(
            "Acceso de uso requerido",
            "Sin este permiso no puedo medir el tiempo en tus apps y las misiones no avanzan.",
            "Conceder acceso",
        ) { openUsageAccessSettings(context) }
    }
    if (!state.notif) {
        PermCard(
            "Activa las notificaciones",
            "Te avisaré cuando te acerques o superes un límite.",
            "Permitir",
        ) { state.requestNotif() }
    }
}

@Composable
private fun PermCard(title: String, text: String, button: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Button(onClick = onClick) { Text(button) }
            }
        }
    }
}
