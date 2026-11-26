package com.osvaldo.questlife.ui

import androidx.compose.ui.Modifier
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.osvaldo.questlife.ui.components.FocusPanel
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

private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

private fun notificationsGranted(context: Context): Boolean =
    hasNotificationPermission(context) && NotificationManagerCompat.from(context).areNotificationsEnabled()

internal fun openNotificationSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
    )
}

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
    DisposableEffect(owner, context, reader) {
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
        if (hasNotificationPermission(context)) {
            openNotificationSettings(context)
        } else {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
fun PermissionCards(state: PermState) {
    val context = LocalContext.current
    if (!state.usage) {
        PermCard(
            "Acceso de uso",
            "Permite medir el tiempo en tus apps para registrar tus límites diarios.",
            "Conceder acceso",
        ) { openUsageAccessSettings(context) }
    }
    if (!state.notif) {
        PermCard(
            "Activa las notificaciones",
            "Recibe avisos al acercarte a un límite o superarlo.",
            "Permitir",
        ) { state.requestNotif() }
    }
}

@Composable
private fun PermCard(title: String, text: String, button: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    FocusPanel {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, "Permiso pendiente", tint = colors.secondary)
            Text(title, color = colors.onSurface, style = type.titleMedium)
        }
        Text(text, color = colors.onSurface, style = type.bodyMedium)
        HorizontalDivider(color = colors.outlineVariant)
        Button(
            onClick = onClick,
            modifier = Modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
        ) { Text(button) }
    }
}
