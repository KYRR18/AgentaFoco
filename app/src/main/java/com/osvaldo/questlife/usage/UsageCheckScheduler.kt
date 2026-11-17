package com.osvaldo.questlife.usage

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object UsageCheckScheduler {
    const val PERIODIC = "usage_check_periodic"
    const val FAST = "usage_fast_check"
    const val NOW = "usage_check_now"

    fun schedule(context: Context) {
        val req = PeriodicWorkRequestBuilder<UsageCheckWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun runNow(context: Context) {
        WorkManager.getInstance(context)
            .enqueueUniqueWork(NOW, ExistingWorkPolicy.REPLACE, OneTimeWorkRequestBuilder<UsageCheckWorker>().build())
    }

    internal fun scheduleFast(context: Context, delayMinutes: Long = 5) {
        val req = OneTimeWorkRequestBuilder<UsageCheckWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniqueWork(FAST, ExistingWorkPolicy.REPLACE, req)
    }
}
