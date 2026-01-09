package com.example.fraudcheck

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FraudSmsActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private var messages = mutableListOf<FraudMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fraud_sms)

        // 🔥 IMPORTANT: ENSURE USER IS LOGGED IN FOR FIREBASE
        FirebaseAuth.getInstance().signInAnonymously()

        listView = findViewById(R.id.listSpam)
        val btnClear = findViewById<Button>(R.id.btnClearSpam)

        loadSpam()

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val msg = messages[position]

            CoroutineScope(Dispatchers.IO).launch {
                AppDatabase.getDatabase(this@FraudSmsActivity)
                    .messageDao()
                    .deleteById(msg.id)

                loadSpam()
            }

            true
        }

        btnClear.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                AppDatabase.getDatabase(this@FraudSmsActivity)
                    .messageDao()
                    .clearSpam()

                loadSpam()
            }
        }
    }

    private fun loadSpam() {
        CoroutineScope(Dispatchers.IO).launch {
            val dao = AppDatabase.getDatabase(this@FraudSmsActivity).messageDao()
            messages = dao.getSpam().toMutableList()

            // 🔥 SAVE EACH FRAUD SMS TO FIREBASE (NO DUPLICATES)
            messages.forEach { msg ->
                saveHistoryToFirebase(
                    value = msg.sender ?: "Unknown",
                    result = "SUSPICIOUS"
                )
            }

            val formatted = messages.map {
                "From: ${it.sender}\n${it.body}"
            }

            runOnUiThread {
                adapter = ArrayAdapter(
                    this@FraudSmsActivity,
                    android.R.layout.simple_list_item_1,
                    formatted
                )
                listView.adapter = adapter
            }
        }
    }

    // 🔥🔥🔥 HISTORY SAVER (FIXED)
    private fun saveHistoryToFirebase(
        value: String,
        result: String
    ) {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val historyRef = FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .collection("history")

        // 🔒 Prevent duplicates (value + result)
        historyRef
            .whereEqualTo("value", value)
            .whereEqualTo("result", result)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    val historyData = hashMapOf(
                        "value" to value,
                        "result" to result,
                        "timestamp" to System.currentTimeMillis()
                    )
                    historyRef.add(historyData)
                }
            }
    }
}
