package com.pratamax.pxclone.core.engine

import android.os.Build
import com.pratamax.pxclone.core.storage.VirtualDeviceIdentity
import java.lang.reflect.Field
import java.lang.reflect.Modifier

object DeviceSpoofer {

    fun apply(identity: VirtualDeviceIdentity) {
        val cleanModel = identity.model.substringBefore(" (").trim().ifEmpty { identity.model }
        val codeName = identity.model.substringAfter("(", "").substringBefore(")").trim()
            .ifEmpty { cleanModel.replace(" ", "") }
        val cleanBrand = identity.brand.substringBefore(" (").trim().ifEmpty { identity.brand }
        val cleanManufacturer = identity.brand.substringAfter("(", "").substringBefore(")").trim()
            .ifEmpty { cleanBrand }

        setStaticStringField(Build::class.java, "MODEL", cleanModel)
        setStaticStringField(Build::class.java, "BRAND", cleanBrand)
        setStaticStringField(Build::class.java, "MANUFACTURER", cleanManufacturer)
        setStaticStringField(Build::class.java, "DEVICE", codeName)
        setStaticStringField(Build::class.java, "PRODUCT", codeName)
        setStaticStringField(Build::class.java, "ID", identity.buildId)
        setStaticStringField(Build::class.java, "DISPLAY", identity.buildId)
        setStaticStringField(
            Build::class.java,
            "FINGERPRINT",
            "$cleanBrand/$codeName/$codeName:14/${identity.buildId}/release-keys"
        )

        runCatching {
            System.setProperty("px.virtual.android_id", identity.androidId)
            System.setProperty("px.virtual.imei", identity.imei)
            System.setProperty("px.virtual.mac", identity.macAddress)
        }

        DiagnosticLogger.log("SPOOF", "Profil aktif: $cleanModel ($cleanBrand) • ${identity.buildId}")
    }

    private fun setStaticStringField(clazz: Class<*>, fieldName: String, value: String) {
        runCatching {
            val field: Field = clazz.getDeclaredField(fieldName)
            field.isAccessible = true
            runCatching {
                val modifiersField = Field::class.java.getDeclaredField("accessFlags")
                modifiersField.isAccessible = true
                modifiersField.setInt(field, field.modifiers and Modifier.FINAL.inv())
            }
            field.set(null, value)
        }
    }
}
