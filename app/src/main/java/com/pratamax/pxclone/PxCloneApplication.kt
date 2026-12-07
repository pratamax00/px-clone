package com.pratamax.pxclone

import android.app.Application
import android.content.Context
import com.pratamax.pxclone.core.engine.DeviceSpoofer
import com.pratamax.pxclone.core.engine.DiagnosticLogger
import com.pratamax.pxclone.core.storage.PxSettings
import com.pratamax.pxclone.core.storage.PxStore
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.AppLifecycleCallback
import top.niunaijun.blackbox.app.configuration.ClientConfiguration
import java.io.File

class PxCloneApplication : Application() {

    @Volatile
    private var cachedSettings: PxSettings = PxSettings()

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        if (base == null) return

        runCatching { BlackBoxCore.get().closeCodeInit() }
        runCatching { BlackBoxCore.get().onBeforeMainApplicationAttach(this, base) }

        runCatching {
            BlackBoxCore.get().doAttachBaseContext(
                base,
                object : ClientConfiguration() {
                    override fun getHostPackageName(): String = base.packageName

                    override fun isHideRoot(): Boolean = cachedSettings.hideRoot

                    override fun isEnableDaemonService(): Boolean = cachedSettings.bgNotification

                    override fun isDisableFlagSecure(): Boolean = cachedSettings.allowScreenshot

                    override fun requestInstallPackage(file: File?, userId: Int): Boolean = false
                }
            )
        }.onFailure { err ->
            DiagnosticLogger.log("BCORE", "attachBaseContext error: ${err.message}")
        }

        runCatching { BlackBoxCore.get().onAfterMainApplicationAttach(this, base) }
    }

    override fun onCreate() {
        super.onCreate()
        runCatching {
            cachedSettings = PxStore(applicationContext).load().settings
        }
        runCatching {
            BlackBoxCore.get().doCreate()
            BlackBoxCore.get().addAppLifecycleCallback(object : AppLifecycleCallback() {
                override fun beforeCreateApplication(
                    packageName: String?,
                    processName: String?,
                    context: Context?,
                    userId: Int
                ) {
                    if (packageName.isNullOrBlank()) return
                    runCatching {
                        val key = "$packageName#$userId"
                        val identity = PxStore(applicationContext).load().cloneMeta[key]?.deviceIdentity
                        if (identity != null) {
                            DeviceSpoofer.apply(identity)
                        }
                    }
                }
            })
            DiagnosticLogger.log("BCORE", "Virtual Container Engine aktif.")
        }.onFailure { err ->
            DiagnosticLogger.log("BCORE", "doCreate error: ${err.message}")
        }
    }

    fun updateCachedSettings(settings: PxSettings) {
        cachedSettings = settings
    }
}
