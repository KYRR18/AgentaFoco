package com.osvaldo.questlife.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RpgRulesTest {
    @Test fun redeemAllowsExactBalance() {
        val player = PlayerStats(gold = 50)
        assertEquals(player.copy(gold = 0), RpgRules.applyRedeem(player, 50))
    }

    @Test fun redeemRejectsInsufficientGoldAndNegativeCosts() {
        val player = PlayerStats(gold = 49)
        assertEquals(null, RpgRules.applyRedeem(player, 50))
        assertEquals(null, RpgRules.applyRedeem(player, -1))
    }
    @Test fun xpForLevel() {
        assertEquals(100, RpgRules.xpForLevel(1))
        assertEquals(500, RpgRules.xpForLevel(5))
    }

    @Test fun streakBonusCapped() {
        assertEquals(5, RpgRules.streakBonus(1))
        assertEquals(35, RpgRules.streakBonus(7))
        assertEquals(35, RpgRules.streakBonus(20))
    }

    @Test fun completeAddsXpAndGold() {
        val r = RpgRules.applyComplete(PlayerStats(), 50, 1)
        assertEquals(55, r.player.xp)
        assertEquals(55, r.player.totalXp)
        assertEquals(10, r.player.gold)
        assertFalse(r.leveledUp)
    }

    @Test fun levelUpCarriesOverAndRefills() {
        val p = PlayerStats(xp = 90, hp = 40)
        val r = RpgRules.applyComplete(p, 50, 1) // +55 => 145
        assertTrue(r.leveledUp)
        assertEquals(2, r.player.level)
        assertEquals(45, r.player.xp)
        assertEquals(110, r.player.maxHp)
        assertEquals(110, r.player.hp)
    }

    @Test fun failSubtractsHp() {
        val r = RpgRules.applyFail(PlayerStats(), 10)
        assertEquals(90, r.player.hp)
        assertFalse(r.defeated)
    }

    @Test fun defeatResetsHpAndLosesLevel() {
        val r = RpgRules.applyFail(PlayerStats(level = 3, hp = 5), 10)
        assertTrue(r.defeated)
        assertEquals(50, r.player.hp)
        assertEquals(2, r.player.level)
    }

    @Test fun defeatNeverBelowLevelOne() {
        val r = RpgRules.applyFail(PlayerStats(level = 1, hp = 5), 10)
        assertEquals(1, r.player.level)
    }

    @Test fun defeatCountsHpLostBeforeRecovery() {
        val result = RpgRules.applyFail(PlayerStats(hp = 5), hpPenalty = 10)
        assertEquals(5, result.hpLost)
        assertEquals(50, result.player.hp)
    }
}
