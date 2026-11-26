package com.osvaldo.questlife.usage

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.osvaldo.questlife.QuestLifeApp

class UsageCheckWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        if (UsageChecker.check(applicationContext as QuestLifeApp)) {
            UsageCheckScheduler.scheduleFast(applicationContext)
        }
        return Result.success()
    }
}
