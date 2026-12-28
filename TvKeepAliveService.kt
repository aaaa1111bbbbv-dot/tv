package com.example.tvlink

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class TvKeepAliveService : Service() {

    private lateinit var dbRef: DatabaseReference

    override fun onCreate() {
        super.onCreate()
        startForeground(1, createNotification())

        val deviceId = RoleStorage(this).getOrCreateDeviceId()
        dbRef = FirebaseDatabase.getInstance().getReference("devices/$deviceId")

        dbRef.child("status/online").setValue(true)
        dbRef.child("status/online").onDisconnect().setValue(false)

        dbRef.child("command/callRequested").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val shouldCall = snapshot.getValue(Boolean::class.java) ?: false
                if (shouldCall) {
                    val intent = Intent(this@TvKeepAliveService, TvAgentActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        putExtra("AUTO_ACCEPT", true)
                    }
                    startActivity(intent)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun createNotification(): Notification {
        val channelId = "tvlink_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "TVLink Xizmati",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("TVLink faol")
            .setContentText("Smartfon ulanishini kutmoqda...")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null
}
