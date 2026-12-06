package com.pratamax.pxclone

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pratamax.pxclone.core.engine.AppSystemActions
import com.pratamax.pxclone.core.engine.LocalKeystoreManager
import com.pratamax.pxclone.core.engine.StaticApkCloner
import com.pratamax.pxclone.core.storage.PxStore
import com.pratamax.pxclone.core.updater.GitHubUpdater
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.ui.PxCloneApp
import com.pratamax.pxclone.ui.theme.PxCloneTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        enableHighestRefreshRate()

        val appCtx = applicationContext
        val repository = AppRepository(appCtx)
        val store = PxStore(appCtx)
        val updater = GitHubUpdater(appCtx)
        val systemActions = AppSystemActions(appCtx)
        val cloner = StaticApkCloner(appCtx, LocalKeystoreManager(appCtx))

        setContent {
            PxCloneTheme {
                PxCloneApp(
                    repository = repository,
                    store = store,
                    updater = updater,
                    systemActions = systemActions,
                    cloner = cloner
                )
            }
        }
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
