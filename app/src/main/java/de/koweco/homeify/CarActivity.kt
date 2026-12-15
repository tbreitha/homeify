package de.koweco.homeify

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import com.google.android.apps.auto.sdk.CarActivity
import com.google.android.apps.auto.sdk.CarActivityService

/**
 * Einstieg in Android Auto über die Projektions-Schnittstelle (wie Watchify): läuft wie eine normale App und
 * kann deshalb im geteilten Bildschirm neben Google Maps stehen.
 */
class CarService : CarActivityService() {
    override fun getCarActivity(): Class<out CarActivity> = HomeCarActivity::class.java
}

/** Zeigt das Home-Assistant-Frontend (Standard-Dashboard des Benutzers) auf dem Autodisplay. */
class HomeCarActivity : CarActivity() {
    private lateinit var root: FrameLayout
    private lateinit var web: WebView
    private lateinit var message: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var loadedUrl: String? = null
    private var failed = false
    private val retry = Runnable { load(force = true) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Größe ändert sich im geteilten Bildschirm -> nicht neu erzeugen, Ansicht passt sich an
        setIgnoreConfigChanges(-1)
        runCatching {
            carUiController.statusBarController.hideAppHeader()
            carUiController.menuController.hideMenuButton()
        }
        root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        web = WebView(this)
        Ha.configure(web, car = true)
        web.webViewClient = object : WebViewClient() {
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (!request.isForMainFrame) return
                failed = true
                showMessage(getString(R.string.car_offline))
                handler.removeCallbacks(retry)
                handler.postDelayed(retry, 10_000)
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (failed) return
                if (url.contains("/auth/authorize")) {
                    Ha.setLoggedIn(this@HomeCarActivity, false)
                    showMessage(getString(R.string.car_no_login))
                } else {
                    showMessage(null)
                }
            }

            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                failed = false
            }
        }
        root.addView(web, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        message = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.argb(230, 15, 23, 42))
            visibility = View.GONE
        }
        root.addView(message, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        setContentView(root)
        fullScreen()
        load(force = false)
    }

    /**
     * Vollbild wie bei Watchify/Fermata: Android Auto legt im geteilten Bildschirm sonst einen grauen Balken
     * über den oberen Rand.
     */
    @Suppress("DEPRECATION")
    private fun fullScreen() {
        if (!::root.isInitialized) return
        root.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LOW_PROFILE or View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    private fun load(force: Boolean) {
        val url = Ha.url(this)
        if (url == null) {
            showMessage(getString(R.string.car_no_login))
            return
        }
        if (force || url != loadedUrl) {
            loadedUrl = url
            web.loadUrl(url)
        }
    }

    private fun showMessage(text: String?) {
        message.text = text ?: ""
        message.visibility = if (text == null) View.GONE else View.VISIBLE
    }

    override fun onStart() {
        super.onStart()
        fullScreen()
        if (::web.isInitialized) {
            web.onResume()
            // Adresse am Handy geändert oder inzwischen angemeldet -> neu laden
            if (Ha.url(this) != loadedUrl || message.visibility == View.VISIBLE) load(force = true)
        }
    }

    override fun onStop() {
        if (::web.isInitialized) web.onPause()
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
