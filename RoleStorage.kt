package com.example.tvlink

import android.content.Context
import java.util.UUID

enum class DeviceRole(val key: String) {
    PHONE("phone"),
    TV("tv");

    companion object {
        fun fromKey(value: String?): DeviceRole? =
            entries.firstOrNull { it.key == value }
    }
}

class RoleStorage(context: Context) {
    private val prefs = context.getSharedPreferences("tvlink_prefs", Context.MODE_PRIVATE)

    fun getRole(): DeviceRole? = DeviceRole.fromKey(prefs.getString(KEY_ROLE, null))

    fun setRole(role: DeviceRole) {
        prefs.edit().putString(KEY_ROLE, role.key).apply()
    }

    fun clearRole() {
        prefs.edit().remove(KEY_ROLE).apply()
    }

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val generated = "dev-" + UUID.randomUUID().toString().take(8)
        prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    companion object {
        private const val KEY_ROLE = "device_role"
        private const val KEY_DEVICE_ID = "device_id"
    }
}
