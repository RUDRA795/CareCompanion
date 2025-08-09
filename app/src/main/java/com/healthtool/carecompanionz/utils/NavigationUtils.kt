package com.healthtool.carecompanionz.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.healthtool.carecompanionz.MainActivity
import com.healthtool.carecompanionz.WebViewLoginActivity

object NavigationUtils {

    /**
     * Navigate to the WebView login screen
     */
    fun navigateToWebViewLogin(activity: Activity, finishCurrent: Boolean = true) {
        val intent = Intent(activity, WebViewLoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        activity.startActivity(intent)
        if (finishCurrent) {
            activity.finish()
        }
    }

    /**
     * Navigate to the main app screen
     */
    fun navigateToMain(activity: Activity, finishCurrent: Boolean = true) {
        val intent = Intent(activity, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        activity.startActivity(intent)
        if (finishCurrent) {
            activity.finish()
        }
    }
}
