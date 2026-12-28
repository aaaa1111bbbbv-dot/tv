package com.example.tvlink

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PhoneMonitorActivity : AppCompatActivity() {

    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_monitor)

        val etTvId = findViewById<EditText>(R.id.etTvId)
        val tvInfo = findViewById<TextView>(R.id.tvInfo)
        val btnConnect = findViewById<Button>(R.id.btnConnect)
        val btnCall = findViewById<Button>(R.id.btnCallTv)

        btnConnect.setOnClickListener {
            val tvId = etTvId.text.toString().trim()
            if (tvId.isEmpty()) return@setOnClickListener

            dbRef = FirebaseDatabase.getInstance().getReference("devices/$tvId")
            dbRef.child("status").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val online = snapshot.child("online").getValue(Boolean::class.java) ?: false
                    val pkg = snapshot.child("activePackage").getValue(String::class.java) ?: "Noma'lum"
                    tvInfo.text = "Holat: ${if (online) "ONLAYN" else "OFLAYN"}\nOchiq ilova: $pkg"
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        }

        btnCall.setOnClickListener {
            if (::dbRef.isInitialized) {
                dbRef.child("command/callRequested").setValue(true)
            }
        }
    }
}
