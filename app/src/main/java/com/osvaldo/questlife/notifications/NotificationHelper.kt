package com.osvaldo.questlife.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.osvaldo.questlife.MainActivity

object NotificationHelper {
    const val CHANNEL_WARNINGS = "quest_warnings"
    const val CHANNEL_RESULTS = "quest_results"
    private const val CHANNEL_GUARDIAN = "quest_guardian"
    internal const val GUARDIAN_NOTIFICATION_ID = 999_002

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_WARNINGS, "Advertencias de misión", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Avisos cuando te acercas al límite de una app" }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_RESULTS, "Resultados de misión", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Misiones cumplidas y subidas de nivel" }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_GUARDIAN, "Modo guardián", NotificationManager.IMPORTANCE_LOW)
                .apply { description = "Vigilancia de los límites de tus misiones" }
        )
    }

    internal fun guardianNotification(context: Context) =
        NotificationCompat.Builder(context, CHANNEL_GUARDIAN)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle("Agenda Foco vigila tus misiones")
            .setContentText("El guardián te avisará cuando te acerques a tus límites.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setContentIntent(mainActivityIntent(context))
            .build()

    fun notifyWarning(context: Context, questId: Long, appLabel: String, usedMin: Int, limitMin: Int) =
        post(context, (questId * 10 + 1).toInt(), CHANNEL_WARNINGS, android.R.drawable.ic_dialog_alert,
            "Cuidado, aventurero",
            "Llevas $usedMin de $limitMin min en $appLabel. ¡Protege tus HP!")

    fun notifyLimitExceeded(context: Context, questId: Long, appLabel: String, hpLost: Int) =
        post(context, (questId * 10 + 2).toInt(), CHANNEL_WARNINGS, android.R.drawable.ic_dialog_alert,
            "Misión fallida",
            "Alcanzaste el límite de $appLabel y perdiste $hpLost HP.")

    fun notifyQuestComplete(context: Context, questId: Long, title: String, xp: Int) =
        post(context, (questId * 10 + 3).toInt(), CHANNEL_RESULTS, android.R.drawable.ic_dialog_info,
            "Misión cumplida",
            "$title te otorgó $xp XP.")

    fun notifyLevelUp(context: Context, newLevel: Int) =
        post(context, 999_001, CHANNEL_RESULTS, android.R.drawable.ic_dialog_info,
            "¡Subiste de nivel!",
            "¡Has alcanzado el nivel $newLevel! La leyenda crece.")

    private fun post(context: Context, id: Int, channel: String, icon: Int, title: String, text: String) {
        val nmc = NotificationManagerCompat.from(context)
        if (!nmc.areNotificationsEnabled()) return
        createChannels(context)
        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(if (channel == CHANNEL_WARNINGS) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(mainActivityIntent(context))
            .build()
        try { nmc.notify(id, n) } catch (_: SecurityException) { }
    }

    private fun mainActivityIntent(context: Context): PendingIntent {
        val intent = Intent.makeMainActivity(ComponentName(context, MainActivity::class.java))
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }
}
