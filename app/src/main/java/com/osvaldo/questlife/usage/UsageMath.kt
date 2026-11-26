package com.osvaldo.questlife.usage

enum class AlertLevel { NONE, WARNING, EXCEEDED }

object UsageMath {
    const val WARNING_PERCENT = 80
    const val EXCEEDED_PERCENT = 100

    fun percent(usedMinutes: Int, limitMinutes: Int): Int {
        if (limitMinutes <= 0) return if (usedMinutes > 0) 100 else 0
        return (usedMinutes.toLong() * 100 / limitMinutes).toInt()
    }

    fun alertLevel(usedMinutes: Int, limitMinutes: Int): AlertLevel {
        val p = percent(usedMinutes, limitMinutes)
        return when {
            p >= EXCEEDED_PERCENT -> AlertLevel.EXCEEDED
            p >= WARNING_PERCENT -> AlertLevel.WARNING
            else -> AlertLevel.NONE
        }
    }

    /** True si conviene reprogramar chequeo rápido (entre 80% y 100%). */
    fun needsFastCheck(usedMinutes: Int, limitMinutes: Int): Boolean =
        alertLevel(usedMinutes, limitMinutes) == AlertLevel.WARNING

    fun isEndOfDay(hourOfDay: Int): Boolean = hourOfDay >= 23

    internal fun canCompleteToday(
        hourOfDay: Int,
        level: AlertLevel,
        alreadyFailed: Boolean,
        alreadyCompleted: Boolean,
    ): Boolean = isEndOfDay(hourOfDay) && level != AlertLevel.EXCEEDED && !alreadyFailed && !alreadyCompleted
}
