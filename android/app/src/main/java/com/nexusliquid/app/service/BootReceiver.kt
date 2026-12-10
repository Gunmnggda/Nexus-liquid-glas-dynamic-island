package com.nexusliquid.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.settings.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context ?: return
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsManager(context.applicationContext).settingsFlow.first()
                val perms = PermissionManager.snapshot(context.applicationContext)
                if (settings.isServiceEnabled && settings.autoStartOnBoot && perms.overlayGranted) {
                    DynamicIslandService.start(context.applicationContext)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
