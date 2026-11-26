package com.osvaldo.questlife.usage

import android.content.Context
import android.content.Intent
import android.util.Log

object GuardianMode {
    fun isEnabled(context: Context): Boolean = preferences(context).getBoolean("enabled", false)

    fun setEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean("enabled", enabled).apply()
        val intent = Intent(context, GuardianService::class.java)
        if (enabled) {
            try {
                context.startForegroundService(intent)
            } catch (e: IllegalStateException) {
                Log.w("GuardianMode", "Android impidió iniciar el modo guardián", e)
            }
        } else {
            context.stopService(intent)
        }
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences("guardian_mode", Context.MODE_PRIVATE)
}
