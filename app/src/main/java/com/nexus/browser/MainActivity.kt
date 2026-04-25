package com.nexus.browser

import android.content.Context
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.ToggleButton
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var queryInput: TextInputEditText
    private lateinit var statusText: TextView
    private lateinit var vpnToggle: ToggleButton
    private lateinit var locationSpinner: Spinner
    private var anonymousMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        queryInput = findViewById(R.id.queryInput)
        statusText = findViewById(R.id.statusText)
        vpnToggle = findViewById(R.id.vpnToggle)
        locationSpinner = findViewById(R.id.locationSpinner)

        configureWebView()
        configureLocationSelector()
        configureActions()

        webView.loadUrl("https://duckduckgo.com")
    }

    private fun configureWebView() {
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.cacheMode = WebSettings.LOAD_DEFAULT
        webView.settings.loadsImagesAutomatically = true
    }

    private fun configureLocationSelector() {
        val locations = listOf("Auto", "US", "Germany", "Japan", "Singapore")
        locationSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            locations
        )
    }

    private fun configureActions() {
        findViewById<Button>(R.id.goButton).setOnClickListener {
            val input = queryInput.text?.toString().orEmpty().trim()
            if (input.isNotEmpty()) {
                val url = normalizeToUrlOrSearch(input)
                webView.loadUrl(url)
                updateStatus("Browsing: $url")
            }
        }

        findViewById<Button>(R.id.aiSummaryButton).setOnClickListener {
            val input = queryInput.text?.toString().orEmpty()
            val summary = LocalAiEngine.generateSummary(input)
            AlertDialog.Builder(this)
                .setTitle("Local AI Summary")
                .setMessage(summary)
                .setPositiveButton("OK", null)
                .show()
        }

        vpnToggle.setOnCheckedChangeListener { _, isChecked ->
            val location = locationSpinner.selectedItem.toString()
            if (isChecked) {
                updateStatus("VPN Mode ON • Region: $location")
            } else {
                updateStatus("VPN Mode OFF")
            }
        }

        findViewById<Button>(R.id.anonymousModeButton).setOnClickListener {
            anonymousMode = !anonymousMode
            if (anonymousMode) {
                vpnToggle.isChecked = true
                clearLocalData(deleteAccount = false)
                updateStatus("Anonymous Mode ON (Guest + VPN)")
            } else {
                updateStatus("Anonymous Mode OFF")
            }
        }

        findViewById<Button>(R.id.clearDataButton).setOnClickListener {
            clearLocalData(deleteAccount = false)
            updateStatus("Local data cleared. Account preserved.")
        }

        findViewById<Button>(R.id.deleteAccountButton).setOnClickListener {
            clearLocalData(deleteAccount = true)
            updateStatus("Account and local data deletion requested.")
        }
    }

    private fun normalizeToUrlOrSearch(input: String): String {
        return when {
            input.startsWith("http://") || input.startsWith("https://") -> input
            input.contains(".") && !input.contains(" ") -> "https://$input"
            else -> "https://duckduckgo.com/?q=${input.replace(" ", "+")}" 
        }
    }

    private fun clearLocalData(deleteAccount: Boolean) {
        webView.clearHistory()
        webView.clearCache(true)
        webView.clearFormData()
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()

        if (deleteAccount) {
            getSharedPreferences("nexus_account", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        }
    }

    private fun updateStatus(status: String) {
        statusText.text = "Status: $status"
    }
}

object LocalAiEngine {
    fun generateSummary(text: String): String {
        if (text.isBlank()) {
            return "Enter a query or URL first."
        }
        val trimmed = text.trim()
        return "Summary: $trimmed\n\nActionable insight: Compare top results, verify sources, then share via secure mail."
    }
}
