package de.koweco.homeify

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

/** Zeigt die Login-Seite von Home Assistant. Sobald das Frontend Tokens gespeichert hat, ist die Anmeldung fertig. */
class LoginActivity : Activity() {
    private lateinit var web: WebView
    private val handler = Handler(Looper.getMainLooper())
    private val poll = object : Runnable {
        override fun run() {
            Ha.checkTokens(web) { ok ->
                if (ok && web.url?.contains("/auth/") == false) {
                    Ha.setLoggedIn(this@LoginActivity, true)
                    Toast.makeText(this@LoginActivity, R.string.login_ok, Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    handler.postDelayed(this, 1_000)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = Ha.url(this) ?: return finish()
        web = WebView(this)
        web.fitsSystemWindows = true
        Ha.configure(web, car = false)
        web.webViewClient = WebViewClient()
        setContentView(web)
        web.loadUrl(url)
        handler.postDelayed(poll, 1_500)
    }

    @Deprecated("Activity-API")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        web.destroy()
        super.onDestroy()
    }
}
