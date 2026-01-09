package com.example.fraudcheck

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val emailEt = findViewById<EditText>(R.id.emailEditText)
        val passwordEt = findViewById<EditText>(R.id.passwordEditText)
        val loginBtn = findViewById<Button>(R.id.loginButton)
        val createTv = findViewById<TextView>(R.id.createAccountText)
        val forgotTv = findViewById<TextView>(R.id.forgotPasswordText)

        loginBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val pass = passwordEt.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener {

                    val uid = auth.currentUser!!.uid
                    getSharedPreferences("fraud_prefs", MODE_PRIVATE)
                        .edit()
                        .putString("uid", uid)
                        .apply()

                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Login failed", Toast.LENGTH_LONG).show()
                }
        }

        createTv.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        forgotTv.setOnClickListener {
            Toast.makeText(this, "Forgot password coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}
