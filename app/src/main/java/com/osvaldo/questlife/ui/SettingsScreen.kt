package com.osvaldo.questlife.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.osvaldo.questlife.ui.components.FocusPageHeading
import com.osvaldo.questlife.ui.components.FocusPanel
import com.osvaldo.questlife.usage.GuardianMode
import com.osvaldo.questlife.usage.UsageCheckScheduler
import com.osvaldo.questlife.usage.openUsageAccessSettings

@Composable
fun SettingsScreen() {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val context = LocalContext.current
    val perms = rememberPermState()
    var guardian by remember(context) { mutableStateOf(GuardianMode.isEnabled(context)) }
    LifecycleResumeEffect(context) {
        guardian = GuardianMode.isEnabled(context)
        onPauseOrDispose {}
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { FocusPageHeading("Ajustes") }
        item {
            FocusPanel {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(guardian, role = Role.Switch, onValueChange = { enabled ->
                        GuardianMode.setEnabled(context, enabled)
                        guardian = GuardianMode.isEnabled(context)
                    }).padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Shield, "Protección de límites", tint = colors.secondary)
                    Text(
                        "Modo guardián",
                        Modifier.weight(1f),
                        color = colors.onSurface,
                        style = type.titleMedium,
                    )
                    Switch(checked = guardian, onCheckedChange = null)
                }
                Text("Revisa tus límites con mayor frecuencia mientras el modo esté activo.", style = type.bodyMedium)
                if (!perms.usage) {
                    Text("Necesita acceso de uso para medir el tiempo en tus apps.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            FocusPanel {
                Text(
                    "Permisos",
                    Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = type.titleMedium,
                )
                PermissionStatus("Acceso de uso", perms.usage, Icons.Filled.PhoneAndroid)
                if (!perms.usage) {
                    OutlinedButton(onClick = { openUsageAccessSettings(context) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Conceder acceso") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PermissionStatus("Notificaciones", perms.notif, Icons.Filled.Notifications)
                if (!perms.notif) {
                    OutlinedButton(onClick = perms.requestNotif, modifier = Modifier.heightIn(min = 48.dp)) { Text("Permitir notificaciones") }
                    TextButton(onClick = { openNotificationSettings(context) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Abrir ajustes de notificaciones") }
                }
            }
        }
        item {
            Button(
                onClick = { UsageCheckScheduler.runNow(context) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                enabled = perms.usage,
                colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
            ) {
                Text("Revisar uso ahora")
            }
        }
        item {
            FocusPanel {
                Text(
                    "Reglas del reino",
                    Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = type.titleMedium,
                )
                HorizontalDivider(color = colors.outlineVariant)
                Text("Cumple tus misiones para ganar XP y oro y aumentar tu racha.")
                Text("Si superas un límite diario, pierdes HP y se rompe la racha de esa misión.")
                Text("Marca los hábitos como completados una vez al día.")
                Text("Cada nivel requiere 100 × nivel de XP. Si la vida llega a cero, pierdes un nivel.")
            }
        }
    }
}

@Composable
private fun PermissionStatus(title: String, granted: Boolean, icon: ImageVector) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, title, tint = MaterialTheme.colorScheme.secondary)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                if (granted) "Concedido" else "Pendiente",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
