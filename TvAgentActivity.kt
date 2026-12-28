package com.example.tvlink

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.database.FirebaseDatabase

class TvAgentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tv_agent)

        val deviceId = RoleStorage(this).getOrCreateDeviceId()
        findViewById<TextView>(R.id.tvStatus).text = "TV tayyor. ID: $deviceId"

        ContextCompat.startForegroundService(this, Intent(this, TvKeepAliveService::class.java))

        if (!Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        }

        findViewById<Button>(R.id.btnEndCall).setOnClickListener {
            FirebaseDatabase.getInstance()
                .getReference("devices/$deviceId/command/callRequested")
                .setValue(false)
            moveTaskToBack(true)
        }
    }
}
