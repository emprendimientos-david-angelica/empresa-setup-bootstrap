package com.pegasusinvesment.configurador

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import timber.log.Timber
import java.io.File
import java.net.URL

/**
 * Descarga e instala el APK del MDM (controlflota.work) desde una URL.
 * Uso: MdmInstaller.downloadAndInstall(context, "https://...")
 */
object MdmInstaller {

    fun downloadAndInstall(context: Context, apkUrl: String) {
        Thread {
            try {
                val apkFile = File(context.cacheDir, "mdm_agent.apk")
                downloadApk(apkUrl, apkFile)
                installApk(context, apkFile)
            } catch (e: Exception) {
                Timber.e(e, "Error descargando/instalando MDM desde $apkUrl")
            }
        }.apply { isDaemon = true }.start()
    }

    private fun downloadApk(url: String, dest: File) {
        val conn = URL(url).openConnection()
        conn.connectTimeout = 15_000
        conn.readTimeout = 60_000
        conn.connect()

        conn.getInputStream().use { input ->
            dest.outputStream().use { output ->
                input.copyTo(output, bufferSize = 65_536)
            }
        }
    }

    private fun installApk(context: Context, apkFile: File) {
        val pi = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        }

        val sessionId = pi.createSession(params)
        pi.openSession(sessionId).use { session ->
            apkFile.inputStream().use { fis ->
                session.openWrite("mdm.apk", 0, apkFile.length()).use { out ->
                    fis.copyTo(out, bufferSize = 65_536)
                    session.fsync(out)
                }
            }
            val callbackIntent = Intent(context, InstallReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context, sessionId, callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            session.commit(pending.intentSender)
        }
    }
}
