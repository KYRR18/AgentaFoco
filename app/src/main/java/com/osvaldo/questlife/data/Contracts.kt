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

    /** Cambia el nombre del jugador (trim, no vacío, máx. 24 caracteres; si no es válido no hace nada). */
    suspend fun renamePlayer(name: String)

    // --- Tienda de recompensas (gastar oro) ---
    fun observeRewards(): Flow<List<Reward>>
    suspend fun upsertReward(reward: Reward): Long
    suspend fun deleteReward(id: Long)
    /** Canjea una recompensa: resta su coste en oro. Devuelve false si no hay oro suficiente o no existe. */
    suspend fun redeemReward(id: Long): Boolean

    // --- Estadísticas ---
    /** Últimos 7 días (de más antiguo a hoy, incluye días sin actividad con ceros). */
    fun observeWeeklyStats(): Flow<List<DayStat>>
    /** Guarda los minutos de uso de hoy de una misión APP_LIMIT (sobrescribe el valor del día). */
    suspend fun recordUsage(questId: Long, epochDay: Long, minutes: Int)
    /** Minutos registrados hoy por misión APP_LIMIT: questId -> minutos. */
    fun observeTodayUsage(): Flow<Map<Long, Int>>
}

data class Reward(
    val id: Long = 0,
    val title: String,           // ej. "30 min de videojuegos"
    val costGold: Int,
    val emoji: String = "gift", // Icon key; column name retained for existing databases.
    val timesRedeemed: Int = 0,
)

/** Resumen de un día. xpGained/goldGained suman misiones cumplidas; hpLost suma penalizaciones. */
data class DayStat(
    val epochDay: Long,
    val completed: Int = 0,
    val failed: Int = 0,
    val xpGained: Int = 0,
    val goldGained: Int = 0,
    val hpLost: Int = 0,
    val minutesUsed: Int = 0,    // suma de minutos de todas las misiones APP_LIMIT ese día
)

/** Lectura de uso por app. Implementación en usage/ (agente usage). */
interface UsageReader {
    fun hasPermission(): Boolean
    /** Minutos de uso en primer plano hoy (desde medianoche local) del paquete. */
    fun minutesUsedToday(packageName: String): Int
    /** Apps lanzables instaladas: (packageName, label). */
    fun launchableApps(): List<Pair<String, String>>
}
