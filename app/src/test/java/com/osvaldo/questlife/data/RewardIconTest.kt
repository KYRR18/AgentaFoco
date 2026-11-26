package com.osvaldo.questlife.data

import com.osvaldo.questlife.ui.RewardIcon
import org.junit.Assert.assertEquals
import org.junit.Test

class RewardIconTest {
    @Test
    fun newRewardsDefaultToGiftIconKey() {
        assertEquals("gift", Reward(title = "Descanso", costGold = 10).emoji)
    }

    @Test
    fun legacyRewardsKeepTheirIcon() {
        assertEquals(RewardIcon.Controller, RewardIcon.fromKey("\uD83C\uDFAE"))
        assertEquals(RewardIcon.Tv, RewardIcon.fromKey("\uD83D\uDCFA"))
        assertEquals(RewardIcon.Cake, RewardIcon.fromKey("\uD83C\uDF70"))
        assertEquals(RewardIcon.Gift, RewardIcon.fromKey("\uD83C\uDF81"))
    }

    @Test
    fun everyPickerKeyResolvesToItsIcon() {
        RewardIcon.entries.forEach { assertEquals(it, RewardIcon.fromKey(it.key)) }
        assertEquals(8, RewardIcon.entries.map { it.key }.toSet().size)
        assertEquals(8, RewardIcon.entries.map { it.drawable }.toSet().size)
    }

    @Test
    fun unknownOrEmptyValuesUseGift() {
        listOf("", "unknown", "\uD83D\uDE80").forEach {
            assertEquals(RewardIcon.Gift, RewardIcon.fromKey(it))
        }
    }
}
