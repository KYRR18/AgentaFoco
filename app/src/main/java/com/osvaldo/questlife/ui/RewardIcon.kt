package com.osvaldo.questlife.ui

import androidx.annotation.DrawableRes
import com.osvaldo.questlife.R

internal enum class RewardIcon(val key: String, val label: String, @param:DrawableRes val drawable: Int) {
    Gift("gift", "Regalo", R.drawable.ic_reward_gift),
    Controller("controller", "Videojuegos", R.drawable.ic_reward_controller),
    Tv("tv", "Televisión", R.drawable.ic_reward_tv),
    Cake("cake", "Postre", R.drawable.ic_reward_cake),
    Book("book", "Libro", R.drawable.ic_reward_book),
    Coffee("coffee", "Café", R.drawable.ic_reward_coffee),
    Headphones("headphones", "Música", R.drawable.ic_reward_headphones),
    Star("star", "Estrella", R.drawable.ic_reward_star);

    val contentDescription: String get() = "Recompensa: $label"

    companion object {
        fun fromKey(value: String): RewardIcon = when (value) {
            // Legacy values remain readable without changing the database schema or stored rows.
            "\uD83C\uDFAE" -> Controller
            "\uD83D\uDCFA" -> Tv
            "\uD83C\uDF70" -> Cake
            "\uD83C\uDF81" -> Gift
            else -> entries.find { it.key == value } ?: Gift
        }
    }
}
