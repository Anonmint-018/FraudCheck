package com.example.fraudcheck

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs: SharedPreferences =
            getSharedPreferences("APP_PREFS", MODE_PRIVATE)

        val auth = FirebaseAuth.getInstance()

        val switchSms = findViewById<Switch>(R.id.switchSms)
        val optDarkMode = findViewById<TextView>(R.id.optDarkMode)
        val optPermission = findViewById<TextView>(R.id.optPermission)
        val optLanguage = findViewById<TextView>(R.id.optLanguage)
        val optWeekly = findViewById<TextView>(R.id.optWeekly)
        val optMonthly = findViewById<TextView>(R.id.optMonthly)
        val optAbout = findViewById<TextView>(R.id.optAbout)
        val optLogout = findViewById<TextView>(R.id.optLogout)

        switchSms.isChecked = prefs.getBoolean("spam_enabled", true)
        switchSms.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("spam_enabled", isChecked).apply()
        }

        optDarkMode.setOnClickListener {
            val isDark = prefs.getBoolean("dark_mode", false)

            if (isDark) {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )
            } else {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )
            }

            prefs.edit().putBoolean("dark_mode", !isDark).apply()
        }

        optPermission.setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
            )
        }

        optLanguage.setOnClickListener {
            startActivity(Intent(Settings.ACTION_LOCALE_SETTINGS))
        }

        optWeekly.setOnClickListener {
            startActivity(
                Intent(this, HistoryActivity::class.java)
                    .putExtra("FILTER", "WEEK")
            )
        }

        optMonthly.setOnClickListener {
            startActivity(
                Intent(this, HistoryActivity::class.java)
                    .putExtra("FILTER", "MONTH")
            )
        }

        optAbout.setOnClickListener {
            startActivity(Intent(this, TermsActivity::class.java))
        }

        optLogout.setOnClickListener {

            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout") { _, _ ->

                    auth.signOut()
                    prefs.edit().clear().apply()

                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
