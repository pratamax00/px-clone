package com.pratamax.pxclone.core.engine

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.pratamax.pxclone.MainActivity
import com.pratamax.pxclone.R

object ShortcutHelper {
    const val ACTION_LAUNCH_CLONE = "com.pratamax.pxclone.ACTION_LAUNCH_CLONE"
    const val EXTRA_PKG = "px_launch_pkg"
    const val EXTRA_UID = "px_launch_uid"
    const val EXTRA_LABEL = "px_launch_label"

    fun pinCloneShortcut(
        context: Context,
        packageName: String,
        userId: Int,
        displayName: String,
        cloneNumber: Int
    ): Result<Unit> = runCatching {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            throw IllegalStateException("Launcher HP tidak mendukung pintasan layar utama.")
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_LAUNCH_CLONE
            putExtra(EXTRA_PKG, packageName)
            putExtra(EXTRA_UID, userId)
            putExtra(EXTRA_LABEL, displayName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val iconCompat = runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                Bitmap.createScaledBitmap(drawable.bitmap, 192, 192, true)
            } else {
                Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888).also { b ->
                    val c = Canvas(b)
                    drawable.setBounds(0, 0, c.width, c.height)
                    drawable.draw(c)
                }
            }
            IconCompat.createWithBitmap(bmp)
        }.getOrElse {
            IconCompat.createWithResource(context, R.mipmap.ic_launcher)
        }

        val shortcutId = "pxclone_${packageName}_$userId"
        val label = if (cloneNumber > 1) "$displayName #$cloneNumber" else displayName

        val info = ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(label)
            .setLongLabel("$label (PX-Clone)")
            .setIcon(iconCompat)
            .setIntent(launchIntent)
            .build()

        val ok = ShortcutManagerCompat.requestPinShortcut(context, info, null)
        if (!ok) {
            throw IllegalStateException("Gagal membuat pintasan di layar utama.")
        }
        DiagnosticLogger.log("SHORTCUT", "Pintasan dibuat untuk $label (slot #$userId)")
    }
}
