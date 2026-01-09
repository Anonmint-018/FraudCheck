package com.example.fraudcheck

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var registerBtn: Button
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // uses activity_register.xml
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // UPDATED IDs (MATCH XML)
        emailEt = findViewById(R.id.emailEt)
        passwordEt = findViewById(R.id.passwordEt)
        registerBtn = findViewById(R.id.createAccountBtn)

        registerBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val pass = passwordEt.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createAccount(email, pass)
        }
    }

    private fun createAccount(email: String, pass: String) {

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener {

                val user = auth.currentUser ?: return@addOnSuccessListener
                val userId = user.uid

                // store data in Firestore
                val data = hashMapOf(
                    "email" to email,
                    "createdAt" to System.currentTimeMillis()
                )

                db.collection("users").document(userId).set(data)

                // send verification email
                user.sendEmailVerification()

                Toast.makeText(
                    this,
                    "Account created. Check your email for verification.",
                    Toast.LENGTH_LONG
                ).show()

                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    it.localizedMessage ?: "Registration failed",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
