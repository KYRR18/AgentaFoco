package com.osvaldo.questlife.data

import kotlinx.coroutines.flow.Flow

/** Tipo de misión. APP_LIMIT = límite diario de uso de una app; HABIT = tarea manual (ej. "leer 30 min sin celular"). */
enum class QuestType { APP_LIMIT, HABIT }

data class Quest(
    val id: Long = 0,
    val title: String,
    val type: QuestType,
    val targetPackage: String? = null,     // solo APP_LIMIT
    val targetAppLabel: String? = null,
    val dailyLimitMinutes: Int = 0,         // solo APP_LIMIT
    val xpReward: Int = 50,
    val hpPenalty: Int = 10,
    val notificationsEnabled: Boolean = true,
    val active: Boolean = true,
    val streakDays: Int = 0,
    val lastCompletedEpochDay: Long? = null,
    val lastFailedEpochDay: Long? = null,
)

data class PlayerStats(
    val name: String = "Aventurero",
    val level: Int = 1,
    val xp: Int = 0,           // xp dentro del nivel actual
    val totalXp: Int = 0,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val gold: Int = 0,
)

/** Contrato compartido. Implementación en data/ (agente core). */
interface QuestRepository {
    fun observeQuests(): Flow<List<Quest>>
    fun observePlayer(): Flow<PlayerStats>
    suspend fun getActiveAppLimitQuests(): List<Quest>
    suspend fun upsertQuest(quest: Quest): Long
    suspend fun deleteQuest(id: Long)
    /** Marca misión cumplida hoy: suma XP/oro, sube racha, sube nivel si aplica. Idempotente por día. */
    suspend fun completeQuest(id: Long)
    /** Marca misión fallada hoy (límite excedido): resta HP, rompe racha. Idempotente por día. */
    suspend fun failQuest(id: Long)
}

/** Lectura de uso por app. Implementación en usage/ (agente usage). */
interface UsageReader {
    fun hasPermission(): Boolean
    /** Minutos de uso en primer plano hoy (desde medianoche local) del paquete. */
    fun minutesUsedToday(packageName: String): Int
    /** Apps lanzables instaladas: (packageName, label). */
    fun launchableApps(): List<Pair<String, String>>
}
