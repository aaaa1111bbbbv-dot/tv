package com.example.tvlink

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var storage: RoleStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        storage = RoleStorage(this)
        val deviceId = storage.getOrCreateDeviceId()

        storage.getRole()?.let { savedRole ->
            openRoleScreen(savedRole, deviceId)
            return
        }

        setContentView(R.layout.activity_role_select)

        val tvDeviceId = findViewById<TextView>(R.id.tvDeviceId)
        val btnPhone = findViewById<Button>(R.id.btnRolePhone)
        val btnTv = findViewById<Button>(R.id.btnRoleTv)

        tvDeviceId.text = "ID: $deviceId"

        btnPhone.isFocusableInTouchMode = true
        btnTv.isFocusableInTouchMode = true
        btnTv.requestFocus()

        btnPhone.setOnClickListener {
            storage.setRole(DeviceRole.PHONE)
            openRoleScreen(DeviceRole.PHONE, deviceId)
        }

        btnTv.setOnClickListener {
            storage.setRole(DeviceRole.TV)
            openRoleScreen(DeviceRole.TV, deviceId)
        }
    }

    private fun openRoleScreen(role: DeviceRole, deviceId: String) {
        val target = when (role) {
            DeviceRole.PHONE -> PhoneMonitorActivity::class.java
            DeviceRole.TV -> TvAgentActivity::class.java
        }
        startActivity(
            Intent(this, target).apply {
                putExtra("EXTRA_DEVICE_ID", deviceId)
            }
        )
        finish()
    }
}
