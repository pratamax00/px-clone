package com.pratamax.pxclone.core.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import com.android.apksig.ApkSigner
import com.pratamax.pxclone.data.InstalledAppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.FilterOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

@Immutable
data class ClonePipelineState(
    val stepIndex: Int, // 0=Extract, 1=Patch, 2=Sign, 3=Ready
    val progress: Float,
    val statusText: String,
    val targetPackage: String,
    val currentBatchIndex: Int = 1,
    val totalBatchCount: Int = 1,
    val outputApkFiles: List<File> = emptyList(),
    val errorMessage: String? = null
)

class StaticApkCloner(
    private val context: Context,
    private val keystoreManager: LocalKeystoreManager
) {
    suspend fun cloneSingleApk(
        sourceApkFile: File,
        originalPackage: String,
        originalLabel: String,
        newPackageName: String,
        customLabel: String,
        batchIndex: Int = 1,
        batchTotal: Int = 1,
        onProgress: (ClonePipelineState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val workDir = File(context.cacheDir, "clones").apply { mkdirs() }
            val unsignedApk = File(workDir, "${newPackageName}_unsigned.apk")
            val signedApk = File(workDir, "${newPackageName}.apk")
            if (unsignedApk.exists()) unsignedApk.delete()
            if (signedApk.exists()) signedApk.delete()

            onProgress(
                ClonePipelineState(
                    stepIndex = 0,
                    progress = 0.15f,
                    statusText = "Mengekstrak & memeriksa berkas APK...",
                    targetPackage = newPackageName,
                    currentBatchIndex = batchIndex,
                    totalBatchCount = batchTotal
                )
            )
            require(sourceApkFile.exists() && sourceApkFile.length() > 0) {
                "Berkas APK sumber tidak dapat dibaca (${sourceApkFile.name})."
            }

            onProgress(
                ClonePipelineState(
                    stepIndex = 1,
                    progress = 0.42f,
                    statusText = "Memodifikasi AndroidManifest.xml & alignment...",
                    targetPackage = newPackageName,
                    currentBatchIndex = batchIndex,
                    totalBatchCount = batchTotal
                )
            )

            repackAndAlignApk(
                sourceApk = sourceApkFile,
                destUnsignedApk = unsignedApk,
                originalPackage = originalPackage,
                newPackage = newPackageName,
                originalLabel = originalLabel,
                customLabel = customLabel
            )

            onProgress(
                ClonePipelineState(
                    stepIndex = 2,
                    progress = 0.78f,
                    statusText = "Menandatangani APK (Scheme v1/v2/v3)...",
                    targetPackage = newPackageName,
                    currentBatchIndex = batchIndex,
                    totalBatchCount = batchTotal
                )
            )

            val material = keystoreManager.getOrCreateSigningMaterial()
            val signerConfig = ApkSigner.SignerConfig.Builder(
                "PXCLONE",
                material.privateKey,
                listOf(material.certificate)
            ).build()

            ApkSigner.Builder(listOf(signerConfig))
                .setInputApk(unsignedApk)
                .setOutputApk(signedApk)
                .setV1SigningEnabled(true)
                .setV2SigningEnabled(true)
                .setV3SigningEnabled(true)
                .build()
                .sign()

            unsignedApk.delete()
            DiagnosticLogger.log("CLONER", "Berhasil build & sign $newPackageName (${signedApk.length() / 1024} KB)")

            onProgress(
                ClonePipelineState(
                    stepIndex = 3,
                    progress = 1.0f,
                    statusText = "APK siap dipasang!",
                    targetPackage = newPackageName,
                    currentBatchIndex = batchIndex,
                    totalBatchCount = batchTotal,
                    outputApkFiles = listOf(signedApk)
                )
            )
            signedApk
        }
    }

    suspend fun copyExternalApkToCache(uri: Uri): Result<InstalledAppItem> = withContext(Dispatchers.IO) {
        runCatching {
            val workDir = File(context.cacheDir, "clones").apply { mkdirs() }
            val imported = File(workDir, "imported_${System.currentTimeMillis()}.apk")
            context.contentResolver.openInputStream(uri)?.use { input ->
                imported.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Gagal membaca berkas .apk dari penyimpanan.")

            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val pkgInfo = pm.getPackageArchiveInfo(imported.absolutePath, 0)
                ?: error("Berkas bukan APK Android yang valid.")
            val appInfo = pkgInfo.applicationInfo
            val label = if (appInfo != null) {
                appInfo.sourceDir = imported.absolutePath
                appInfo.publicSourceDir = imported.absolutePath
                pm.getApplicationLabel(appInfo)?.toString()?.ifBlank { pkgInfo.packageName } ?: pkgInfo.packageName
            } else {
                pkgInfo.packageName
            }

            InstalledAppItem(
                packageName = pkgInfo.packageName,
                label = label,
                versionName = pkgInfo.versionName ?: "1.0",
                sourceApkPath = imported.absolutePath,
                apkSizeMb = imported.length() / (1024f * 1024f),
                isSystemApp = false,
                hasSplitApks = false,
                isPxClone = false
            )
        }
    }

    fun installApk(apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        DiagnosticLogger.log("INSTALL", "Memicu pemasang Android untuk ${apkFile.name}")
    }

    private fun repackAndAlignApk(
        sourceApk: File,
        destUnsignedApk: File,
        originalPackage: String,
        newPackage: String,
        originalLabel: String,
        customLabel: String
    ) {
        ZipFile(sourceApk).use { zipIn ->
            val countingOut = CountingOutputStream(BufferedOutputStream(FileOutputStream(destUnsignedApk)))
            ZipOutputStream(countingOut).use { zipOut ->
                val entries = zipIn.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name

                    // Skip existing signature files; ApkSigner will generate fresh v1/v2/v3 signatures
                    if (isSignatureFile(name)) continue
                    if (entry.isDirectory) continue

                    val rawBytes = if (name == "AndroidManifest.xml") {
                        val origXml = zipIn.getInputStream(entry).use { it.readBytes() }
                        AxmlManifestPatcher.patchPackageName(
                            axmlBytes = origXml,
                            originalPackage = originalPackage,
                            newPackage = newPackage,
                            customLabel = customLabel,
                            originalLabel = originalLabel
                        )
                    } else {
                        zipIn.getInputStream(entry).use { it.readBytes() }
                    }

                    val mustStoreUncompressed = name == "resources.arsc" ||
                        name.endsWith(".so") ||
                        entry.method == ZipEntry.STORED

                    val outEntry = ZipEntry(name)
                    if (mustStoreUncompressed) {
                        outEntry.method = ZipEntry.STORED
                        outEntry.size = rawBytes.size.toLong()
                        outEntry.compressedSize = rawBytes.size.toLong()
                        val crc = CRC32().apply { update(rawBytes) }
                        outEntry.crc = crc.value

                        // Ensure 4-byte alignment for resources.arsc and 16KB page alignment for .so (Android 15/16)
                        val align = if (name.endsWith(".so")) 16384L else 4L
                        val nameLen = name.toByteArray(StandardCharsets.UTF_8).size
                        val headerBase = 30L + nameLen
                        val currentOffset = countingOut.count + headerBase
                        val remainder = currentOffset % align
                        if (remainder != 0L) {
                            val pad = (align - remainder).toInt()
                            outEntry.extra = ByteArray(pad)
                        }
                    } else {
                        outEntry.method = ZipEntry.DEFLATED
                    }

                    zipOut.putNextEntry(outEntry)
                    zipOut.write(rawBytes)
                    zipOut.closeEntry()
                }
            }
        }
    }

    private fun isSignatureFile(name: String): Boolean {
        val upper = name.uppercase()
        if (!upper.startsWith("META-INF/")) return false
        return upper == "META-INF/MANIFEST.MF" ||
            upper.endsWith(".SF") ||
            upper.endsWith(".RSA") ||
            upper.endsWith(".DSA") ||
            upper.endsWith(".EC")
    }

    private class CountingOutputStream(out: OutputStream) : FilterOutputStream(out) {
        var count: Long = 0L
            private set

        override fun write(b: Int) {
            out.write(b)
            count++
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            out.write(b, off, len)
            count += len
        }
    }
}
