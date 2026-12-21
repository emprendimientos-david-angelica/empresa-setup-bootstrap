package com.pegasusinvesment.configurador

import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class SetupActivity : AppCompatActivity() {

    private val CONFIG_URL = "https://api.pegasusinvestment.com/api/v1/app-files/app-android"

    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnStart: Button
    private val ui = Handler(Looper.getMainLooper())
    private var currentApkUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        tvStatus  = findViewById(R.id.tvStatus)
        progressBar = findViewById(R.id.progressBar)
        btnStart  = findViewById(R.id.btnStart)

        btnStart.setOnClickListener {
            btnStart.visibility = View.GONE
            progressBar.visibility = View.VISIBLE
            startSetup()
        }
    }

    private fun startSetup() {
        Thread {
            try {
                setStatus("Verificando configuracion...")
                val config = fetchConfig(CONFIG_URL)
                currentApkUrl = config.getString("url")
                val version = config.optString("version", "1.0")

                setStatus("Preparando instalacion v$version...")

                // Usar MdmInstaller en lugar de Intent.ACTION_VIEW
                // MdmInstaller maneja descarga + instalación automática
                MdmInstaller.downloadAndInstall(this@SetupActivity, currentApkUrl!!)
                setStatus("Instalacion en progreso...")

            } catch (e: Exception) {
                setStatus("Error: ${e.message}\n\nVerifica tu conexion e intenta de nuevo.")
                ui.post { btnStart.visibility = View.VISIBLE; progressBar.visibility = View.GONE }
            }
        }.apply { isDaemon = true }.start()
    }

    private fun fetchConfig(url: String): JSONObject {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        return JSONObject(conn.inputStream.bufferedReader().readText())
    }

    private fun downloadFile(url: String, dest: File, onProgress: (Int) -> Unit) {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        val total = conn.contentLength.toLong()
        conn.inputStream.use { input ->
            FileOutputStream(dest).use { out ->
                val buf = ByteArray(8192)
                var downloaded = 0L
                var n: Int
                while (input.read(buf).also { n = it } != -1) {
                    out.write(buf, 0, n)
                    downloaded += n
                    if (total > 0) onProgress(((downloaded * 100) / total).toInt())
                }
            }
        }
    }

    private fun installApk(file: File) {
        val uri: Uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        setStatus("Abriendo instalador...")
        startActivity(intent)
    }

    private fun setStatus(msg: String) = ui.post { tvStatus.text = msg }
}
