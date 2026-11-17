package com.osvaldo.questlife

import android.app.Application
import com.osvaldo.questlife.data.QuestDatabase
import com.osvaldo.questlife.data.QuestRepository
import com.osvaldo.questlife.data.RoomQuestRepository
import com.osvaldo.questlife.data.UsageReader
import com.osvaldo.questlife.notifications.NotificationHelper
import com.osvaldo.questlife.usage.AndroidUsageReader
import com.osvaldo.questlife.usage.UsageCheckScheduler

class QuestLifeApp : Application() {
    lateinit var repository: QuestRepository
        private set
    lateinit var usageReader: UsageReader
        private set

    override fun onCreate() {
        super.onCreate()
        repository = RoomQuestRepository(QuestDatabase.get(this))
        usageReader = AndroidUsageReader(this)
        ServiceLocator.app = this
        NotificationHelper.createChannels(this)
        UsageCheckScheduler.schedule(this)
    }
}

/** Acceso simple a dependencias desde cualquier parte (Workers, ViewModels). */
object ServiceLocator {
    lateinit var app: QuestLifeApp
    val repository: QuestRepository get() = app.repository
    val usageReader: UsageReader get() = app.usageReader
}
