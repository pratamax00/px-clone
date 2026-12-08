package com.pratamax.pxclone

import com.pratamax.pxclone.core.engine.CloneStorageInfo
import com.pratamax.pxclone.core.storage.DevicePresetCatalog
import com.pratamax.pxclone.core.storage.VirtualDeviceIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PxStoreAndUpdaterTest {

    @Test
    fun virtualDeviceIdentityRandom_generatesValidFormats() {
        val id = VirtualDeviceIdentity.random()
        assertTrue("Model tidak boleh kosong", id.model.isNotBlank())
        assertTrue("Brand tidak boleh kosong", id.brand.isNotBlank())
        assertEquals("Android ID harus 16 hex", 16, id.androidId.length)
        assertTrue("Android ID harus lowercase hex", id.androidId.matches(Regex("[0-9a-f]{16}")))
        assertEquals("IMEI harus 15 digit", 15, id.imei.length)
        assertTrue("IMEI harus diawali 86", id.imei.startsWith("86"))
        assertTrue(
            "MAC harus 6 oktet hex",
            id.macAddress.matches(Regex("([0-9a-f]{2}:){5}[0-9a-f]{2}"))
        )
        assertTrue("Build ID harus diawali UP1A.", id.buildId.startsWith("UP1A.231005.007."))
    }

    @Test
    fun virtualDeviceIdentityFromPreset_matchesRequestedDevice() {
        val (model, brand) = VirtualDeviceIdentity.PRESETS.first()
        val id = VirtualDeviceIdentity.fromPreset(model, brand)
        assertEquals(model, id.model)
        assertEquals(brand, id.brand)
        assertEquals(16, id.androidId.length)
        assertEquals(15, id.imei.length)
    }

    @Test
    fun devicePresetCatalog_hasRichBrandsAndSearchWorks() {
        assertTrue("Harus ada minimal 15 brand", DevicePresetCatalog.brands.size >= 15)
        assertTrue("Harus ada minimal 100 model", DevicePresetCatalog.allModels.size >= 100)
        val samsungModels = DevicePresetCatalog.modelsForBrand("Samsung")
        assertTrue("Samsung harus punya banyak model", samsungModels.size >= 10)
        val rogSearch = DevicePresetCatalog.search("ROG")
        assertTrue("Pencarian ROG harus menemukan ROG Phone", rogSearch.any { it.modelName.contains("ROG") })
    }

    @Test
    fun cloneStorageFormatBytes_formatsCleanly() {
        assertEquals("0 B", CloneStorageInfo.formatBytes(0L))
        assertEquals("512 KB", CloneStorageInfo.formatBytes(512L * 1024L))
        assertEquals("1.5 MB", CloneStorageInfo.formatBytes(1_572_864L))
    }

    @Test
    fun versionComparison_handlesMultiDigitVersions() {
        assertTrue(isNewer("v0.4.0", "0.3.3"))
        assertTrue(isNewer("v0.2.11", "0.2.9"))
        assertTrue(isNewer("v1.0.0", "0.9.9"))
        assertFalse(isNewer("v0.3.3", "0.3.3"))
        assertFalse(isNewer("v0.3.2", "0.3.3"))
    }

    private fun isNewer(remoteTag: String, localVersion: String): Boolean {
        val remoteParts = remoteTag.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-").split(".").mapNotNull { it.toIntOrNull() }
        val localParts = localVersion.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-").split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }
}
