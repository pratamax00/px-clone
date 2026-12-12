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
import top.niunaijun.blackbox.core.env.BEnvironment
import top.niunaijun.blackbox.fake.frameworks.BActivityManager
import java.io.File
import java.util.Locale

@Immutable
data class CloneStorageInfo(
    val dataBytes: Long = 0L,
    val cacheBytes: Long = 0L
) {
    val totalBytes: Long get() = dataBytes + cacheBytes

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "0 B"
            val kb = bytes / 1024.0
            if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
            val mb = kb / 1024.0
            if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
            return String.format(Locale.US, "%.2f GB", mb / 1024.0)
        }
    }
}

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
    ): Result<List<Int>> = withContext(Dispatchers.IO) {
        runCatching {
            val core = BlackBoxCore.get()
            val knownUsers = runCatching { core.users.map { it.id }.toMutableSet() }
                .getOrDefault(mutableSetOf(0))

            val createdUserIds = mutableListOf<Int>()
            var candidateUserId = 0
            var guard = 0

            while (createdUserIds.size < count && guard < count + 200) {
                guard++
                if (!knownUsers.contains(candidateUserId)) {
                    runCatching { core.createUser(candidateUserId) }
                    knownUsers.add(candidateUserId)
                }

                val alreadyInSlot = runCatching {
                    core.isInstalled(packageName, candidateUserId)
                }.getOrDefault(false)

                if (!alreadyInSlot) {
                    onStep(createdUserIds.size + 1, count)
                    val res = withTimeout(15_000L) {
                        core.installPackageAsUser(packageName, candidateUserId)
                    }
                    if (!res.success) {
                        throw IllegalStateException(res.msg ?: "Gagal klon $packageName di slot #$candidateUserId")
                    }
                    if (enableGms && !isGmsInstalled(candidateUserId)) {
                        runCatching { GmsCore.installGApps(candidateUserId) }
                    }
                    createdUserIds.add(candidateUserId)
                    DiagnosticLogger.log("VCLONE", "Berhasil klon $packageName ke slot #$candidateUserId")
                }
                candidateUserId++
            }
            createdUserIds
        }
    }

    suspend fun cloneFromApkUri(
        apkUri: Uri,
        count: Int,
        enableGms: Boolean = false,
        onStep: (Int, Int) -> Unit = { _, _ -> }
    ): Result<List<Int>> = withContext(Dispatchers.IO) {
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

            val createdUserIds = mutableListOf<Int>()
            var candidateUserId = 0
            var guard = 0
            try {
                while (createdUserIds.size < count && guard < count + 200) {
                    guard++
                    if (!knownUsers.contains(candidateUserId)) {
                        runCatching { core.createUser(candidateUserId) }
                        knownUsers.add(candidateUserId)
                    }
                    val alreadyInSlot = runCatching { core.isInstalled(pkgName, candidateUserId) }.getOrDefault(false)
                    if (!alreadyInSlot) {
                        onStep(createdUserIds.size + 1, count)
                        val res = withTimeout(25_000L) {
                            core.installPackageAsUser(tempApk, candidateUserId)
                        }
                        if (!res.success) {
                            throw IllegalStateException(res.msg ?: "Gagal impor APK ke slot #$candidateUserId")
                        }
                        if (enableGms && !isGmsInstalled(candidateUserId)) {
                            runCatching { GmsCore.installGApps(candidateUserId) }
                        }
                        createdUserIds.add(candidateUserId)
                        DiagnosticLogger.log("VCLONE", "Berhasil impor $pkgName ke slot #$candidateUserId")
                    }
                    candidateUserId++
                }
            } finally {
                tempApk.delete()
            }
            createdUserIds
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

    suspend fun getCloneStorageInfo(packageName: String, userId: Int): CloneStorageInfo = withContext(Dispatchers.IO) {
        runCatching {
            val dataDir = BEnvironment.getDataDir(packageName, userId)
            val deDataDir = BEnvironment.getDeDataDir(packageName, userId)
            val extDataDir = BEnvironment.getExternalDataDir(packageName, userId)

            val virtualCacheDirs = listOf(
                BEnvironment.getDataCacheDir(packageName, userId),
                File(dataDir, "code_cache"),
                BEnvironment.getExternalDataCacheDir(packageName, userId)
            ) + collectWebViewCacheDirs(dataDir, packageName, userId, matchAllInDir = true)

            val hostWebViewCacheDirs = collectWebViewCacheDirs(context.dataDir, packageName, userId, matchAllInDir = false)

            val virtualCacheBytes = virtualCacheDirs.sumOf { dirSize(it) }
            val hostCacheBytes = hostWebViewCacheDirs.sumOf { dirSize(it) }
            val totalRaw = dirSize(dataDir) + dirSize(deDataDir) + dirSize(extDataDir)
            val dataBytes = (totalRaw - virtualCacheBytes).coerceAtLeast(0L)
            CloneStorageInfo(dataBytes = dataBytes, cacheBytes = virtualCacheBytes + hostCacheBytes)
        }.getOrDefault(CloneStorageInfo())
    }

    suspend fun clearCloneCache(packageName: String, userId: Int): Long = withContext(Dispatchers.IO) {
        runCatching {
            val dataDir = BEnvironment.getDataDir(packageName, userId)
            val cacheDirs = listOf(
                BEnvironment.getDataCacheDir(packageName, userId),
                File(dataDir, "code_cache"),
                BEnvironment.getExternalDataCacheDir(packageName, userId)
            ) + collectWebViewCacheDirs(dataDir, packageName, userId, matchAllInDir = true) +
                collectWebViewCacheDirs(context.dataDir, packageName, userId, matchAllInDir = false)

            var freed = 0L
            for (dir in cacheDirs) {
                freed += dirSize(dir)
                if (dir.name.startsWith("app_webview_") && dir.name.contains(":")) {
                    runCatching { dir.deleteRecursively() }
                } else {
                    deleteChildren(dir)
                }
            }
            DiagnosticLogger.log("STORAGE", "Cache & WebView cache $packageName (#$userId) dibersihkan (${CloneStorageInfo.formatBytes(freed)})")
            freed
        }.getOrDefault(0L)
    }

    private fun collectWebViewCacheDirs(
        rootDir: File?,
        packageName: String,
        userId: Int,
        matchAllInDir: Boolean
    ): List<File> {
        if (rootDir == null || !rootDir.exists() || !rootDir.isDirectory) return emptyList()
        val children = rootDir.listFiles() ?: return emptyList()
        val newPrefix = "app_webview_${userId}_${packageName}"
        val legacyPrefix = "app_webview_${userId}:${packageName}"
        val cacheSubNames = listOf(
            "Cache", "Code Cache", "GPUCache", "GrShaderCache", "ShaderCache",
            "Default/Cache", "Default/Code Cache", "Default/GPUCache"
        )
        val result = mutableListOf<File>()
        for (child in children) {
            if (!child.isDirectory) continue
            val name = child.name
            val matches = if (matchAllInDir) {
                name.startsWith("app_webview")
            } else {
                name.startsWith(newPrefix) || name.startsWith(legacyPrefix)
            }
            if (!matches) continue
            if (name.startsWith(legacyPrefix)) {
                result.add(child)
            } else {
                for (sub in cacheSubNames) {
                    val subDir = File(child, sub)
                    if (subDir.exists()) result.add(subDir)
                }
            }
        }
        return result
    }

    suspend fun resetCloneData(packageName: String, userId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            runCatching { BlackBoxCore.get().stopPackage(packageName, userId) }
            val dirs = listOf(
                BEnvironment.getDataDir(packageName, userId),
                BEnvironment.getDeDataDir(packageName, userId),
                BEnvironment.getExternalDataDir(packageName, userId)
            )
            for (dir in dirs) {
                deleteChildren(dir)
            }
            DiagnosticLogger.log("STORAGE", "Data klon $packageName (#$userId) direset bersih")
        }
    }

    private fun dirSize(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length()
        val children = file.listFiles() ?: return 0L
        var sum = 0L
        for (c in children) {
            sum += dirSize(c)
        }
        return sum
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists() || !dir.isDirectory) return
        val children = dir.listFiles() ?: return
        for (c in children) {
            runCatching { c.deleteRecursively() }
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
