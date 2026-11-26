package com.osvaldo.questlife.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WeeklyStatsTest {
    @Test fun fillsExactlySevenOrderedDaysIncludingUsageOnlyDays() {
        val first = DayStat(epochDay = 94, completed = 2, xpGained = 115, goldGained = 20)
        val usageOnly = DayStat(epochDay = 97, minutesUsed = 35)
        val today = DayStat(epochDay = 100, failed = 1, hpLost = 10, minutesUsed = 60)

        val result = WeeklyStats.fill(
            today = 100,
            recorded = listOf(today, DayStat(93, completed = 1), usageOnly, first, DayStat(101)),
        )

        assertEquals(
            listOf(first, DayStat(95), DayStat(96), usageOnly, DayStat(98), DayStat(99), today),
            result,
        )
    }
}
