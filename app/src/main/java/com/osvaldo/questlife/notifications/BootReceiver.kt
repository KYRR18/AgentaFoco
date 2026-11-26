package com.osvaldo.questlife.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.osvaldo.questlife.usage.GuardianMode
import com.osvaldo.questlife.usage.UsageCheckScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        if (GuardianMode.isEnabled(context)) GuardianMode.setEnabled(context, true)
        UsageCheckScheduler.schedule(context)
    }
}
