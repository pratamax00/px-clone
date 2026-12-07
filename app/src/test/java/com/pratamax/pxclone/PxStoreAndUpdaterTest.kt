package com.pratamax.pxclone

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
        assertTrue("Build ID harus diawali TP1A.", id.buildId.startsWith("TP1A.220905.001."))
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
