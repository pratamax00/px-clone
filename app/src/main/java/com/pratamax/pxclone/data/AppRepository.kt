package com.pratamax.pxclone.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Immutable
data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val versionName: String,
    val sourceApkPath: String,
    val apkSizeMb: Float,
    val isSystemApp: Boolean,
    val hasSplitApks: Boolean,
    val isPxClone: Boolean,
    val cloneNumber: Int = 1,
    val isRunning: Boolean = false
)

class AppRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val iconCache = LruCache<String, ImageBitmap>(60)

    suspend fun loadInstalledApps(): List<InstalledAppItem> = withContext(Dispatchers.IO) {
        val packages = pm.getInstalledPackages(0)
        packages.mapNotNull { pkgInfo ->
            val appInfo = pkgInfo.applicationInfo ?: return@mapNotNull null
            if (pkgInfo.packageName == context.packageName) return@mapNotNull null

            val label = pm.getApplicationLabel(appInfo)?.toString()?.trim()
                ?.ifEmpty { pkgInfo.packageName } ?: pkgInfo.packageName
            val sourceDir = appInfo.sourceDir ?: return@mapNotNull null
            val apkSizeMb = File(sourceDir).length() / (1024f * 1024f)
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val hasSplits = !appInfo.splitSourceDirs.isNullOrEmpty()
            val isPxClone = pkgInfo.packageName.contains(".pxclone")
            val cloneNum = Regex("\\.pxclone(\\d+)$")
                .find(pkgInfo.packageName)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
                ?: 1

            InstalledAppItem(
                packageName = pkgInfo.packageName,
                label = label,
                versionName = pkgInfo.versionName ?: "1.0",
                sourceApkPath = sourceDir,
                apkSizeMb = apkSizeMb,
                isSystemApp = isSystem,
                hasSplitApks = hasSplits,
                isPxClone = isPxClone,
                cloneNumber = cloneNum,
                isRunning = false
            )
        }.sortedWith(compareBy<InstalledAppItem> { it.isSystemApp }.thenBy { it.label.lowercase() })
    }

    suspend fun loadAppIcon(packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
        synchronized(iconCache) { iconCache.get(packageName) }?.let { return@withContext it }
        runCatching {
            val drawable = pm.getApplicationIcon(packageName)
            drawable.toImageBitmap(sizePx = 96).also { bmp ->
                synchronized(iconCache) { iconCache.put(packageName, bmp) }
            }
        }.getOrNull()
    }

    private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null) {
            val scaled = Bitmap.createScaledBitmap(bitmap, sizePx, sizePx, true)
            return scaled.asImageBitmap()
        }
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bmp.asImageBitmap()
    }
}
