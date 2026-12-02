package com.example.mylocalai.update

import android.content.Context
import com.example.mylocalai.BuildConfig
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Checks public GitHub releases for a newer build of the app itself, and
 * surfaces the Agent Bridge server's own update status. HTTPS-only, fixed
 * hosts/repos, no secrets, no auto-install.
 */
class UpdateChecker(context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    /** Result of checking for an app update. */
    sealed class AppUpdate {
        data object UpToDate : AppUpdate()
        data object CheckFailed : AppUpdate()
        data class Available(
            val version: String,
            val notes: String,
            val downloadUrl: String?,
            val releaseUrl: String?,
            val publishedAt: String?,
        ) : AppUpdate()
    }

    /** Result of asking the bridge about its own update status. */
    data class ServerUpdate(
        val currentVersion: String,
        val latestVersion: String?,
        val updateAvailable: Boolean,
        val checked: Boolean,
    )

    suspend fun checkAppUpdate(): AppUpdate = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(APP_RELEASES_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "mylocalai-app")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching AppUpdate.CheckFailed
                val body = response.body?.string().orEmpty()
                val release = gson.fromJson(body, GitHubRelease::class.java)
                    ?: return@runCatching AppUpdate.CheckFailed
                val tag = release.tag_name.orEmpty()
                val download = release.assets
                    ?.firstOrNull { it.name?.endsWith(".apk", ignoreCase = true) == true }
                    ?.browser_download_url
                if (VersionCompare.isNewer(tag, BuildConfig.VERSION_NAME)) {
                    AppUpdate.Available(
                        version = VersionCompare.normalize(tag),
                        notes = release.body.orEmpty(),
                        downloadUrl = download,
                        releaseUrl = release.html_url,
                        publishedAt = release.published_at,
                    )
                } else {
                    AppUpdate.UpToDate
                }
            }
        }.getOrElse { AppUpdate.CheckFailed }
    }

    suspend fun checkServerUpdate(baseUrl: String): ServerUpdate = withContext(Dispatchers.IO) {
        runCatching {
            val clean = baseUrl.trim().removeSuffix("/")
            // Ask the bridge; it checks its own repo. Falls back to /api/version.
            val req = Request.Builder()
                .url("$clean/api/update/check")
                .header("User-Agent", "mylocalai-app")
                .build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val body = response.body?.string().orEmpty()
                gson.fromJson(body, ServerUpdateResponse::class.java)
            }
        }.getOrNull()?.let { r ->
            ServerUpdate(
                currentVersion = r.current_version.orEmpty(),
                latestVersion = r.latest_version,
                updateAvailable = r.update_available,
                checked = r.checked,
            )
        } ?: ServerUpdate(currentVersion = "", latestVersion = null, updateAvailable = false, checked = false)
    }

    // --- GitHub release JSON shape (only what we need) -------------------
    private data class GitHubRelease(
        val tag_name: String? = null,
        val name: String? = null,
        val body: String? = null,
        val html_url: String? = null,
        val published_at: String? = null,
        val assets: List<GitHubAsset>? = null,
    )

    private data class GitHubAsset(
        val name: String? = null,
        val browser_download_url: String? = null,
    )

    private data class ServerUpdateResponse(
        val current_version: String? = null,
        val latest_version: String? = null,
        val update_available: Boolean = false,
        val checked: Boolean = false,
    )

    companion object {
        const val APP_RELEASES_URL =
            "https://api.github.com/repos/fadiuniv1/MY_local_AI_project_public/releases/latest"
    }
}
