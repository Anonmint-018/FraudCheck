package com.example.fraudcheck

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReciver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {

        if (context == null || intent == null) return
        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") return

        val bundle: Bundle = intent.extras ?: return
        val pdus = bundle.get("pdus") as? Array<*> ?: return

        try {
            for (pdu in pdus) {

                val sms = SmsMessage.createFromPdu(pdu as ByteArray)

                val sender = sms.displayOriginatingAddress ?: "Unknown"
                val messageBody = sms.displayMessageBody ?: ""
                val timestamp = System.currentTimeMillis()

                val bodyLower = messageBody.lowercase()

                val suspiciousPatterns = listOf(
                    "account blocked",
                    "click link",
                    "verify account",
                    "share otp",
                    "lottery",
                    "win money",
                    "urgent",
                    "kyc",
                    "bank verification"
                )

                val isSpam = suspiciousPatterns.any { bodyLower.contains(it) }

                val fraudMessage = FraudMessage(
                    sender = sender,
                    body = messageBody,
                    time = timestamp,
                    isSpam = isSpam
                )

                CoroutineScope(Dispatchers.IO).launch {
                    AppDatabase.getDatabase(context)
                        .messageDao()
                        .insert(fraudMessage)
                }

                if (isSpam) {
                    val uiIntent = Intent("SMS_FRAUD_STATUS")
                    uiIntent.putExtra("status", "FRAUD")
                    uiIntent.putExtra("sender", sender)
                    uiIntent.putExtra("body", messageBody)
                    context.sendBroadcast(uiIntent)

                    NotificationHelper.showFraudNotification(
                        context,
                        sender,
                        messageBody
                    )
                }

                saveToFirebaseHistory(
                    sender = sender,
                    message = messageBody,
                    result = if (isSpam) "FRAUD" else "RECEIVED",
                    timestamp = timestamp
                )

                Log.d("SMS_RECEIVER", "Processed SMS from $sender")
            }

        } catch (e: Exception) {
            Log.e("SMS_RECEIVER", e.message ?: "Unknown error")
        }
    }

    private fun saveToFirebaseHistory(
        sender: String,
        message: String,
        result: String,
        timestamp: Long
    ) {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val data = hashMapOf(
            "value" to sender,
            "message" to message,
            "result" to result,
            "timestamp" to timestamp
        )

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)
            .collection("history")
            .add(data)
    }
}
