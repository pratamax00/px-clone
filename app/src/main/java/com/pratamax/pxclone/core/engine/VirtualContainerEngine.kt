package com.pratamax.pxclone.core.engine

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import com.pratamax.pxclone.data.InstalledAppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.niunaijun.blackbox.BlackBoxCore
import java.io.File

@Immutable
data class VirtualCloneItem(
    val packageName: String,
    val userId: Int,
    val cloneNumber: Int,
    val label: String,
    val isRunning: Boolean
) {
    /** Unique stable key per clone instance across all virtual users */
    val instanceKey: String get() = "$packageName#$userId"
}

class VirtualContainerEngine(private val context: Context) {

    suspend fun listClones(): List<VirtualCloneItem> = withContext(Dispatchers.IO) {
        val core = BlackBoxCore.get()
        val pm = context.packageManager

        val userIds = runCatching { core.users.map { it.id } }
            .getOrDefault(emptyList())
            .ifEmpty { listOf(0) }
            .sorted()

        val perPackageCounter = mutableMapOf<String, Int>()
        val result = mutableListOf<VirtualCloneItem>()

        for (uid in userIds) {
            val apps = runCatching { core.getInstalledApplications(0, uid) }.getOrDefault(emptyList())
            for (appInfo in apps) {
                val pkg = appInfo.packageName ?: continue
                val nextNum = (perPackageCounter[pkg] ?: 0) + 1
                perPackageCounter[pkg] = nextNum

                val label = runCatching {
                    pm.getApplicationLabel(appInfo)?.toString()?.trim()?.ifEmpty { pkg } ?: pkg
                }.getOrElse { pkg }

                val running = runCatching {
                    BlackBoxCore.isRunningApplication(pkg, uid)
                }.getOrDefault(false)

                result.add(
                    VirtualCloneItem(
                        packageName = pkg,
                        userId = uid,
                        cloneNumber = nextNum,
                        label = label,
                        isRunning = running
                    )
                )
            }
        }
        result
    }

    suspend fun cloneInstalledApp(
        packageName: String,
        count: Int
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val core = BlackBoxCore.get()
            var created = 0
            var candidateUserId = 0

            while (created < count) {
                ensureUserExists(core, candidateUserId)
                val alreadyInSlot = runCatching { core.isInstalled(packageName, candidateUserId) }.getOrDefault(false)
                if (!alreadyInSlot) {
                    val res = core.installPackageAsUser(packageName, candidateUserId)
                    if (!res.success) {
                        throw IllegalStateException(res.msg ?: "Gagal memasang $packageName ke ruang virtual #$candidateUserId")
                    }
                    created++
                    DiagnosticLogger.log("VCLONE", "Berhasil klon $packageName ke slot #$candidateUserId")
                }
                candidateUserId++
            }
            created
        }
    }

    suspend fun cloneFromApkUri(
        apkUri: Uri,
        count: Int
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val core = BlackBoxCore.get()
            val workDir = File(context.cacheDir, "imports").apply { mkdirs() }
            val tempApk = File(workDir, "import_${System.currentTimeMillis()}.apk")
            context.contentResolver.openInputStream(apkUri)?.use { input ->
                tempApk.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Tidak dapat membaca berkas .apk dari penyimpanan.")

            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val pkgInfo = pm.getPackageArchiveInfo(tempApk.absolutePath, 0)
                ?: error("Berkas bukan APK Android yang valid.")
            val pkgName = pkgInfo.packageName

            var created = 0
            var candidateUserId = 0
            while (created < count) {
                ensureUserExists(core, candidateUserId)
                val alreadyInSlot = runCatching { core.isInstalled(pkgName, candidateUserId) }.getOrDefault(false)
                if (!alreadyInSlot) {
                    val res = core.installPackageAsUser(tempApk, candidateUserId)
                    if (!res.success) {
                        throw IllegalStateException(res.msg ?: "Gagal memasang APK ke ruang virtual #$candidateUserId")
                    }
                    created++
                    DiagnosticLogger.log("VCLONE", "Berhasil impor $pkgName ke slot #$candidateUserId")
                }
                candidateUserId++
            }
            tempApk.delete()
            created
        }
    }

    suspend fun inspectExternalApk(apkUri: Uri): Result<Pair<InstalledAppItem, Uri>> = withContext(Dispatchers.IO) {
        runCatching {
            val workDir = File(context.cacheDir, "imports").apply { mkdirs() }
            val tempApk = File(workDir, "inspect_${System.currentTimeMillis()}.apk")
            context.contentResolver.openInputStream(apkUri)?.use { input ->
                tempApk.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Gagal membaca berkas .apk.")

            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val pkgInfo = pm.getPackageArchiveInfo(tempApk.absolutePath, 0)
                ?: error("Berkas bukan APK Android yang valid.")
            val appInfo = pkgInfo.applicationInfo
            val label = if (appInfo != null) {
                appInfo.sourceDir = tempApk.absolutePath
                appInfo.publicSourceDir = tempApk.absolutePath
                pm.getApplicationLabel(appInfo)?.toString()?.ifBlank { pkgInfo.packageName } ?: pkgInfo.packageName
            } else {
                pkgInfo.packageName
            }

            val item = InstalledAppItem(
                packageName = pkgInfo.packageName,
                label = label,
                versionName = pkgInfo.versionName ?: "1.0",
                sourceApkPath = tempApk.absolutePath,
                apkSizeMb = tempApk.length() / (1024f * 1024f),
                isSystemApp = false,
                hasSplitApks = false,
                isPxClone = false
            )
            tempApk.delete()
            item to apkUri
        }
    }

    fun launchClone(packageName: String, userId: Int): Boolean {
        return runCatching {
            DiagnosticLogger.log("LAUNCH", "Menjalankan $packageName (slot #$userId) secara fullscreen")
            BlackBoxCore.get().launchApk(packageName, userId)
        }.onFailure { err ->
            DiagnosticLogger.log("LAUNCH", "Gagal membuka $packageName: ${err.message}")
        }.getOrDefault(false)
    }

    suspend fun stopClone(packageName: String, userId: Int) = withContext(Dispatchers.IO) {
        runCatching {
            BlackBoxCore.get().stopPackage(packageName, userId)
            DiagnosticLogger.log("STOP", "Menghentikan $packageName (slot #$userId)")
        }
    }

    suspend fun stopAllRunning(clones: List<VirtualCloneItem>): Int = withContext(Dispatchers.IO) {
        var stopped = 0
        for (c in clones) {
            if (c.isRunning) {
                runCatching {
                    BlackBoxCore.get().stopPackage(c.packageName, c.userId)
                    stopped++
                }
            }
        }
        DiagnosticLogger.log("STOP", "Menghentikan $stopped aplikasi klon aktif.")
        stopped
    }

    suspend fun removeClone(packageName: String, userId: Int) = withContext(Dispatchers.IO) {
        runCatching {
            BlackBoxCore.get().stopPackage(packageName, userId)
            BlackBoxCore.get().uninstallPackageAsUser(packageName, userId)
            DiagnosticLogger.log("REMOVE", "Menghapus klon $packageName (slot #$userId)")
        }
    }

    private fun ensureUserExists(core: BlackBoxCore, userId: Int) {
        val exists = runCatching { core.users.any { it.id == userId } }.getOrDefault(false)
        if (!exists) {
            runCatching { core.createUser(userId) }
        }
    }
}
