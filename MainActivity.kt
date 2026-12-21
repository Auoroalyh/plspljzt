package com.prosperopyramid.ide

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.JavascriptInterface
import android.content.ContentValues
import android.net.Uri
import android.widget.Toast
import android.util.Base64
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var filePicker:
        ActivityResultLauncher<String>

    private var exportData: ByteArray = byteArrayOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        filePicker = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip")
        ) { uri: Uri? ->

            uri?.let {
                contentResolver.openOutputStream(it)?.use { stream ->
                    stream.write(exportData)
                }

                Toast.makeText(
                    this,
                    "项目导出成功",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        webView = WebView(this)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = true

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        webView.addJavascriptInterface(
            AndroidBridge(),
            "AndroidBridge"
        )

        setContentView(webView)

        webView.loadUrl(
            "file:///android_asset/index.html"
        )
    }

    inner class AndroidBridge {

        @JavascriptInterface
        fun saveZip(name: String, base64: String) {

            try {
                exportData = Base64.decode(
                    base64,
                    Base64.DEFAULT
                )

                runOnUiThread {
                    filePicker.launch(name)
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this@MainActivity,
                        "导出失败：" + e.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        @JavascriptInterface
        fun notify(message: String) {
            runOnUiThread {
                Toast.makeText(
                    this@MainActivity,
                    message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
