package com.osvaldo.questlife.usage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageMathTest {
    @Test fun percentBasic() {
        assertEquals(50, UsageMath.percent(30, 60))
        assertEquals(150, UsageMath.percent(90, 60))
    }
    @Test fun percentZeroLimit() {
        assertEquals(0, UsageMath.percent(0, 0))
        assertEquals(100, UsageMath.percent(5, 0))
    }
    @Test fun levels() {
        assertEquals(AlertLevel.NONE, UsageMath.alertLevel(47, 60))
        assertEquals(AlertLevel.WARNING, UsageMath.alertLevel(48, 60))
        assertEquals(AlertLevel.WARNING, UsageMath.alertLevel(59, 60))
        assertEquals(AlertLevel.EXCEEDED, UsageMath.alertLevel(60, 60))
    }
    @Test fun fastCheck() {
        assertTrue(UsageMath.needsFastCheck(50, 60))
        assertFalse(UsageMath.needsFastCheck(10, 60))
        assertFalse(UsageMath.needsFastCheck(60, 60))
    }
    @Test fun endOfDay() {
        assertFalse(UsageMath.isEndOfDay(22))
        assertTrue(UsageMath.isEndOfDay(23))
    }

    @Test fun dailyCompletionRequiresEndOfDayAndNoPreviousResult() {
        assertTrue(UsageMath.canCompleteToday(23, AlertLevel.WARNING, false, false))
        assertFalse(UsageMath.canCompleteToday(22, AlertLevel.NONE, false, false))
        assertFalse(UsageMath.canCompleteToday(23, AlertLevel.EXCEEDED, false, false))
        assertFalse(UsageMath.canCompleteToday(23, AlertLevel.NONE, true, false))
        assertFalse(UsageMath.canCompleteToday(23, AlertLevel.NONE, false, true))
    }
}
