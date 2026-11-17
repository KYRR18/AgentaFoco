package com.osvaldo.questlife.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.osvaldo.questlife.usage.UsageCheckScheduler
import com.osvaldo.questlife.usage.openUsageAccessSettings

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val perms = rememberPermState()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Permisos", style = MaterialTheme.typography.titleMedium)
                Text("Acceso de uso: " + if (perms.usage) "concedido ✔" else "pendiente ✖")
                if (!perms.usage) OutlinedButton(onClick = { openUsageAccessSettings(context) }) { Text("Abrir ajustes de acceso") }
                Text("Notificaciones: " + if (perms.notif) "concedido ✔" else "pendiente ✖")
                if (!perms.notif) OutlinedButton(onClick = { perms.requestNotif() }) { Text("Permitir notificaciones") }
            }
        }
        Button(onClick = { UsageCheckScheduler.runNow(context) }, modifier = Modifier.fillMaxWidth()) {
            Text("Revisar uso ahora")
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Reglas del reino", style = MaterialTheme.typography.titleMedium)
                Text("• Cumple tu límite diario de una app y ganas XP y oro; tu racha sube.")
                Text("• Si lo superas, pierdes HP y la racha se rompe.")
                Text("• Las misiones de hábito se completan a mano con el botón Completar, una vez al día.")
                Text("• Cada nivel requiere 100 × nivel de XP.")
                Text("• Si tu HP llega a cero, el héroe cae: ¡cuida tu tiempo!")
            }
        }
    }
}
