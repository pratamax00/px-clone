package com.pratamax.pxclone

import android.app.Application
import android.content.Context
import com.pratamax.pxclone.core.engine.DiagnosticLogger
import com.pratamax.pxclone.core.storage.PxStore
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration
import java.io.File

class PxCloneApplication : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        if (base == null) return

        runCatching { BlackBoxCore.get().closeCodeInit() }
        runCatching { BlackBoxCore.get().onBeforeMainApplicationAttach(this, base) }

        val store = PxStore(base)
        runCatching {
            BlackBoxCore.get().doAttachBaseContext(
                base,
                object : ClientConfiguration() {
                    override fun getHostPackageName(): String = base.packageName

                    override fun isHideRoot(): Boolean =
                        runCatching { store.load().settings.hideRoot }.getOrDefault(true)

                    override fun isEnableDaemonService(): Boolean =
                        runCatching { store.load().settings.bgNotification }.getOrDefault(false)

                    override fun isDisableFlagSecure(): Boolean =
                        runCatching { store.load().settings.allowScreenshot }.getOrDefault(false)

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
            BlackBoxCore.get().doCreate()
            DiagnosticLogger.log("BCORE", "Virtual Container Engine aktif.")
        }.onFailure { err ->
            DiagnosticLogger.log("BCORE", "doCreate error: ${err.message}")
        }
    }
}
