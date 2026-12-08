package com.pratamax.pxclone.core.storage

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

import kotlin.random.Random

@Immutable
data class VirtualDeviceIdentity(
    val model: String = "OnePlus 11 (CPH2449)",
    val brand: String = "ONEPLUS (OnePlus)",
    val androidId: String = "fd9b87ca6e1dcf72",
    val imei: String = "865163489701136",
    val macAddress: String = "8a:42:88:a5:48:84",
    val buildId: String = "TP1A.220905.001.8483"
) {
    companion object {
        val PRESETS: List<Pair<String, String>> = listOf(
            "Galaxy S24 Ultra (SM-S928B)" to "SAMSUNG (Samsung)",
            "Pixel 9 Pro (GEC77)" to "GOOGLE (Google)",
            "Xiaomi 14 Pro (23116PN5BC)" to "XIAOMI (Xiaomi)",
            "OnePlus 12 (CPH2581)" to "ONEPLUS (OnePlus)",
            "ROG Phone 8 (AI2401)" to "ASUS (Asus)",
            "POCO F6 Pro (23113RKC6G)" to "POCO (Xiaomi)",
            "iQOO 12 (V2307A)" to "IQOO (vivo)",
            "Vivo X100 Pro (V2324A)" to "VIVO (vivo)",
            "OPPO Find X7 Ultra (PHY110)" to "OPPO (OPPO)",
            "Nothing Phone (2) (A065)" to "NOTHING (Nothing)"
        )

        fun fromPreset(model: String, brand: String): VirtualDeviceIdentity {
            val hexChars = "0123456789abcdef"
            val androidId = (1..16).map { hexChars[Random.nextInt(hexChars.length)] }.joinToString("")
            val imei = "86" + (1..13).map { Random.nextInt(10) }.joinToString("")
            val macBytes = IntArray(6) { Random.nextInt(256) }.also {
                it[0] = (it[0] and 0xFE) or 0x02
            }
            val mac = macBytes.joinToString(":") { "%02x".format(it) }
            val buildNum = Random.nextInt(1000, 9999)
            val buildId = "UP1A.231005.007.$buildNum"
            return VirtualDeviceIdentity(model, brand, androidId, imei, mac, buildId)
        }

        fun random(): VirtualDeviceIdentity {
            val (model, brand) = PRESETS.random()
            return fromPreset(model, brand)
        }
    }
}

@Immutable
data class CloneMeta(
    val packageName: String,
    val customName: String = "",
    val folder: String = "",
    val colorTagHex: String = "",
    val memo: String = "",
    val isPinned: Boolean = false,
    val isHiddenInVault: Boolean = false,
    val isLocked: Boolean = false,
    val deviceIdentity: VirtualDeviceIdentity? = null
)

@Immutable
data class PxSettings(
    val themeMode: String = "AMOLED",
    val language: String = "id",
    val hideRoot: Boolean = true,
    val bgNotification: Boolean = false,
    val keepAlive: Boolean = false,
    val allowScreenshot: Boolean = false,
    val defaultGmsForNewClones: Boolean = false
)

@Immutable
data class PxSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val folders: List<String> = emptyList(),
    val cloneMeta: Map<String, CloneMeta> = emptyMap(),
    val settings: PxSettings = PxSettings()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

class PxStore(context: Context) {
    private val prefs = context.getSharedPreferences("px_clone_store", Context.MODE_PRIVATE)

    fun load(): PxSnapshot {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return PxSnapshot()
        return parseJson(raw) ?: PxSnapshot()
    }

    fun save(snapshot: PxSnapshot) {
        prefs.edit().putString(KEY_SNAPSHOT, toJson(snapshot)).apply()
    }

    fun exportBackupJson(snapshot: PxSnapshot): String = toJson(snapshot)

    fun importBackupJson(rawJson: String): PxSnapshot? {
        val parsed = parseJson(rawJson) ?: return null
        save(parsed)
        return parsed
    }

    private fun toJson(snapshot: PxSnapshot): String {
        val root = JSONObject()
        root.put("schemaVersion", PxSnapshot.CURRENT_SCHEMA_VERSION)

        val foldersArr = JSONArray()
        snapshot.folders.forEach { foldersArr.put(it) }
        root.put("folders", foldersArr)

        val metaObj = JSONObject()
        snapshot.cloneMeta.forEach { (pkg, meta) ->
            val m = JSONObject().apply {
                put("packageName", meta.packageName)
                put("customName", meta.customName)
                put("folder", meta.folder)
                put("colorTagHex", meta.colorTagHex)
                put("memo", meta.memo)
                put("isPinned", meta.isPinned)
                put("isHiddenInVault", meta.isHiddenInVault)
                put("isLocked", meta.isLocked)
                meta.deviceIdentity?.let { d ->
                    put(
                        "deviceIdentity",
                        JSONObject().apply {
                            put("model", d.model)
                            put("brand", d.brand)
                            put("androidId", d.androidId)
                            put("imei", d.imei)
                            put("macAddress", d.macAddress)
                            put("buildId", d.buildId)
                        }
                    )
                }
            }
            metaObj.put(pkg, m)
        }
        root.put("cloneMeta", metaObj)

        val s = snapshot.settings
        root.put(
            "settings",
            JSONObject().apply {
                put("themeMode", s.themeMode)
                put("language", s.language)
                put("hideRoot", s.hideRoot)
                put("bgNotification", s.bgNotification)
                put("keepAlive", s.keepAlive)
                put("allowScreenshot", s.allowScreenshot)
                put("defaultGmsForNewClones", s.defaultGmsForNewClones)
            }
        )
        return root.toString(2)
    }

    private fun parseJson(raw: String): PxSnapshot? = runCatching {
        val root = JSONObject(raw)
        val version = root.optInt("schemaVersion", 1)

        val folders = buildList {
            val arr = root.optJSONArray("folders") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }

        val metaMap = buildMap {
            val obj = root.optJSONObject("cloneMeta") ?: JSONObject()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val pkg = keys.next()
                val m = obj.optJSONObject(pkg) ?: continue
                put(
                    pkg,
                    CloneMeta(
                        packageName = pkg,
                        customName = m.optString("customName", ""),
                        folder = m.optString("folder", ""),
                        colorTagHex = m.optString("colorTagHex", ""),
                        memo = m.optString("memo", ""),
                        isPinned = m.optBoolean("isPinned", false),
                        isHiddenInVault = m.optBoolean("isHiddenInVault", false),
                        isLocked = m.optBoolean("isLocked", false),
                        deviceIdentity = m.optJSONObject("deviceIdentity")?.let { d ->
                            VirtualDeviceIdentity(
                                model = d.optString("model", "OnePlus 11 (CPH2449)"),
                                brand = d.optString("brand", "ONEPLUS (OnePlus)"),
                                androidId = d.optString("androidId", "fd9b87ca6e1dcf72"),
                                imei = d.optString("imei", "865163489701136"),
                                macAddress = d.optString("macAddress", "8a:42:88:a5:48:84"),
                                buildId = d.optString("buildId", "TP1A.220905.001.8483")
                            )
                        }
                    )
                )
            }
        }

        val sObj = root.optJSONObject("settings") ?: JSONObject()
        val settings = PxSettings(
            themeMode = sObj.optString("themeMode", "AMOLED"),
            language = sObj.optString("language", "id"),
            hideRoot = sObj.optBoolean("hideRoot", true),
            bgNotification = sObj.optBoolean("bgNotification", false),
            keepAlive = sObj.optBoolean("keepAlive", false),
            allowScreenshot = sObj.optBoolean("allowScreenshot", false),
            defaultGmsForNewClones = sObj.optBoolean("defaultGmsForNewClones", false)
        )

        PxSnapshot(
            schemaVersion = version,
            folders = folders,
            cloneMeta = metaMap,
            settings = settings
        )
    }.getOrNull()

    companion object {
        private const val KEY_SNAPSHOT = "px_snapshot_v1"
    }
}
