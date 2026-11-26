package com.osvaldo.questlife.data

internal object WeeklyStats {
    const val DAYS = 7

    fun fill(today: Long, recorded: List<DayStat>): List<DayStat> {
        val byDay = recorded.associateBy { it.epochDay }
        return ((today - DAYS + 1)..today).map { day -> byDay[day] ?: DayStat(day) }
    }
}
