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

    // Token se obtiene desde SharedPreferences o variable global
    var authToken: String? = null

    suspend fun fetchMdmApkUrl(): String? = try {
        val conn = URL("$BASE_URL$ENDPOINT").openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 30_000

        // Agregar header de autenticación si existe token
        authToken?.let { token ->
            conn.setRequestProperty("Authorization", "Bearer $token")
        }

        val responseCode = conn.responseCode
        Timber.d("API Response: $responseCode")

        if (responseCode == 200) {
            conn.getInputStream().bufferedReader().use { reader ->
                val json = reader.readText()
                Timber.d("API Response JSON: $json")
                // Parse JSON: {"url": "https://..."}
                val urlMatch = Regex("\"url\"\\s*:\\s*\"([^\"]+)\"").find(json)
                urlMatch?.groupValues?.get(1)?.also {
                    Timber.d("✓ APK URL from API: $it")
                }
            }
        } else {
            Timber.e("API Error: $responseCode")
            null
        }
    } catch (e: Exception) {
        Timber.e(e, "Error fetching APK URL from $ENDPOINT")
        null
    }
}
