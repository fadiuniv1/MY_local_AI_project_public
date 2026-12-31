package com.example.mylocalai.data.remote

import com.example.mylocalai.BuildConfig
import okhttp3.ConnectionPool
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    /**
     * Send the bridge token only to loopback, private networks, Tailscale hosts,
     * or HTTPS endpoints. A cleartext request to a mistyped public host would
     * otherwise leak a token that is embedded in the APK at build time.
     */
    internal fun tokenAllowedFor(url: HttpUrl): Boolean {
        if (url.isHttps) return true
        val host = url.host.lowercase()
        if (host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "[::1]") return true
        if (host.endsWith(".ts.net")) return true
        if (host.startsWith("fd7a:115c:a1e0")) return true
        val octets = host.split('.').map { it.toIntOrNull() ?: return false }
        if (octets.size != 4 || octets.any { it !in 0..255 }) return false
        return when {
            octets[0] == 10 -> true
            octets[0] == 127 -> true
            octets[0] == 192 && octets[1] == 168 -> true
            octets[0] == 172 && octets[1] in 16..31 -> true
            octets[0] == 100 && octets[1] in 64..127 -> true
            else -> false
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .readTimeout(10, TimeUnit.MINUTES)
            // Drop idle sockets before the bridge's 5s keep-alive closes them;
            // reusing a closed socket surfaces as "unexpected end of stream".
            .connectionPool(ConnectionPool(5, 4, TimeUnit.SECONDS))
            // A timed out command may already have executed remotely; never replay POSTs.
            .retryOnConnectionFailure(false)
            .addInterceptor { chain ->
                val request = chain.request()
                val builder = request.newBuilder()
                    .header("User-Agent", "MYlocalAI/${BuildConfig.VERSION_NAME} (Android)")
                if (BuildConfig.BRIDGE_TOKEN.isNotBlank() && tokenAllowedFor(request.url)) {
                    builder.header("X-Bridge-Token", BuildConfig.BRIDGE_TOKEN)
                }
                chain.proceed(builder.build())
            }
            .build()
    }

    /** Returns the bridge token for direct OkHttp callers (e.g. pairing), only for allowed hosts. */
    fun tokenFor(rawUrl: String): String? {
        val url = rawUrl.toHttpUrlOrNull() ?: return null
        return BuildConfig.BRIDGE_TOKEN.takeIf { it.isNotBlank() && tokenAllowedFor(url) }
    }

    val apiService: ApiService by lazy { createApiService(BuildConfig.REMOTE_API_BASE_URL) }

    fun createApiService(baseUrl: String): ApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl.trimEnd('/') + "/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
