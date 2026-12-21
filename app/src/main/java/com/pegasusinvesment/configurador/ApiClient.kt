package com.pegasusinvesment.configurador

import android.content.Context
import timber.log.Timber
import java.net.URL

/**
 * Cliente simple para obtener URL del APK desde pegasus-wallet-api
 */
object ApiClient {

    // Cambiar según el ambiente (dev/prod)
    private const val BASE_URL = "https://api.pegasusinvestment.com"
    private const val ENDPOINT = "/api/v1/app-files/app-android"

    suspend fun fetchMdmApkUrl(): String? = try {
        val conn = URL("$BASE_URL$ENDPOINT").openConnection()
        conn.connectTimeout = 10_000
        conn.readTimeout = 30_000
        conn.connect()

        conn.getInputStream().bufferedReader().use { reader ->
            val json = reader.readText()
            // Parse JSON: {"url": "https://..."}
            val urlMatch = Regex("\"url\"\\s*:\\s*\"([^\"]+)\"").find(json)
            urlMatch?.groupValues?.get(1)?.also {
                Timber.d("APK URL from API: $it")
            }
        }
    } catch (e: Exception) {
        Timber.e(e, "Error fetching APK URL from $ENDPOINT")
        null
    }
}
