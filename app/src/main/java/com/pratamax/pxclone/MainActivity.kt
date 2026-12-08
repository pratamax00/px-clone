package com.pratamax.pxclone

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.pratamax.pxclone.core.engine.ShortcutHelper
import com.pratamax.pxclone.core.engine.VirtualContainerEngine
import com.pratamax.pxclone.core.security.BiometricLockHelper
import com.pratamax.pxclone.core.storage.PxStore
import com.pratamax.pxclone.core.updater.GitHubUpdater
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.ui.PxCloneApp

class MainActivity : FragmentActivity() {

    private lateinit var store: PxStore
    private lateinit var virtualEngine: VirtualContainerEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        enableHighestRefreshRate()

        val appCtx = applicationContext
        val repository = AppRepository(appCtx)
        store = PxStore(appCtx)
        val updater = GitHubUpdater(appCtx)
        Thread { updater.cleanupCachedUpdates() }.start()
        virtualEngine = VirtualContainerEngine(appCtx)

        if (handleShortcutLaunch(intent)) {
            return
        }

        setContent {
            PxCloneApp(
                repository = repository,
                store = store,
                updater = updater,
                virtualEngine = virtualEngine
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShortcutLaunch(intent)
    }

    private fun handleShortcutLaunch(launchIntent: Intent?): Boolean {
        if (launchIntent?.action != ShortcutHelper.ACTION_LAUNCH_CLONE) return false
        val pkg = launchIntent.getStringExtra(ShortcutHelper.EXTRA_PKG) ?: return false
        val uid = launchIntent.getIntExtra(ShortcutHelper.EXTRA_UID, 0)
        val label = launchIntent.getStringExtra(ShortcutHelper.EXTRA_LABEL) ?: pkg

        val meta = store.load().cloneMeta["$pkg#$uid"]
        val doLaunch = {
            val ok = virtualEngine.launchClone(pkg, uid)
            if (!ok) {
                Toast.makeText(this, "Gagal membuka $label", Toast.LENGTH_SHORT).show()
            }
            moveTaskToBack(true)
            Unit
        }

        if (meta?.isLocked == true) {
            BiometricLockHelper.authenticate(
                activity = this,
                title = "Buka $label",
                subtitle = "Verifikasi sidik jari atau PIN untuk membuka klon terkunci",
                onSuccess = { doLaunch() },
                onError = { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() }
            )
        } else {
            doLaunch()
        }
        return false
    }

    private fun enableHighestRefreshRate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val activeDisplay = display ?: return
                val currentMode = activeDisplay.mode
                val bestMode = activeDisplay.supportedModes
                    .filter {
                        it.physicalWidth == currentMode.physicalWidth &&
                            it.physicalHeight == currentMode.physicalHeight
                    }
                    .maxByOrNull { it.refreshRate }
                    ?: currentMode

                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = bestMode.modeId
                }
            }
        } catch (_: Exception) {
            // Fallback to system default refresh rate
        }
    }
}
