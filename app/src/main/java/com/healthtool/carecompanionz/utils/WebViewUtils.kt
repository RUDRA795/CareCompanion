package com.healthtool.carecompanionz.utils

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView

object WebViewUtils {

    @SuppressLint("SetJavaScriptEnabled")
    fun setupWebView(webView: WebView) {
        with(webView.settings) {
            // Enable JavaScript
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            
            // Disable zoom controls
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            
            // Viewport settings
            loadWithOverviewMode = true
            useWideViewPort = true
            
            // Cache settings
            cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
            
            // Other settings
            allowFileAccess = true
            allowContentAccess = true
            setGeolocationEnabled(true)
            
            // Mixed content support for Android 5.0+
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            }
        }
        
        // Enable hardware acceleration
        webView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
    }
    
    fun clearWebViewCache(context: Context) {
        try {
            // Clear cache
            context.deleteDatabase("webview.db")
            context.deleteDatabase("webviewCache.db")
            
            // Clear all application data
            context.cacheDir?.deleteRecursively()
            context.codeCacheDir?.deleteRecursively()
            
            // Clear WebView cache
            context.cacheDir?.listFiles()?.forEach { it.delete() }
            
            // Clear WebView storage
            context.getDir("app_webview", Context.MODE_PRIVATE)?.deleteRecursively()
            
            // Clear cookies
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
