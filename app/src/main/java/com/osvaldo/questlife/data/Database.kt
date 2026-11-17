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
}

@Database(entities = [QuestEntity::class, PlayerEntity::class], version = 1, exportSchema = false)
abstract class QuestDatabase : RoomDatabase() {
    abstract fun dao(): QuestDao

    companion object {
        @Volatile private var instance: QuestDatabase? = null

        fun get(context: Context): QuestDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, QuestDatabase::class.java, "questlife.db",
            ).build().also { instance = it }
        }
    }
}
