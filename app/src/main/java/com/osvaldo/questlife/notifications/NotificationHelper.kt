package com.osvaldo.questlife.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationHelper {
    const val CHANNEL_WARNINGS = "quest_warnings"
    const val CHANNEL_RESULTS = "quest_results"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_WARNINGS, "Advertencias de misión", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Avisos cuando te acercas al límite de una app" }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_RESULTS, "Resultados de misión", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Misiones cumplidas y subidas de nivel" }
        )
    }

    fun notifyWarning(context: Context, questId: Long, appLabel: String, usedMin: Int, limitMin: Int) =
        post(context, (questId * 10 + 1).toInt(), CHANNEL_WARNINGS, android.R.drawable.ic_dialog_alert,
            "Cuidado, aventurero",
            "Cuidado, aventurero: llevas $usedMin de $limitMin min en $appLabel")

    fun notifyLimitExceeded(context: Context, questId: Long, appLabel: String, hpLost: Int) =
        post(context, (questId * 10 + 2).toInt(), CHANNEL_WARNINGS, android.R.drawable.ic_dialog_alert,
            "¡Límite superado!",
            "¡Límite superado! Pierdes $hpLost HP por $appLabel")

    fun notifyQuestComplete(context: Context, questId: Long, title: String, xp: Int) =
        post(context, (questId * 10 + 3).toInt(), CHANNEL_RESULTS, android.R.drawable.ic_dialog_info,
            "Misión cumplida",
            "Misión cumplida: $title +$xp XP")

    fun notifyLevelUp(context: Context, newLevel: Int) =
        post(context, 999_001, CHANNEL_RESULTS, android.R.drawable.ic_dialog_info,
            "¡Subiste de nivel!",
            "¡Has alcanzado el nivel $newLevel! La leyenda crece.")

    private fun post(context: Context, id: Int, channel: String, icon: Int, title: String, text: String) {
        val nmc = NotificationManagerCompat.from(context)
        if (!nmc.areNotificationsEnabled()) return
        createChannels(context)
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pi = launch?.let {
            PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(if (channel == CHANNEL_WARNINGS) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        try { nmc.notify(id, n) } catch (_: SecurityException) { }
    }
}
