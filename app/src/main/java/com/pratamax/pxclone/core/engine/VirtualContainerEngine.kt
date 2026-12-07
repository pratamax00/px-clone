package com.pratamax.pxclone.core.engine

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import com.pratamax.pxclone.data.InstalledAppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.core.GmsCore
import top.niunaijun.blackbox.fake.frameworks.BActivityManager
import java.io.File

@Immutable
data class VirtualCloneItem(
    val packageName: String,
    val userId: Int,
    val cloneNumber: Int,
    val label: String,
    val isRunning: Boolean,
    val hasGms: Boolean = false
) {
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
            val gmsActive = runCatching { GmsCore.isInstalledGoogleService(uid) }.getOrDefault(false)
            for (appInfo in apps) {
                val pkg = appInfo.packageName ?: continue
                if (GmsCore.isGoogleAppOrService(pkg)) continue

                val nextNum = (perPackageCounter[pkg] ?: 0) + 1
                perPackageCounter[pkg] = nextNum

                val label = runCatching {
                    pm.getApplicationLabel(appInfo)?.toString()?.trim()?.ifEmpty { pkg } ?: pkg
                }.getOrElse { pkg }

                val running = isCloneRunning(pkg, uid)

                result.add(
                    VirtualCloneItem(
                        packageName = pkg,
                        userId = uid,
                        cloneNumber = nextNum,
                        label = label,
                        isRunning = running,
                        hasGms = gmsActive
                    )
                )
            }
        }
        result
    }

    suspend fun listGmsComponents(): List<VirtualCloneItem> = withContext(Dispatchers.IO) {
        val core = BlackBoxCore.get()
        val pm = context.packageManager
        val userIds = runCatching { core.users.map { it.id } }
            .getOrDefault(emptyList())
            .ifEmpty { listOf(0) }
            .sorted()

        val result = mutableListOf<VirtualCloneItem>()
        for (uid in userIds) {
            val apps = runCatching { core.getInstalledApplications(0, uid) }.getOrDefault(emptyList())
            for (appInfo in apps) {
                val pkg = appInfo.packageName ?: continue
                if (!GmsCore.isGoogleAppOrService(pkg)) continue
                val label = runCatching {
                    pm.getApplicationLabel(appInfo)?.toString()?.trim()?.ifEmpty { pkg } ?: pkg
                }.getOrElse { pkg }
                result.add(
                    VirtualCloneItem(
                        packageName = pkg,
                        userId = uid,
                        cloneNumber = uid + 1,
                        label = label,
                        isRunning = isCloneRunning(pkg, uid)
                    )
                )
            }
        }
        result
    }

    private fun isCloneRunning(packageName: String, userId: Int): Boolean {
        return runCatching {
            val info = BActivityManager.get().getRunningAppProcesses(packageName, userId)
            !info?.mAppProcessInfoList.isNullOrEmpty()
        }.getOrDefault(false)
    }

    suspend fun cloneInstalledApp(
        packageName: String,
        count: Int,
        enableGms: Boolean = false,
        onStep: (Int, Int) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val core = BlackBoxCore.get()
            val knownUsers = runCatching { core.users.map { it.id }.toMutableSet() }
                .getOrDefault(mutableSetOf(0))

            var created = 0
            var candidateUserId = 0
            var guard = 0

            while (created < count && guard < count + 200) {
                guard++
                if (!knownUsers.contains(candidateUserId)) {
                    runCatching { core.createUser(candidateUserId) }
                    knownUsers.add(candidateUserId)
                }

                val alreadyInSlot = runCatching {
                    core.isInstalled(packageName, candidateUserId)
                }.getOrDefault(false)

                if (!alreadyInSlot) {
                    onStep(created + 1, count)
                    val res = withTimeout(15_000L) {
                        core.installPackageAsUser(packageName, candidateUserId)
                    }
                    if (!res.success) {
                        throw IllegalStateException(res.msg ?: "Gagal klon $packageName di slot #$candidateUserId")
                    }
                    if (enableGms && !isGmsInstalled(candidateUserId)) {
                        runCatching { GmsCore.installGApps(candidateUserId) }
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
        count: Int,
        enableGms: Boolean = false,
        onStep: (Int, Int) -> Unit = { _, _ -> }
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

            val knownUsers = runCatching { core.users.map { it.id }.toMutableSet() }
                .getOrDefault(mutableSetOf(0))

            var created = 0
            var candidateUserId = 0
            var guard = 0
            try {
                while (created < count && guard < count + 200) {
                    guard++
                    if (!knownUsers.contains(candidateUserId)) {
                        runCatching { core.createUser(candidateUserId) }
                        knownUsers.add(candidateUserId)
                    }
                    val alreadyInSlot = runCatching { core.isInstalled(pkgName, candidateUserId) }.getOrDefault(false)
                    if (!alreadyInSlot) {
                        onStep(created + 1, count)
                        val res = withTimeout(25_000L) {
                            core.installPackageAsUser(tempApk, candidateUserId)
                        }
                        if (!res.success) {
                            throw IllegalStateException(res.msg ?: "Gagal impor APK ke slot #$candidateUserId")
                        }
                        if (enableGms && !isGmsInstalled(candidateUserId)) {
                            runCatching { GmsCore.installGApps(candidateUserId) }
                        }
                        created++
                        DiagnosticLogger.log("VCLONE", "Berhasil impor $pkgName ke slot #$candidateUserId")
                    }
                    candidateUserId++
                }
            } finally {
                tempApk.delete()
            }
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
            DiagnosticLogger.log("LAUNCH", "Menjalankan $packageName (slot #$userId)")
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

    suspend fun reclonePackage(packageName: String, userId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val core = BlackBoxCore.get()
            runCatching { core.stopPackage(packageName, userId) }
            val res = withTimeout(20_000L) {
                core.installPackageAsUser(packageName, userId)
            }
            if (!res.success) {
                throw IllegalStateException(res.msg ?: "Gagal memperbarui klon $packageName.")
            }
            DiagnosticLogger.log("RECLONE", "Berhasil memperbarui $packageName (slot #$userId) tanpa hapus data login")
        }
    }

    fun isGmsSupported(): Boolean = runCatching { GmsCore.isSupportGms() }.getOrDefault(false)

    fun isGmsInstalled(userId: Int = 0): Boolean =
        runCatching { GmsCore.isInstalledGoogleService(userId) }.getOrDefault(false)

    suspend fun toggleGms(enable: Boolean, userId: Int = 0): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            if (enable) {
                val res = GmsCore.installGApps(userId)
                if (!res.success) {
                    throw IllegalStateException(res.msg ?: "Gagal memasang GMS di ruang virtual.")
                }
                DiagnosticLogger.log("GMS", "Google Play Services dipasang untuk slot #$userId")
                true
            } else {
                GmsCore.uninstallGApps(userId)
                DiagnosticLogger.log("GMS", "Google Play Services dihapus dari slot #$userId")
                false
            }
        }
    }
}
