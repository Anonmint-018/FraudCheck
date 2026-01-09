package com.example.fraudcheck

import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class PrivacyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)

        val toolbar = findViewById<Toolbar>(R.id.toolbarPrivacy)
        setSupportActionBar(toolbar)

        supportActionBar?.title = "Privacy Policy"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val web = findViewById<WebView>(R.id.webPrivacy)
        web.settings.javaScriptEnabled = true
        web.loadUrl("https://your-site.com/privacy")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
