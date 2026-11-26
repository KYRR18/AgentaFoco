package com.osvaldo.questlife.usage

import android.content.Context
import com.osvaldo.questlife.QuestLifeApp
import com.osvaldo.questlife.notifications.NotificationHelper
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime

internal object UsageChecker {
    // Both callers share the same alert preferences and quest results.
    private val checkMutex = Mutex()

    /** Returns whether any quest is close to its limit. */
    suspend fun check(app: QuestLifeApp): Boolean = checkMutex.withLock {
        val repository = app.repository
        val reader = app.usageReader
        if (!reader.hasPermission()) return@withLock false

        val prefs = app.getSharedPreferences("usage_alerts", Context.MODE_PRIVATE)
        val now = LocalDateTime.now()
        val todayEpochDay = now.toLocalDate().toEpochDay()
        var needFast = false

        for (quest in repository.getActiveAppLimitQuests()) {
            val targetPackage = quest.targetPackage
            val usedMinutes = targetPackage?.let(reader::minutesUsedToday) ?: 0
            repository.recordUsage(quest.id, todayEpochDay, usedMinutes)
            if (targetPackage == null) continue

            val limit = quest.dailyLimitMinutes
            val label = quest.targetAppLabel ?: quest.title
            val level = UsageMath.alertLevel(usedMinutes, limit)
            val warningKey = "${quest.id}_${todayEpochDay}_80"
            val exceededKey = "${quest.id}_${todayEpochDay}_100"
            val completedKey = "${quest.id}_${todayEpochDay}_done"
            val exceededAlertSent = prefs.getBoolean(exceededKey, false)
            val alreadyFailed = quest.lastFailedEpochDay == todayEpochDay || exceededAlertSent
            val alreadyCompleted = prefs.getBoolean(completedKey, false)

            when (level) {
                AlertLevel.EXCEEDED -> if (!exceededAlertSent) {
                    repository.failQuest(quest.id)
                    prefs.edit().putBoolean(exceededKey, true).putBoolean(warningKey, true).apply()
                    if (quest.notificationsEnabled) {
                        NotificationHelper.notifyLimitExceeded(app, quest.id, label, quest.hpPenalty)
                    }
                }
                AlertLevel.WARNING -> {
                    needFast = true
                    if (!prefs.getBoolean(warningKey, false)) {
                        prefs.edit().putBoolean(warningKey, true).apply()
                        if (quest.notificationsEnabled) {
                            NotificationHelper.notifyWarning(app, quest.id, label, usedMinutes, limit)
                        }
                    }
                }
                AlertLevel.NONE -> Unit
            }

            if (UsageMath.canCompleteToday(now.hour, level, alreadyFailed, alreadyCompleted)) {
                repository.completeQuest(quest.id)
                prefs.edit().putBoolean(completedKey, true).apply()
                if (quest.notificationsEnabled) {
                    NotificationHelper.notifyQuestComplete(app, quest.id, quest.title, quest.xpReward)
                }
            }
        }
        needFast
    }
}
