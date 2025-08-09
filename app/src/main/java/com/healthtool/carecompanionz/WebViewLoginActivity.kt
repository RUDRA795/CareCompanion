package com.healthtool.carecompanionz

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.healthtool.carecompanionz.utils.WebViewUtils

class WebViewLoginActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_webview_login)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)

        // Configure WebView using WebViewUtils
        WebViewUtils.setupWebView(webView)

        // Add JavaScript interface
        webView.addJavascriptInterface(WebAppInterface(), "AndroidInterface")
        
        // Handle page loading
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                if (newProgress == 100) {
                    progressBar.visibility = android.view.View.GONE
                } else {
                    progressBar.visibility = android.view.View.VISIBLE
                }
            }
        }

        // Handle page navigation
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                view.loadUrl(url)
                return true
            }
        }

        // Load the HTML content
        loadLoginPage()
    }

    private fun loadLoginPage() {
        val htmlContent = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                <title>Neon Glass Login</title>
                <style>
                    :root {
                        --primary: #0f0;
                        --secondary: #0af;
                        --dark: #111;
                        --light: rgba(255, 255, 255, 0.9);
                        --blur: 12px;
                    }
                    
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                        font-family: 'Inter', system-ui, -apple-system, sans-serif;
                    }
                    
                    body {
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        min-height: 100vh;
                        background: 
                            radial-gradient(circle at 20% 30%, rgba(0, 170, 255, 0.1), transparent 40%),
                            radial-gradient(circle at 80% 70%, rgba(0, 255, 0, 0.1), transparent 40%),
                            linear-gradient(135deg, #09e263, #12121a);
                        overflow: hidden;
                        padding: 20px;
                    }
                    
                    .login-container {
                        position: relative;
                        width: 100%;
                        max-width: 400px;
                        padding: 30px;
                        background: rgba(20, 20, 30, 0.4);
                        backdrop-filter: blur(var(--blur));
                        border-radius: 16px;
                        border: 1px solid rgba(255, 255, 255, 0.1);
                        box-shadow: 
                            0 8px 32px rgba(241, 3, 3, 0.3),
                            inset 0 0 0 1px rgba(255, 255, 255, 0.05);
                        z-index: 10;
                        overflow: hidden;
                        animation: fadeIn 0.8s cubic-bezier(0.22, 1, 0.36, 1);
                    }
                    
                    @keyframes fadeIn {
                        from { opacity: 0; transform: translateY(20px); }
                        to { opacity: 1; transform: translateY(0); }
                    }
                    
                    .login-header {
                        text-align: center;
                        margin-bottom: 30px;
                    }
                    
                    .login-header h2 {
                        color: var(--light);
                        font-size: 28px;
                        font-weight: 600;
                        margin-bottom: 8px;
                        letter-spacing: 0.5px;
                    }
                    
                    .login-header p {
                        color: rgba(255, 255, 255, 0.6);
                        font-size: 14px;
                        font-weight: 400;
                    }
                    
                    .input-group {
                        position: relative;
                        margin-bottom: 20px;
                    }
                    
                    .input-group input {
                        width: 100%;
                        padding: 16px 20px;
                        background: rgba(10, 10, 20, 0.6);
                        border: 1px solid rgba(255, 255, 255, 0.1);
                        border-radius: 8px;
                        color: var(--light);
                        font-size: 15px;
                        transition: all 0.3s ease;
                        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                    }
                    
                    .input-group input:focus {
                        outline: none;
                        border-color: var(--primary);
                        box-shadow: 0 0 0 2px rgba(0, 255, 0, 0.2);
                    }
                    
                    .input-group label {
                        position: absolute;
                        left: 20px;
                        top: 16px;
                        color: rgba(255, 255, 255, 0.6);
                        font-size: 15px;
                        font-weight: 400;
                        pointer-events: none;
                        transition: all 0.3s ease;
                    }
                    
                    .input-group input:focus + label,
                    .input-group input:valid + label {
                        top: -10px;
                        left: 12px;
                        font-size: 12px;
                        background: rgba(10, 10, 20, 0.8);
                        padding: 0 8px;
                        color: var(--primary);
                    }
                    
                    .remember-forgot {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-bottom: 24px;
                        font-size: 14px;
                    }
                    
                    .remember-me {
                        display: flex;
                        align-items: center;
                        gap: 8px;
                        color: rgba(255, 255, 255, 0.7);
                    }
                    
                    .remember-me input {
                        accent-color: var(--primary);
                    }
                    
                    .forgot-password a {
                        color: rgba(255, 255, 255, 0.7);
                        text-decoration: none;
                        transition: color 0.3s ease;
                    }
                    
                    .forgot-password a:hover {
                        color: var(--primary);
                        text-decoration: underline;
                    }
                    
                    .login-button {
                        width: 100%;
                        padding: 16px;
                        background: linear-gradient(135deg, var(--primary), var(--secondary));
                        border: none;
                        border-radius: 8px;
                        color: var(--dark);
                        font-size: 16px;
                        font-weight: 600;
                        cursor: pointer;
                        transition: all 0.3s ease;
                        box-shadow: 0 4px 16px rgba(0, 255, 0, 0.3);
                    }
                    
                    .login-button:hover {
                        transform: translateY(-2px);
                        box-shadow: 0 6px 20px rgba(0, 255, 0, 0.4);
                    }
                    
                    .login-button:active {
                        transform: translateY(0);
                    }
                    
                    .signup-link {
                        text-align: center;
                        margin-top: 24px;
                        color: rgba(255, 255, 255, 0.6);
                        font-size: 14px;
                    }
                    
                    .signup-link a {
                        color: var(--primary);
                        text-decoration: none;
                        font-weight: 500;
                        transition: all 0.3s ease;
                    }
                    
                    .signup-link a:hover {
                        text-decoration: underline;
                    }
                    
                    /* Thank you message styles */
                    .thank-you-message {
                        position: absolute;
                        top: 0;
                        left: 0;
                        width: 100%;
                        height: 100%;
                        display: flex;
                        flex-direction: column;
                        justify-content: center;
                        align-items: center;
                        text-align: center;
                        padding: 30px;
                        background: rgba(20, 20, 30, 0.9);
                        backdrop-filter: blur(5px);
                        border-radius: 16px;
                        opacity: 0;
                        pointer-events: none;
                        transition: all 0.5s ease;
                        z-index: 20;
                    }
                    
                    .thank-you-message.active {
                        opacity: 1;
                        pointer-events: auto;
                    }
                    
                    .thank-you-icon {
                        font-size: 60px;
                        color: var(--primary);
                        margin-bottom: 20px;
                        animation: bounce 1s ease infinite alternate;
                    }
                    
                    @keyframes bounce {
                        from { transform: translateY(0); }
                        to { transform: translateY(-10px); }
                    }
                    
                    .thank-you-message h2 {
                        color: var(--light);
                        font-size: 24px;
                        margin-bottom: 15px;
                    }
                    
                    .thank-you-message p {
                        color: rgba(255, 255, 255, 0.8);
                        margin-bottom: 20px;
                        font-size: 14px;
                    }
                    
                    .continue-button {
                        padding: 12px 24px;
                        background: var(--primary);
                        color: var(--dark);
                        border: none;
                        border-radius: 6px;
                        font-weight: 600;
                        cursor: pointer;
                        transition: all 0.3s ease;
                    }
                    
                    .continue-button:hover {
                        transform: translateY(-2px);
                        box-shadow: 0 4px 12px rgba(0, 255, 0, 0.3);
                    }
                </style>
            </head>
            <body>
                <div class="login-container">
                    <!-- Login Form -->
                    <form id="loginForm" onsubmit="handleLogin(event)">
                        <div class="login-header">
                            <h2>Welcome Back</h2>
                            <p>Please enter your credentials to login</p>
                        </div>
                        
                        <div class="input-group">
                            <input type="text" id="username" required>
                            <label for="username">Username or Email</label>
                        </div>
                        
                        <div class="input-group">
                            <input type="password" id="password" required>
                            <label for="password">Password</label>
                        </div>
                        
                        <div class="remember-forgot">
                            <div class="remember-me">
                                <input type="checkbox" id="remember">
                                <label for="remember">Remember me</label>
                            </div>
                            <div class="forgot-password">
                                <a href="#" onclick="forgotPassword()">Forgot password?</a>
                            </div>
                        </div>
                        
                        <button type="submit" class="login-button">LOGIN</button>
                        
                        <div class="signup-link">
                            Don't have an account? <a href="#" onclick="showSignUp()">Sign up</a>
                        </div>
                    </form>
                    
                    <!-- Thank You Message (hidden by default) -->
                    <div class="thank-you-message" id="thankYouMessage">
                        <div class="thank-you-icon">✓</div>
                        <h2>Login Successful!</h2>
                        <p>Thank you for signing in. You'll be redirected to your dashboard shortly.</p>
                        <button class="continue-button" id="continueButton">Continue</button>
                    </div>
                </div>

                <script>
                    function handleLogin(event) {
                        event.preventDefault();
                        
                        // Get form values
                        const username = document.getElementById('username').value;
                        const password = document.getElementById('password').value;
                        const rememberMe = document.getElementById('remember').checked;
                        
                        // Show thank you message
                        document.getElementById('thankYouMessage').classList.add('active');
                        
                        // Send login data to Android
                        if (window.AndroidInterface) {
                            AndroidInterface.onLoginSuccess(JSON.stringify({
                                username: username,
                                rememberMe: rememberMe,
                                timestamp: new Date().toISOString()
                            }));
                        }
                        
                        // For demo, just log the values
                        console.log('Login attempted with:', { username, rememberMe });
                    }
                    
                    function forgotPassword() {
                        alert('Password reset link will be sent to your email.');
                        if (window.AndroidInterface) {
                            AndroidInterface.onForgotPassword();
                        }
                    }
                    
                    function showSignUp() {
                        if (window.AndroidInterface) {
                            AndroidInterface.showSignUp();
                        } else {
                            alert('Sign up screen will be shown here.');
                        }
                    }
                    
                    // Handle continue button
                    document.getElementById('continueButton').addEventListener('click', function() {
                        if (window.AndroidInterface) {
                            AndroidInterface.onContinueToApp();
                        } else {
                            alert('Redirecting to app...');
                        }
                    });
                </script>
            </body>
            </html>
        """.trimIndent()

        // Load the HTML content with base URL to handle relative paths
        webView.loadDataWithBaseURL("file:///android_asset/", htmlContent, "text/html", "UTF-8", null)
    }

    // Handle back button press
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    // JavaScript interface for WebView to Android communication
    private inner class WebAppInterface {
        @android.webkit.JavascriptInterface
        fun onLoginSuccess(userData: String) {
            // Handle successful login
            runOnUiThread {
                // You can parse userData JSON and handle it here
                // For example: save user session, navigate to another activity, etc.
                // Example: navigateToHome()
            }
        }

        @android.webkit.JavascriptInterface
        fun onForgotPassword() {
            runOnUiThread {
                // Handle forgot password
            }
        }

        @android.webkit.JavascriptInterface
        fun showSignUp() {
            runOnUiThread {
                // Handle sign up navigation
            }
        }

        @android.webkit.JavascriptInterface
        fun onContinueToApp() {
            runOnUiThread {
                // Handle continue button click
                // Example: navigateToDashboard()
                finish()
            }
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
