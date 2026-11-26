package com.osvaldo.questlife.usage

import android.app.Service
import android.content.Intent
import android.util.Log
import com.osvaldo.questlife.QuestLifeApp
import com.osvaldo.questlife.notifications.NotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GuardianService : Service() {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var checkJob: Job? = null

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NotificationHelper.GUARDIAN_NOTIFICATION_ID, NotificationHelper.guardianNotification(this))
        if (!GuardianMode.isEnabled(this)) {
            stopSelfResult(startId)
            return START_NOT_STICKY
        }
        if (checkJob?.isActive != true) {
            val app = application as QuestLifeApp
            checkJob = scope.launch {
                while (isActive) {
                    try {
                        UsageChecker.check(app)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w("GuardianService", "No se pudo revisar el uso de las misiones", e)
                    }
                    delay(60_000)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
