package com.osvaldo.questlife.data

/** Reglas RPG puras (sin Android) para poder probarlas con JUnit. */
object RpgRules {
    fun xpForLevel(level: Int): Int = 100 * level

    fun streakBonus(streak: Int): Int = minOf(streak, 7) * 5

    data class CompleteResult(val player: PlayerStats, val newStreak: Int, val leveledUp: Boolean)
    data class FailResult(val player: PlayerStats, val defeated: Boolean, val hpLost: Int)

    fun applyRedeem(player: PlayerStats, costGold: Int): PlayerStats? =
        if (costGold in 0..player.gold) player.copy(gold = player.gold - costGold) else null

    /** newStreak = racha ya incrementada de la misión. */
    fun applyComplete(player: PlayerStats, xpReward: Int, newStreak: Int): CompleteResult {
        val gain = xpReward + streakBonus(newStreak)
        var level = player.level
        var xp = player.xp + gain
        var maxHp = player.maxHp
        var hp = player.hp
        var leveled = false
        while (xp >= xpForLevel(level)) {
            xp -= xpForLevel(level)
            level++
            maxHp += 10
            hp = maxHp
            leveled = true
        }
        return CompleteResult(
            player.copy(
                level = level, xp = xp, totalXp = player.totalXp + gain,
                hp = hp, maxHp = maxHp, gold = player.gold + xpReward / 5,
            ),
            newStreak, leveled,
        )
    }

    fun applyFail(player: PlayerStats, hpPenalty: Int): FailResult {
        val hp = player.hp - hpPenalty
        val hpLost = minOf(player.hp, hpPenalty).coerceAtLeast(0)
        if (hp > 0) return FailResult(player.copy(hp = hp), false, hpLost)
        // Derrota: HP a la mitad y pierde un nivel (mínimo 1).
        return FailResult(
            player.copy(hp = player.maxHp / 2, level = maxOf(1, player.level - 1), xp = 0),
            true,
            hpLost,
        )
    }
}
