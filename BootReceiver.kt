package com.example.tvlink

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (RoleStorage(context).getRole() == DeviceRole.TV) {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, TvKeepAliveService::class.java)
                )
            }
        }
    }
}
