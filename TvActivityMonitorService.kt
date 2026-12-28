package com.example.tvlink

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.google.firebase.database.FirebaseDatabase

class TvActivityMonitorService : AccessibilityService() {

    private var lastPackage = ""

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString() ?: return
            if (pkg != lastPackage && !pkg.contains("systemui")) {
                lastPackage = pkg
                val deviceId = RoleStorage(this).getOrCreateDeviceId()
                FirebaseDatabase.getInstance()
                    .getReference("devices/$deviceId/status")
                    .child("activePackage")
                    .setValue(pkg)
            }
        }
    }

    override fun onInterrupt() {}
}
