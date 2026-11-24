package org.sorasakistans.agentafoco.data

data class Mission(
    val id: Long = 0,
    val title: String,
    val type: String, // "Habito" or "App"
    val appName: String?,
    val dailyLimitMinutes: Int,
    val xpReward: Int,
    val goldReward: Int,
    val isCompletedToday: Boolean,
    val streak: Int
)
