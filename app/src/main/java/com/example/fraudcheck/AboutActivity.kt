package com.example.fraudcheck

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val txtVersion = findViewById<TextView>(R.id.txtVersion)
        val btnPrivacy = findViewById<Button>(R.id.btnPrivacy)
        val btnTerms = findViewById<Button>(R.id.btnTerms)

        val versionName = packageManager
            .getPackageInfo(packageName, 0).versionName

        txtVersion.text = "Version $versionName"

        btnPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyActivity::class.java))
        }

        btnTerms.setOnClickListener {
            startActivity(Intent(this, TermsActivity::class.java))
        }
    }
}
