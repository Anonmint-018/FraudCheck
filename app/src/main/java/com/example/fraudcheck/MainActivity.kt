package com.example.fraudcheck

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth

class git MainActivity : AppCompatActivity() {

    private lateinit var smsStatusReceiver: BroadcastReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        if (FirebaseAuth.getInstance().currentUser == null) {
            FirebaseAuth.getInstance().signInAnonymously()
        }

        NotificationHelper.createChannel(this)

        requestSmsPermissions()

        val txtSmsStatus = findViewById<TextView>(R.id.txtSmsStatus)
        val txtSmsSender = findViewById<TextView>(R.id.txtSmsSender)
        val txtSmsPreview = findViewById<TextView>(R.id.txtSmsPreview)

        smsStatusReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val status = intent?.getStringExtra("status") ?: return
                val sender = intent.getStringExtra("sender") ?: "Unknown"
                val body = intent.getStringExtra("body") ?: ""

                txtSmsStatus.text = status
                txtSmsSender.text = "Sender: $sender"
                txtSmsPreview.text = body
            }
        }

        registerReceiver(
            smsStatusReceiver,
            IntentFilter("SMS_FRAUD_STATUS")
        )

        findViewById<MaterialCardView>(R.id.cardFraudCall).setOnClickListener {
            startActivity(Intent(this, FraudCallActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardFraudSms).setOnClickListener {
            startActivity(Intent(this, FraudSmsActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardBlock).setOnClickListener {
            startActivity(Intent(this, BlockActivity::class.java))
        }
    }

    private fun requestSmsPermissions() {
        val permissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.POST_NOTIFICATIONS
        )

        val needPermission = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needPermission) {
            ActivityCompat.requestPermissions(this, permissions, 101)
        }
    }

    override fun onDestroy() {
        unregisterReceiver(smsStatusReceiver)
        super.onDestroy()
    }
}
