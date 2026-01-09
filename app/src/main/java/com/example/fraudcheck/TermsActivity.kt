package com.example.fraudcheck

import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity

class TermsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val web = WebView(this)
        setContentView(web)

        web.settings.javaScriptEnabled = true
        web.loadUrl("https://your-site.com/terms")
    }
}
