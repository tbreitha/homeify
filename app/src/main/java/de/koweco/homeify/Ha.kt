package de.koweco.homeify

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * Gemeinsame Einstellungen: In der App stehen nur Adresse und Anmeldung. Die Anmeldung selbst macht die
 * Login-Seite von Home Assistant; das Frontend legt seine Tokens im Web-Speicher der App ab (hassTokens),
 * den Handy-Login und Auto-Ansicht gemeinsam nutzen. Alles andere (Dashboard, Theme, Karten) kommt aus HA.
 */
object Ha {
    private const val PREFS = "homeify"
    private const val KEY_URL = "url"
    private const val KEY_LOGGED_IN = "logged_in"

    /** Sidebar im Auto ausblenden (Frontend-Einstellung „dockedSidebar“), damit das Dashboard die Fläche bekommt. */
    private const val CAR_SCRIPT =
        "try{if(!localStorage.getItem('dockedSidebar'))localStorage.setItem('dockedSidebar','\"always_hidden\"');}catch(e){}"

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun url(c: Context): String? = prefs(c).getString(KEY_URL, null)?.takeIf { it.isNotBlank() }

    fun setUrl(c: Context, url: String) {
        val old = url(c)
        prefs(c).edit().putString(KEY_URL, url).apply()
        if (old != url) setLoggedIn(c, false)
    }

    fun loggedIn(c: Context): Boolean = prefs(c).getBoolean(KEY_LOGGED_IN, false)

    fun setLoggedIn(c: Context, value: Boolean) {
        prefs(c).edit().putBoolean(KEY_LOGGED_IN, value).apply()
    }

    /** „smart.example.de“ → „https://smart.example.de“, ohne Schrägstrich am Ende. Null = ungültig. */
    fun normalize(input: String): String? {
        var s = input.trim().trimEnd('/')
        if (s.isEmpty()) return null
        if (!s.startsWith("http://") && !s.startsWith("https://")) s = "https://$s"
        val uri = android.net.Uri.parse(s)
        if (uri.host.isNullOrBlank()) return null
        return s
    }

    /** Abmelden: Web-Speicher (Tokens) und Cookies löschen. */
    fun logout(c: Context) {
        WebStorage.getInstance().deleteAllData()
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        setLoggedIn(c, false)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(wv: WebView, car: Boolean) {
        wv.setBackgroundColor(Color.BLACK)
        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            setSupportZoom(false)
        }
        CookieManager.getInstance().setAcceptCookie(true)
        if (car && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(wv, CAR_SCRIPT, setOf("*"))
        }
    }

    /** Prüft im geladenen Frontend, ob Tokens gespeichert sind. */
    fun checkTokens(wv: WebView, result: (Boolean) -> Unit) {
        wv.evaluateJavascript("(function(){try{return localStorage.getItem('hassTokens')!=null}catch(e){return false}})()") {
            result(it == "true")
        }
    }
}
