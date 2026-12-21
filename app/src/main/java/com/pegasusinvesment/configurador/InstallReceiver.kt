package com.pegasusinvesment.configurador

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import timber.log.Timber

/**
 * Recibe el resultado de la instalación del APK del MDM.
 * - STATUS_SUCCESS: lanza la app MDM automáticamente
 * - STATUS_PENDING_USER_ACTION: Android muestra su propio diálogo (API < 31)
 */
class InstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -1)
        when (status) {
            PackageInstaller.STATUS_SUCCESS -> {
                Timber.i("MDM instalado exitosamente")
                launchMdm(context)
            }
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                Timber.i("Esperando confirmación del usuario")
                val confirmIntent = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(confirmIntent)
                }
            }
            else -> {
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                Timber.w("Error instalando MDM: $msg")
            }
        }
    }

    private fun launchMdm(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage("com.controlflota.work")
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
