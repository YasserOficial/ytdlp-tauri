package com.ytdlp.gui.util

import android.content.Context
import android.os.Build
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Versão nova do próprio app, lida da última release do GitHub.
 * [apkUrl] é o APK certo para o aparelho (arm64 ou universal); se a release
 * não tiver APK, fica vazio e o aviso abre a página da versão.
 */
data class AppUpdate(
    val current: String,
    val latest: String,
    val notes: String,
    val apkUrl: String,
    val pageUrl: String
)

/**
 * Mesmas regras do desktop: confere no máximo uma vez por dia, "Agora não"
 * pula a versão, e os avisos podem ser desligados e ligados de novo.
 * Sem internet ou com o GitHub fora do ar, devolve null e nada aparece.
 */
object AppUpdateChecker {
    private const val PREFS = "app_update"
    private const val KEY_DISABLED = "disabled"
    private const val KEY_SKIPPED = "skipped_version"
    private const val KEY_LAST_CHECK = "last_check"
    private const val ONE_DAY_MS = 24L * 60 * 60 * 1000
    private const val API = "https://api.github.com/repos/YasserOficial/ytdlp-tauri/releases/latest"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isDisabled(context: Context) = prefs(context).getBoolean(KEY_DISABLED, false)

    fun setDisabled(context: Context, disabled: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_DISABLED, disabled)
            .apply { if (!disabled) remove(KEY_LAST_CHECK) }
            .apply()
    }

    fun skip(context: Context, version: String) {
        prefs(context).edit().putString(KEY_SKIPPED, version).apply()
    }

    fun currentVersion(context: Context): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
    } catch (e: Exception) {
        ""
    }

    /** Compara "0.1.10" com "0.1.9" número a número. */
    fun isNewer(latest: String, current: String): Boolean {
        fun parse(v: String) = v.trimStart('v').split('.', '-').take(3).map { it.toIntOrNull() ?: 0 }
        val a = parse(latest)
        val b = parse(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    suspend fun check(context: Context): AppUpdate? = withContext(Dispatchers.IO) {
        if (isDisabled(context)) return@withContext null
        val p = prefs(context)
        if (System.currentTimeMillis() - p.getLong(KEY_LAST_CHECK, 0) < ONE_DAY_MS) return@withContext null

        try {
            val conn = (URL(API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("User-Agent", "ytdlp-tauri-android")
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            val body = try {
                if (conn.responseCode != 200) return@withContext null
                conn.inputStream.bufferedReader().use { it.readText() }
            } finally {
                conn.disconnect()
            }
            p.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()

            val json = JsonParser.parseString(body).asJsonObject
            val latest = json.get("tag_name")?.asString?.trimStart('v').orEmpty()
            val current = currentVersion(context)
            if (latest.isEmpty() || !isNewer(latest, current)) return@withContext null
            if (latest == p.getString(KEY_SKIPPED, null)) return@withContext null

            val assets = json.getAsJsonArray("assets")
                ?.mapNotNull { it.asJsonObject }
                ?.associate { it.get("name").asString to it.get("browser_download_url").asString }
                .orEmpty()
            val wantsArm64 = Build.SUPPORTED_ABIS.contains("arm64-v8a")
            val apkUrl = assets.entries.firstOrNull { wantsArm64 && it.key.endsWith("_android-arm64.apk") }?.value
                ?: assets.entries.firstOrNull { it.key.endsWith("_android-universal.apk") }?.value
                ?: ""

            AppUpdate(
                current = current,
                latest = latest,
                notes = json.get("body")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty(),
                apkUrl = apkUrl,
                pageUrl = json.get("html_url")?.asString.orEmpty()
            )
        } catch (e: Exception) {
            null
        }
    }
}
