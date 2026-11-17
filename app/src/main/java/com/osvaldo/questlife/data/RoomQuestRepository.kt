package com.osvaldo.questlife.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class RoomQuestRepository(
    private val db: QuestDatabase,
    private val today: () -> Long = { LocalDate.now().toEpochDay() },
) : QuestRepository {
    private val dao = db.dao()

    override fun observeQuests(): Flow<List<Quest>> =
        dao.observeQuests().map { list -> list.map { it.toModel() } }

    override fun observePlayer(): Flow<PlayerStats> =
        dao.observePlayer().map { it?.toModel() ?: PlayerStats() }

    override suspend fun getActiveAppLimitQuests(): List<Quest> =
        dao.activeAppLimit().map { it.toModel() }

    override suspend fun upsertQuest(quest: Quest): Long = dao.upsert(quest.toEntity())

    override suspend fun deleteQuest(id: Long) = dao.delete(id)

    override suspend fun completeQuest(id: Long) = db.withTransaction {
        val quest = dao.getById(id)?.toModel() ?: return@withTransaction
        val day = today()
        if (quest.lastCompletedEpochDay == day) return@withTransaction
        val streak = if (quest.lastCompletedEpochDay == day - 1) quest.streakDays + 1 else 1
        val player = dao.getPlayer()?.toModel() ?: PlayerStats()
        val result = RpgRules.applyComplete(player, quest.xpReward, streak)
        dao.savePlayer(result.player.toEntity())
        dao.update(quest.copy(streakDays = streak, lastCompletedEpochDay = day).toEntity())
    }

    override suspend fun failQuest(id: Long) = db.withTransaction {
        val quest = dao.getById(id)?.toModel() ?: return@withTransaction
        val day = today()
        if (quest.lastFailedEpochDay == day) return@withTransaction
        val player = dao.getPlayer()?.toModel() ?: PlayerStats()
        val result = RpgRules.applyFail(player, quest.hpPenalty)
        dao.savePlayer(result.player.toEntity())
        dao.update(quest.copy(streakDays = 0, lastFailedEpochDay = day).toEntity())
    }
}
