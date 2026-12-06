package com.pratamax.pxclone

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.ui.PxCloneApp
import com.pratamax.pxclone.ui.theme.PxCloneTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val activeRefreshRateHz = enableHighestRefreshRate()
        val repository = AppRepository(applicationContext)

        setContent {
            PxCloneTheme {
                PxCloneApp(
                    repository = repository,
                    refreshRateHz = activeRefreshRateHz
                )
            }
        }
    }

    private fun enableHighestRefreshRate(): Int {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val activeDisplay = display ?: return 60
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
                bestMode.refreshRate.roundToInt()
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay.refreshRate.roundToInt()
            }
        } catch (_: Exception) {
            60
        }
    }
}
