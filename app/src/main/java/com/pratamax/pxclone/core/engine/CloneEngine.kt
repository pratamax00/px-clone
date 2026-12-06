package com.pratamax.pxclone.core.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CloneRequest(
    val sourcePackageName: String,
    val sourceApkPath: String,
    val customLabel: String,
    val cloneCount: Int,
    val allowScreenshotPatch: Boolean = false
)

object DiagnosticLogger {
    private val entries = ArrayDeque<String>(60)
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    @Synchronized
    fun log(tag: String, message: String) {
        if (entries.size >= 60) entries.removeFirst()
        entries.addLast("[${timeFmt.format(Date())}] [$tag] $message")
    }

    @Synchronized
    fun dump(): String = if (entries.isEmpty()) {
        "Belum ada log diagnostik."
    } else {
        entries.joinToString("\n")
    }

    @Synchronized
    fun clear() = entries.clear()
}

class AppSystemActions(private val context: Context) {
    fun launchApp(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        DiagnosticLogger.log("LAUNCH", "Membuka $packageName")
        return true
    }

    fun openAppStorageSettings(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun requestUninstall(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        DiagnosticLogger.log("UNINSTALL", "Meminta hapus $packageName")
    }
}
