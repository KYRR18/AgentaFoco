package com.osvaldo.questlife.usage

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.osvaldo.questlife.QuestLifeApp
import com.osvaldo.questlife.data.Quest
import com.osvaldo.questlife.notifications.NotificationHelper
import java.time.LocalDate
import java.time.LocalTime

class UsageCheckWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? QuestLifeApp ?: applicationContext.applicationContext as QuestLifeApp
        val repo = app.repository
        val reader = app.usageReader
        if (!reader.hasPermission()) return Result.success()

        val prefs = applicationContext.getSharedPreferences("usage_alerts", Context.MODE_PRIVATE)
        val today = LocalDate.now().toEpochDay()
        val endOfDay = UsageMath.isEndOfDay(LocalTime.now().hour)
        val quests = repo.getActiveAppLimitQuests()
        var needFast = false

        for (q in quests) {
            val pkg = q.targetPackage ?: continue
            val limit = q.dailyLimitMinutes
            val label = q.targetAppLabel ?: q.title
            val used = reader.minutesUsedToday(pkg)
            val level = UsageMath.alertLevel(used, limit)
            val k80 = "${q.id}_${today}_80"
            val k100 = "${q.id}_${today}_100"
            val kDone = "${q.id}_${today}_done"
            val alreadyFailed = q.lastFailedEpochDay == today || prefs.getBoolean(k100, false)

            if (level == AlertLevel.EXCEEDED) {
                if (!prefs.getBoolean(k100, false)) {
                    repo.failQuest(q.id)
                    prefs.edit().putBoolean(k100, true).putBoolean(k80, true).apply()
                    if (q.notificationsEnabled) NotificationHelper.notifyLimitExceeded(applicationContext, q.id, label, q.hpPenalty)
                }
            } else if (level == AlertLevel.WARNING) {
                needFast = true
                if (!prefs.getBoolean(k80, false)) {
                    prefs.edit().putBoolean(k80, true).apply()
                    if (q.notificationsEnabled) NotificationHelper.notifyWarning(applicationContext, q.id, label, used, limit)
                }
            }

            if (endOfDay && !alreadyFailed && level != AlertLevel.EXCEEDED && !prefs.getBoolean(kDone, false)) {
                complete(repo, q, prefs, kDone)
            }
        }

        if (needFast) UsageCheckScheduler.scheduleFast(applicationContext)
        return Result.success()
    }

    private suspend fun complete(
        repo: com.osvaldo.questlife.data.QuestRepository,
        q: Quest,
        prefs: android.content.SharedPreferences,
        key: String,
    ) {
        repo.completeQuest(q.id)
        prefs.edit().putBoolean(key, true).apply()
        if (q.notificationsEnabled) NotificationHelper.notifyQuestComplete(applicationContext, q.id, q.title, q.xpReward)
    }
}
