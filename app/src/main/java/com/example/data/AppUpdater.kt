package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkName: String?
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String, val latestTag: String) : UpdateState
    data class Available(val currentVersion: String, val release: ReleaseInfo) : UpdateState
    data class Downloading(val progress: Float, val release: ReleaseInfo) : UpdateState
    data class ReadyToInstall(val apkFile: File, val release: ReleaseInfo) : UpdateState
    data class Error(val message: String) : UpdateState
}

class AppUpdater(private val context: Context) {

    private val prefs = context.getSharedPreferences("ranah_updater", Context.MODE_PRIVATE)

    fun getRepo(): String {
        return prefs.getString("github_repo", DEFAULT_REPO)?.trim().orEmpty().ifEmpty { DEFAULT_REPO }
    }

    fun setRepo(repo: String) {
        val cleaned = repo.trim().removePrefix("https://github.com/").trim('/')
        prefs.edit().putString("github_repo", cleaned.ifEmpty { DEFAULT_REPO }).apply()
    }

    fun getCurrentVersionName(): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
    }

    suspend fun checkForUpdate(repoInput: String? = null): UpdateState = withContext(Dispatchers.IO) {
        val repo = (repoInput ?: getRepo()).trim().removePrefix("https://github.com/").trim('/')
        if (!repo.contains("/")) {
            return@withContext UpdateState.Error("Format repositori harus pemilik/nama-repo.")
        }
        val currentVersion = getCurrentVersionName()
        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$repo/releases/latest")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "RanahKultivasi-Android")
            }

            val code = connection.responseCode
            if (code == 404) {
                return@withContext UpdateState.Error(
                    "Belum ada rilis di repositori $repo. Buat tag (mis. v1.1) di GitHub untuk menerbitkan APK."
                )
            }
            if (code !in 200..299) {
                return@withContext UpdateState.Error("Gagal memeriksa pembaruan (kode HTTP $code).")
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            if (tagName.isEmpty()) {
                return@withContext UpdateState.Error("Data rilis GitHub tidak memiliki tag versi.")
            }

            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            var apkName: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "").ifBlank { null }
                        apkName = name
                        break
                    }
                }
            }

            val release = ReleaseInfo(
                tagName = tagName,
                title = json.optString("name", tagName).ifBlank { tagName },
                notes = json.optString("body", "").trim(),
                htmlUrl = json.optString("html_url", "https://github.com/$repo/releases"),
                apkDownloadUrl = apkUrl,
                apkName = apkName
            )

            if (isNewerVersion(currentVersion, tagName)) {
                UpdateState.Available(currentVersion = currentVersion, release = release)
            } else {
                UpdateState.UpToDate(currentVersion = currentVersion, latestTag = tagName)
            }
        } catch (e: Exception) {
            UpdateState.Error("Tidak bisa terhubung ke GitHub. Periksa koneksi internetmu.")
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun downloadApk(
        release: ReleaseInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val downloadUrl = release.apkDownloadUrl
            ?: return@withContext Result.failure(IllegalStateException("Rilis ini belum menyertakan file APK."))

        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val targetFile = File(dir, "Ranah-Kultivasi-update.apk")
        if (targetFile.exists()) targetFile.delete()

        var connection: HttpURLConnection? = null
        try {
            val url = URL(downloadUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "RanahKultivasi-Android")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Gagal mengunduh APK (HTTP $code)."))
            }

            val totalBytes = connection.contentLengthLong.coerceAtLeast(1L)
            var downloaded = 0L

            connection.inputStream.use { input ->
                targetFile.outputStream().use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                    }
                    output.flush()
                }
            }
            Result.success(targetFile)
        } catch (e: Exception) {
            if (targetFile.exists()) targetFile.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun installApk(apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return false
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
    }

    private fun isNewerVersion(current: String, latest: String): Boolean {
        val curParts = extractVersionParts(current)
        val latParts = extractVersionParts(latest)
        val maxLen = maxOf(curParts.size, latParts.size)
        for (i in 0 until maxLen) {
            val c = curParts.getOrElse(i) { 0 }
            val l = latParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun extractVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        return Regex("\\d+").findAll(cleaned).mapNotNull { it.value.toIntOrNull() }.toList()
    }

    companion object {
        const val DEFAULT_REPO = "Launsha/Cultivation-Realm"
    }
}
