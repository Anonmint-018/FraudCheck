package com.example.fraudcheck

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DebugSmsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_debug_sms)

        val edtSender = findViewById<EditText>(R.id.edtSender)
        val edtMessage = findViewById<EditText>(R.id.edtMessage)
        val btnTest = findViewById<Button>(R.id.btnTestSms)

        btnTest.setOnClickListener {
            val sender = edtSender.text.toString()
            val message = edtMessage.text.toString()

            val isFraud = message.lowercase().contains("kyc")
                    || message.lowercase().contains("urgent")

            saveFakeSms(sender, message, if (isFraud) "FRAUD" else "RECEIVED")
        }
    }

    private fun saveFakeSms(sender: String, message: String, result: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val data = hashMapOf(
            "value" to sender,
            "message" to message,
            "result" to result,
            "timestamp" to System.currentTimeMillis()
        )

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .collection("history")
            .add(data)

        Toast.makeText(this, "Fake SMS saved", Toast.LENGTH_SHORT).show()
    }
}
