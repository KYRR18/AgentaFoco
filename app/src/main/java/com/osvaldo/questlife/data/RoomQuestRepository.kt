package com.osvaldo.questlife.data

import androidx.room.withTransaction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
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

    override suspend fun renamePlayer(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed.length > 24) return
        db.withTransaction {
            val player = dao.getPlayer()?.toModel() ?: PlayerStats()
            dao.savePlayer(player.copy(name = trimmed).toEntity())
        }
    }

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
        val stat = dao.getDayStat(day) ?: DayStatEntity(day)
        dao.saveDayStat(stat.copy(
            completed = stat.completed + 1,
            xpGained = stat.xpGained + (result.player.totalXp - player.totalXp),
            goldGained = stat.goldGained + (result.player.gold - player.gold),
        ))
    }

    override suspend fun failQuest(id: Long) = db.withTransaction {
        val quest = dao.getById(id)?.toModel() ?: return@withTransaction
        val day = today()
        if (quest.lastFailedEpochDay == day) return@withTransaction
        val player = dao.getPlayer()?.toModel() ?: PlayerStats()
        val result = RpgRules.applyFail(player, quest.hpPenalty)
        dao.savePlayer(result.player.toEntity())
        dao.update(quest.copy(streakDays = 0, lastFailedEpochDay = day).toEntity())
        val stat = dao.getDayStat(day) ?: DayStatEntity(day)
        dao.saveDayStat(stat.copy(failed = stat.failed + 1, hpLost = stat.hpLost + result.hpLost))
    }

    override fun observeRewards(): Flow<List<Reward>> =
        dao.observeRewards().map { rewards -> rewards.map { it.toModel() } }

    override suspend fun upsertReward(reward: Reward): Long = db.withTransaction {
        val stored = dao.getReward(reward.id)
        val updated = reward.copy(timesRedeemed = stored?.timesRedeemed ?: reward.timesRedeemed)
        dao.saveReward(updated.toEntity())
    }

    override suspend fun deleteReward(id: Long) = dao.deleteReward(id)

    override suspend fun redeemReward(id: Long): Boolean = db.withTransaction {
        val reward = dao.getReward(id) ?: return@withTransaction false
        val player = dao.getPlayer()?.toModel() ?: PlayerStats()
        val updated = RpgRules.applyRedeem(player, reward.costGold) ?: return@withTransaction false
        dao.savePlayer(updated.toEntity())
        dao.updateReward(reward.copy(timesRedeemed = reward.timesRedeemed + 1))
        true
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeWeeklyStats(): Flow<List<DayStat>> = observeDay().flatMapLatest { day ->
        dao.observeDayStats(day - WeeklyStats.DAYS + 1, day).map { WeeklyStats.fill(day, it) }
    }

    override suspend fun recordUsage(questId: Long, epochDay: Long, minutes: Int) =
        dao.recordUsage(questId, epochDay, minutes)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeTodayUsage(): Flow<Map<Long, Int>> = observeDay().flatMapLatest { day ->
        dao.observeUsage(day).map { usage -> usage.associate { it.questId to it.minutes } }
    }

    private fun observeDay(): Flow<Long> = flow {
        while (true) {
            emit(today())
            // Check at the next wall-clock minute so observers roll over at local midnight.
            delay(60_000L - Math.floorMod(System.currentTimeMillis(), 60_000L))
        }
    }.distinctUntilChanged()
}
