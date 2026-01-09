package com.example.fraudcheck

import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HistoryActivity : AppCompatActivity() {

    private val historyList = ArrayList<FraudHistoryItem>()
    private lateinit var adapter: FraudHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val listView = findViewById<ListView>(R.id.listHistory)
        val btnClear = findViewById<Button>(R.id.btnClearHistory)

        adapter = FraudHistoryAdapter(this, historyList)
        listView.adapter = adapter

        loadHistory()

        btnClear.setOnClickListener {
            clearHistory()
        }
    }

    private fun loadHistory() {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .collection("history")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { result ->
                historyList.clear()
                for (doc in result) {
                    historyList.add(doc.toObject(FraudHistoryItem::class.java))
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun clearHistory() {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .collection("history")
            .get()
            .addOnSuccessListener {
                for (doc in it) {
                    doc.reference.delete()
                }
                historyList.clear()
                adapter.notifyDataSetChanged()
            }
    }
}
