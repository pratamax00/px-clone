package com.pratamax.pxclone.core.engine

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets

/**
 * Pure-Kotlin Android Binary XML (AXML) StringPool patcher.
 * Rewrites the manifest packageName and package-scoped authorities/permissions
 * so cloned APKs install cleanly alongside the original app without provider conflicts.
 */
object AxmlManifestPatcher {

    private const val RES_XML_TYPE: Short = 0x0003
    private const val RES_STRING_POOL_TYPE: Short = 0x0001
    private const val UTF8_FLAG = 1 shl 8

    fun patchPackageName(
        axmlBytes: ByteArray,
        originalPackage: String,
        newPackage: String,
        customLabel: String? = null,
        originalLabel: String? = null
    ): ByteArray {
        val buf = ByteBuffer.wrap(axmlBytes).order(ByteOrder.LITTLE_ENDIAN)
        val xmlType = buf.short
        val xmlHeaderSize = buf.short.toInt() and 0xFFFF
        val xmlFileSize = buf.int
        require(xmlType == RES_XML_TYPE) { "Bukan binary AndroidManifest.xml yang valid." }

        val spStart = xmlHeaderSize
        buf.position(spStart)
        val spType = buf.short
        val spHeaderSize = buf.short.toInt() and 0xFFFF
        val spChunkSize = buf.int
        require(spType == RES_STRING_POOL_TYPE) { "StringPool chunk tidak ditemukan di AndroidManifest.xml." }

        val stringCount = buf.int
        val styleCount = buf.int
        val flags = buf.int
        val stringsStart = buf.int
        val stylesStart = buf.int
        val isUtf8 = (flags and UTF8_FLAG) != 0

        val stringOffsets = IntArray(stringCount) { buf.int }
        val styleOffsets = IntArray(styleCount) { buf.int }

        val stringsDataAbs = spStart + stringsStart
        val decodedStrings = MutableList(stringCount) { idx ->
            val pos = stringsDataAbs + stringOffsets[idx]
            if (isUtf8) readUtf8String(axmlBytes, pos) else readUtf16String(axmlBytes, pos)
        }

        val providerSuffixes = listOf(
            ".fileprovider",
            ".provider",
            ".contentprovider",
            ".androidx-startup",
            ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            ".permission.",
            ".firebaseinitprovider",
            ".workmanager-init",
            ".lifecycle-process",
            ".mlkitinitprovider"
        )

        var replacedCount = 0
        for (i in decodedStrings.indices) {
            val s = decodedStrings[i]
            val lower = s.lowercase()
            val isPackageScopedAuthorityOrPerm = s.startsWith("$originalPackage.") &&
                providerSuffixes.any { lower.contains(it.lowercase()) }

            val updated = when {
                s == originalPackage -> newPackage
                isPackageScopedAuthorityOrPerm -> newPackage + s.removePrefix(originalPackage)
                !customLabel.isNullOrBlank() && !originalLabel.isNullOrBlank() && s == originalLabel -> customLabel
                else -> s
            }
            if (updated != s) {
                decodedStrings[i] = updated
                replacedCount++
            }
        }

        DiagnosticLogger.log("AXML", "Patch $originalPackage -> $newPackage ($replacedCount string diubah)")

        // Rebuild encoded string data
        val newStringsStream = ByteArrayOutputStream()
        val newOffsets = IntArray(stringCount)
        for (i in 0 until stringCount) {
            newOffsets[i] = newStringsStream.size()
            val encoded = if (isUtf8) encodeUtf8String(decodedStrings[i]) else encodeUtf16String(decodedStrings[i])
            newStringsStream.write(encoded)
        }
        // Align string pool payload to 4-byte boundary
        while (newStringsStream.size() % 4 != 0) {
            newStringsStream.write(0)
        }
        val newStringsBytes = newStringsStream.toByteArray()

        // Preserve style data if present
        val oldStylesBytes = if (styleCount > 0 && stylesStart > 0) {
            val stylesAbs = spStart + stylesStart
            val stylesLen = (spStart + spChunkSize) - stylesAbs
            if (stylesLen > 0) axmlBytes.copyOfRange(stylesAbs, spStart + spChunkSize) else ByteArray(0)
        } else {
            ByteArray(0)
        }

        val newStringsStart = spHeaderSize + (stringCount * 4) + (styleCount * 4)
        val newStylesStart = if (styleCount > 0 && oldStylesBytes.isNotEmpty()) {
            newStringsStart + newStringsBytes.size
        } else {
            0
        }
        val newSpChunkSize = newStringsStart + newStringsBytes.size + oldStylesBytes.size

        val restStart = spStart + spChunkSize
        val restLen = xmlFileSize - restStart
        val newXmlFileSize = xmlHeaderSize + newSpChunkSize + restLen

        val out = ByteBuffer.allocate(newXmlFileSize).order(ByteOrder.LITTLE_ENDIAN)
        // XML Header
        out.putShort(RES_XML_TYPE)
        out.putShort(xmlHeaderSize.toShort())
        out.putInt(newXmlFileSize)

        // StringPool Header
        out.putShort(RES_STRING_POOL_TYPE)
        out.putShort(spHeaderSize.toShort())
        out.putInt(newSpChunkSize)
        out.putInt(stringCount)
        out.putInt(styleCount)
        out.putInt(flags)
        out.putInt(newStringsStart)
        out.putInt(newStylesStart)

        for (off in newOffsets) out.putInt(off)
        for (off in styleOffsets) out.putInt(off)
        out.put(newStringsBytes)
        out.put(oldStylesBytes)

        // Remaining XML chunks (ResourceMap + XML Tree)
        out.put(axmlBytes, restStart, restLen)

        return out.array()
    }

    private fun readUtf8String(data: ByteArray, offset: Int): String {
        var pos = offset
        // Skip UTF-16 char length (1 or 2 bytes)
        val firstCharLen = data[pos].toInt() and 0xFF
        pos += if ((firstCharLen and 0x80) != 0) 2 else 1

        // Read UTF-8 byte length (1 or 2 bytes)
        var byteLen = data[pos].toInt() and 0xFF
        pos += 1
        if ((byteLen and 0x80) != 0) {
            byteLen = ((byteLen and 0x7F) shl 8) or (data[pos].toInt() and 0xFF)
            pos += 1
        }
        return String(data, pos, byteLen, StandardCharsets.UTF_8)
    }

    private fun encodeUtf8String(value: String): ByteArray {
        val utf8 = value.toByteArray(StandardCharsets.UTF_8)
        val out = ByteArrayOutputStream(utf8.size + 5)
        writeLength8(out, value.length)
        writeLength8(out, utf8.size)
        out.write(utf8)
        out.write(0)
        return out.toByteArray()
    }

    private fun writeLength8(out: ByteArrayOutputStream, len: Int) {
        if (len > 0x7F) {
            out.write(((len shr 8) and 0x7F) or 0x80)
            out.write(len and 0xFF)
        } else {
            out.write(len and 0x7F)
        }
    }

    private fun readUtf16String(data: ByteArray, offset: Int): String {
        var pos = offset
        var len = (data[pos].toInt() and 0xFF) or ((data[pos + 1].toInt() and 0xFF) shl 8)
        pos += 2
        if ((len and 0x8000) != 0) {
            val low = (data[pos].toInt() and 0xFF) or ((data[pos + 1].toInt() and 0xFF) shl 8)
            len = ((len and 0x7FFF) shl 16) or low
            pos += 2
        }
        return String(data, pos, len * 2, StandardCharsets.UTF_16LE)
    }

    private fun encodeUtf16String(value: String): ByteArray {
        val utf16 = value.toByteArray(StandardCharsets.UTF_16LE)
        val out = ByteArrayOutputStream(utf16.size + 6)
        val len = value.length
        if (len > 0x7FFF) {
            val high = ((len shr 16) and 0x7FFF) or 0x8000
            val low = len and 0xFFFF
            out.write(high and 0xFF)
            out.write((high shr 8) and 0xFF)
            out.write(low and 0xFF)
            out.write((low shr 8) and 0xFF)
        } else {
            out.write(len and 0xFF)
            out.write((len shr 8) and 0xFF)
        }
        out.write(utf16)
        out.write(0)
        out.write(0)
        return out.toByteArray()
    }
}
