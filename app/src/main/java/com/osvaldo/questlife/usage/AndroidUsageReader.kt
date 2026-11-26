package com.osvaldo.questlife.usage

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.osvaldo.questlife.data.UsageReader
import java.time.LocalDate
import java.time.ZoneId

class AndroidUsageReader(private val context: Context) : UsageReader {

    override fun hasPermission(): Boolean {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            ops.checkOpRawNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName, null)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Required on API 29–35; its replacement is only available from API 36.
            @Suppress("DEPRECATION")
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override fun minutesUsedToday(packageName: String): Int {
        if (!hasPermission()) return 0
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val events = try { usm.queryEvents(start, now) } catch (e: Exception) { return 0 }
        val ev = UsageEvents.Event()
        var total = 0L
        var resumedAt = -1L
        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            if (ev.packageName != packageName) continue
            when (ev.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> if (resumedAt < 0) resumedAt = ev.timeStamp
                UsageEvents.Event.ACTIVITY_PAUSED, UsageEvents.Event.ACTIVITY_STOPPED -> if (resumedAt >= 0) {
                    total += (ev.timeStamp - resumedAt).coerceAtLeast(0)
                    resumedAt = -1L
                }
            }
        }
        if (resumedAt >= 0) total += (now - resumedAt).coerceAtLeast(0)
        return (total / 60_000L).toInt()
    }

    override fun launchableApps(): List<Pair<String, String>> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .filter { it.first != context.packageName }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
    }

    companion object {
        fun openUsageAccessSettings(context: Context) {
            context.startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

fun openUsageAccessSettings(context: Context) = AndroidUsageReader.openUsageAccessSettings(context)
