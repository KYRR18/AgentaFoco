package com.osvaldo.questlife.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String,
    val targetPackage: String?,
    val targetAppLabel: String?,
    val dailyLimitMinutes: Int,
    val xpReward: Int,
    val hpPenalty: Int,
    val notificationsEnabled: Boolean,
    val active: Boolean,
    val streakDays: Int,
    val lastCompletedEpochDay: Long?,
    val lastFailedEpochDay: Long?,
)

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val level: Int,
    val xp: Int,
    val totalXp: Int,
    val hp: Int,
    val maxHp: Int,
    val gold: Int,
)

@Entity(tableName = "rewards")
data class RewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val costGold: Int,
    val emoji: String,
    val timesRedeemed: Int,
)

@Entity(tableName = "day_stats")
data class DayStatEntity(
    @PrimaryKey val epochDay: Long,
    val completed: Int = 0,
    val failed: Int = 0,
    val xpGained: Int = 0,
    val goldGained: Int = 0,
    val hpLost: Int = 0,
)

@Entity(tableName = "quest_usage", primaryKeys = ["epochDay", "questId"])
data class UsageEntity(
    val questId: Long,
    val epochDay: Long,
    val minutes: Int,
)

fun QuestEntity.toModel() = Quest(
    id, title, QuestType.valueOf(type), targetPackage, targetAppLabel, dailyLimitMinutes,
    xpReward, hpPenalty, notificationsEnabled, active, streakDays,
    lastCompletedEpochDay, lastFailedEpochDay,
)

fun Quest.toEntity() = QuestEntity(
    id, title, type.name, targetPackage, targetAppLabel, dailyLimitMinutes,
    xpReward, hpPenalty, notificationsEnabled, active, streakDays,
    lastCompletedEpochDay, lastFailedEpochDay,
)

fun PlayerEntity.toModel() = PlayerStats(name, level, xp, totalXp, hp, maxHp, gold)
fun PlayerStats.toEntity() = PlayerEntity(1, name, level, xp, totalXp, hp, maxHp, gold)

fun RewardEntity.toModel() = Reward(id, title, costGold, emoji, timesRedeemed)
fun Reward.toEntity() = RewardEntity(id, title, costGold, emoji, timesRedeemed)

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests ORDER BY id DESC")
    fun observeQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE active = 1 AND type = 'APP_LIMIT'")
    suspend fun activeAppLimit(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getById(id: Long): QuestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(quest: QuestEntity): Long

    @Update
    suspend fun update(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM player WHERE id = 1")
    fun observePlayer(): Flow<PlayerEntity?>

    @Query("SELECT * FROM player WHERE id = 1")
    suspend fun getPlayer(): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayer(player: PlayerEntity)

    @Query("SELECT * FROM rewards ORDER BY id")
    fun observeRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM rewards WHERE id = :id")
    suspend fun getReward(id: Long): RewardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReward(reward: RewardEntity): Long

    @Update
    suspend fun updateReward(reward: RewardEntity)

    @Query("DELETE FROM rewards WHERE id = :id")
    suspend fun deleteReward(id: Long)

    @Query("SELECT * FROM day_stats WHERE epochDay = :day")
    suspend fun getDayStat(day: Long): DayStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDayStat(stat: DayStatEntity)

    @Query("""
        WITH usage_totals AS (
            SELECT epochDay, SUM(minutes) AS minutesUsed FROM quest_usage
            WHERE epochDay BETWEEN :firstDay AND :lastDay
            GROUP BY epochDay
        ), recorded_days AS (
            SELECT epochDay FROM day_stats WHERE epochDay BETWEEN :firstDay AND :lastDay
            UNION
            SELECT epochDay FROM usage_totals
        )
        SELECT recorded_days.epochDay,
            COALESCE(completed, 0) AS completed,
            COALESCE(failed, 0) AS failed,
            COALESCE(xpGained, 0) AS xpGained,
            COALESCE(goldGained, 0) AS goldGained,
            COALESCE(hpLost, 0) AS hpLost,
            COALESCE(minutesUsed, 0) AS minutesUsed
        FROM recorded_days
        LEFT JOIN day_stats USING (epochDay)
        LEFT JOIN usage_totals USING (epochDay)
    """)
    fun observeDayStats(firstDay: Long, lastDay: Long): Flow<List<DayStat>>

    @Query("""
        INSERT OR REPLACE INTO quest_usage (questId, epochDay, minutes)
        SELECT id, :epochDay, :minutes FROM quests WHERE id = :questId AND type = 'APP_LIMIT'
    """)
    suspend fun recordUsage(questId: Long, epochDay: Long, minutes: Int)

    @Query("SELECT * FROM quest_usage WHERE epochDay = :day")
    fun observeUsage(day: Long): Flow<List<UsageEntity>>
}

@Database(
    entities = [
        QuestEntity::class, PlayerEntity::class, RewardEntity::class,
        DayStatEntity::class, UsageEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class QuestDatabase : RoomDatabase() {
    abstract fun dao(): QuestDao

    companion object {
        @Volatile private var instance: QuestDatabase? = null

        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS rewards (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL,
                        costGold INTEGER NOT NULL, emoji TEXT NOT NULL, timesRedeemed INTEGER NOT NULL
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS day_stats (
                        epochDay INTEGER NOT NULL PRIMARY KEY, completed INTEGER NOT NULL,
                        failed INTEGER NOT NULL, xpGained INTEGER NOT NULL,
                        goldGained INTEGER NOT NULL, hpLost INTEGER NOT NULL
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS quest_usage (
                        questId INTEGER NOT NULL, epochDay INTEGER NOT NULL, minutes INTEGER NOT NULL,
                        PRIMARY KEY (epochDay, questId)
                    )
                """)
                seedRewards(db)
            }
        }

        private val seedOnCreate = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) = seedRewards(db)
        }

        private fun seedRewards(db: SupportSQLiteDatabase) {
            db.execSQL("""
                INSERT INTO rewards (title, costGold, emoji, timesRedeemed) VALUES
                    ('30 min de videojuegos', 50, 'controller', 0),
                    ('Ver un episodio', 80, 'tv', 0),
                    ('Postre favorito', 120, 'cake', 0)
            """)
        }

        fun get(context: Context): QuestDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, QuestDatabase::class.java, "questlife.db",
            ).addMigrations(MIGRATION_1_2)
                .addCallback(seedOnCreate)
                .build().also { instance = it }
        }
    }
}
