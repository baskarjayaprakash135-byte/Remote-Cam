package com.baskar.remotecam

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Starts streaming automatically after the phone reboots. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON" -> StreamService.start(context)
        }
    }
}
