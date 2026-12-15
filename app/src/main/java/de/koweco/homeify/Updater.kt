package de.koweco.homeify

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Installationsweg prüfen und Updates von GitHub.
 *
 * Android Auto zeigt Projektions-Apps per Kabel und mit beliebigen Funkadaptern nur, wenn als Installationsquelle
 * der Play Store eingetragen ist – das schafft ohne Root KingInstaller (über Shizuku). Ein normal installiertes
 * Update macht den Eintrag kaputt, deshalb übergibt die Update-Funktion die neue APK direkt an KingInstaller.
 */
object Updater {
    const val REPO_URL = "https://github.com/tbreitha/homeify"
    const val GUIDE_URL = "$REPO_URL#installation-für-android-auto"
    private const val RELEASES_URL = "https://api.github.com/repos/tbreitha/homeify/releases?per_page=30"
    private const val PLAY_STORE = "com.android.vending"
    private const val SHELL = "com.android.shell"
    private const val KING_INSTALLER = "com.example.kinginstaller"
    private const val APK_MIME = "application/vnd.android.package-archive"
    private const val PREFS = "homeify_update"
    private const val KEY_LAST_CHECK = "last_check"
    private const val KEY_SKIPPED = "skipped"
    private const val CHECK_EVERY_MS = 12 * 60 * 60 * 1000L
    private const val TIMEOUT_MS = 20_000

    // Tag „v0.1.7“ -> 7 (letzte Zahl = fortlaufende Nummer = versionCode)
    private val TAG_REV = Regex("^v\\d+\\.\\d+\\.(\\d+)$")
    private val main = Handler(Looper.getMainLooper())

    class Release(val tag: String, val rev: Int, val name: String, val notes: String, val apkUrl: String, val apkName: String, val shaUrl: String?)

    fun versionName(c: Context): String = c.packageManager.getPackageInfo(c.packageName, 0).versionName ?: "?"
    private fun installedRev(c: Context): Long = c.packageManager.getPackageInfo(c.packageName, 0).longVersionCode

    fun kingInstallerAvailable(c: Context): Boolean =
        runCatching { c.packageManager.getApplicationInfo(KING_INSTALLER, 0).enabled }.getOrDefault(false)

    /** Text zum Installationsweg (entscheidet, ob Android Auto die App bei jeder Verbindung zeigt). */
    fun sourceText(c: Context): String {
        val info = runCatching { c.packageManager.getInstallSourceInfo(c.packageName) }.getOrNull()
        return when {
            info == null -> c.getString(R.string.source_unknown)
            info.installingPackageName == PLAY_STORE && info.initiatingPackageName != SHELL -> c.getString(R.string.source_ok)
            !kingInstallerAvailable(c) -> c.getString(R.string.source_no_king)
            else -> c.getString(R.string.source_wrong)
        }
    }

    fun openGuide(c: Context) {
        runCatching { c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GUIDE_URL))) }
    }

    private fun latest(): Release? {
        val array = JSONArray(String(get(RELEASES_URL), Charsets.UTF_8))
        return (0 until array.length()).map { array.getJSONObject(it) }
            .filter { !it.optBoolean("draft") && !it.optBoolean("prerelease") }
            .mapNotNull { o ->
                val tag = o.getString("tag_name")
                val rev = TAG_REV.find(tag)?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
                val assets = o.optJSONArray("assets") ?: return@mapNotNull null
                val list = (0 until assets.length()).map { assets.getJSONObject(it) }
                val apk = list.firstOrNull { it.getString("name").endsWith(".apk") } ?: return@mapNotNull null
                val apkName = apk.getString("name")
                val sha = list.firstOrNull { it.getString("name") == "$apkName.sha256" }?.getString("browser_download_url")
                Release(tag, rev, o.optString("name", tag), o.optString("body"), apk.getString("browser_download_url"), apkName, sha)
            }
            .maxByOrNull { it.rev }
    }

    /** Im Hintergrund prüfen; [done] läuft im Hauptthread mit neuerer Version (oder null) bzw. Fehler. */
    private fun check(activity: Activity, done: (Result<Release?>) -> Unit) {
        val installed = installedRev(activity)
        Thread {
            val result = runCatching { latest()?.takeIf { it.rev > installed } }
            main.post { if (!activity.isFinishing && !activity.isDestroyed) done(result) }
        }.start()
    }

    /** Beim Start höchstens alle 12 h nachsehen und bei einer neuen (nicht übersprungenen) Version fragen. */
    fun autoCheck(activity: Activity) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(KEY_LAST_CHECK, 0) < CHECK_EVERY_MS) return
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply()
        check(activity) { r ->
            val release = r.getOrNull() ?: return@check
            if (prefs.getInt(KEY_SKIPPED, 0) >= release.rev) return@check
            offer(activity, release, allowSkip = true)
        }
    }

    /** Von Hand: nachsehen und das Ergebnis immer melden. */
    fun manualCheck(activity: Activity) {
        Toast.makeText(activity, R.string.update_checking, Toast.LENGTH_SHORT).show()
        check(activity) { r ->
            r.onFailure {
                Toast.makeText(activity, activity.getString(R.string.update_offline, it.message ?: it.javaClass.simpleName), Toast.LENGTH_LONG).show()
            }.onSuccess { release ->
                if (release == null) {
                    Toast.makeText(activity, activity.getString(R.string.update_current, versionName(activity)), Toast.LENGTH_LONG).show()
                } else {
                    offer(activity, release, allowSkip = false)
                }
            }
        }
    }

    private fun offer(activity: Activity, release: Release, allowSkip: Boolean) {
        val notes = release.notes.replace(Regex("[*`#>]"), "").trim().take(1500)
        val king = kingInstallerAvailable(activity)
        AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.update_title, release.name))
            .setMessage(
                activity.getString(R.string.update_installed, versionName(activity)) + "\n\n" + notes + "\n\n" +
                    activity.getString(if (king) R.string.update_via_king else R.string.update_via_normal),
            )
            .setPositiveButton(if (king) R.string.update_install_king else R.string.update_install) { _, _ -> download(activity, release) }
            .apply {
                if (allowSkip) {
                    setNeutralButton(R.string.update_skip) { _, _ ->
                        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_SKIPPED, release.rev).apply()
                    }
                }
            }
            .setNegativeButton(R.string.update_later, null)
            .show()
    }

    private fun download(activity: Activity, release: Release) {
        Toast.makeText(activity, activity.getString(R.string.update_loading, release.apkName), Toast.LENGTH_LONG).show()
        Thread {
            val result = runCatching { fetchApk(activity, release) }
            main.post {
                if (activity.isFinishing || activity.isDestroyed) return@post
                result.onSuccess { install(activity, it) }.onFailure {
                    AlertDialog.Builder(activity).setTitle(R.string.update_failed).setMessage(it.message ?: it.javaClass.simpleName)
                        .setPositiveButton(android.R.string.ok, null).show()
                }
            }
        }.start()
    }

    private fun fetchApk(c: Context, release: Release): File {
        val dir = File(c.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, release.apkName)
        val digest = MessageDigest.getInstance("SHA-256")
        open(release.apkUrl).use { input ->
            file.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                    out.write(buffer, 0, n)
                }
            }
        }
        release.shaUrl?.let { url ->
            val expected = String(get(url), Charsets.UTF_8).trim().substringBefore(' ').lowercase()
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (expected.length == 64 && expected != actual) {
                file.delete()
                error(c.getString(R.string.update_checksum))
            }
        }
        return file
    }

    /** APK an KingInstaller übergeben; ohne KingInstaller mit dem normalen Paketinstaller von Android. */
    private fun install(activity: Activity, file: File) {
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.files", file)
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, APK_MIME).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val handlers = activity.packageManager.queryIntentActivities(intent, 0)
        val king = handlers.firstOrNull { it.activityInfo.packageName.contains("kinginstaller", ignoreCase = true) }
        if (king != null) {
            try {
                activity.startActivity(Intent(intent).setClassName(king.activityInfo.packageName, king.activityInfo.name))
                return
            } catch (_: ActivityNotFoundException) {
            }
        }
        if (kingInstallerAvailable(activity)) {
            // KingInstaller da, nimmt die Datei aber nicht an -> nicht still normal installieren (App verschwände aus dem Auto)
            AlertDialog.Builder(activity).setTitle(R.string.update_failed).setMessage(R.string.update_king_failed)
                .setPositiveButton(android.R.string.ok, null).show()
            return
        }
        val system = handlers.map { it.activityInfo.packageName }.firstOrNull { it.contains("packageinstaller") }
        runCatching { activity.startActivity(Intent(intent).setPackage(system)) }.onFailure {
            AlertDialog.Builder(activity).setTitle(R.string.update_failed).setMessage(it.message)
                .setPositiveButton(android.R.string.ok, null).show()
        }
    }

    private fun open(address: String): InputStream {
        var url = URL(address)
        repeat(6) {
            val c = url.openConnection() as HttpURLConnection
            c.connectTimeout = TIMEOUT_MS
            c.readTimeout = TIMEOUT_MS
            c.instanceFollowRedirects = false
            c.setRequestProperty("User-Agent", "Homeify")
            c.setRequestProperty("Accept", "application/vnd.github+json, application/octet-stream, */*")
            val code = c.responseCode
            if (code in 300..399) {
                val location = c.getHeaderField("Location")
                c.disconnect()
                url = URL(url, location ?: error("Weiterleitung ohne Ziel"))
                return@repeat
            }
            if (code !in 200..299) {
                c.disconnect()
                error("HTTP $code")
            }
            return c.inputStream
        }
        error("Zu viele Weiterleitungen")
    }

    private fun get(address: String): ByteArray = open(address).use { it.readBytes() }
}
