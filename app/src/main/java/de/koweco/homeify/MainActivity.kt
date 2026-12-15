package de.koweco.homeify

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Einstellungen auf dem Handy: nur Adresse + Anmeldung. */
class MainActivity : Activity() {
    private lateinit var urlField: EditText
    private lateinit var status: TextView
    private lateinit var logoutButton: Button
    private lateinit var versionText: TextView
    private lateinit var sourceText: TextView

    private fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }
        fun text(res: Int, sizeSp: Float = 15f, top: Int = 12) = TextView(this).apply {
            setText(res)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(top) }
        }
        col.addView(text(R.string.intro, top = 0))
        col.addView(text(R.string.url_label, 13f, top = 24))
        urlField = EditText(this).apply {
            setHint(R.string.url_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
            isSingleLine = true
            setText(Ha.url(this@MainActivity) ?: "")
            setOnEditorActionListener { _, id, _ -> if (id == EditorInfo.IME_ACTION_GO) { login(); true } else false }
        }
        col.addView(urlField)
        col.addView(text(R.string.url_help, 13f, top = 4).apply { alpha = 0.7f })
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(16) }
        }
        buttons.addView(Button(this).apply { setText(R.string.login); setOnClickListener { login() } })
        logoutButton = Button(this).apply {
            setText(R.string.logout)
            setOnClickListener { Ha.logout(this@MainActivity); refresh() }
        }
        buttons.addView(logoutButton)
        col.addView(buttons)
        status = text(R.string.status_logged_out, 16f, top = 16)
        col.addView(status)
        col.addView(text(R.string.app_section, 13f, top = 32))
        versionText = text(R.string.app_name, 16f, top = 4)
        col.addView(versionText)
        col.addView(Button(this).apply {
            setText(R.string.update_check)
            setOnClickListener { Updater.manualCheck(this@MainActivity) }
            layoutParams = LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { topMargin = dp(8) }
        })
        sourceText = text(R.string.source_unknown, 13f, top = 12).apply {
            alpha = 0.8f
            setOnClickListener { Updater.openGuide(this@MainActivity) }
        }
        col.addView(sourceText)
        val scroll = ScrollView(this).apply { fitsSystemWindows = true; addView(col) }
        setContentView(scroll)
        Updater.autoCheck(this)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val url = Ha.url(this)
        val ok = url != null && Ha.loggedIn(this)
        status.text = if (ok) getString(R.string.status_logged_in, url) else getString(R.string.status_logged_out)
        logoutButton.visibility = if (ok) View.VISIBLE else View.GONE
        versionText.text = getString(R.string.version, Updater.versionName(this))
        sourceText.text = Updater.sourceText(this)
    }

    private fun login() {
        val url = Ha.normalize(urlField.text.toString())
        if (url == null) {
            Toast.makeText(this, R.string.url_invalid, Toast.LENGTH_SHORT).show()
            return
        }
        urlField.setText(url)
        Ha.setUrl(this, url)
        startActivity(Intent(this, LoginActivity::class.java))
    }
}
