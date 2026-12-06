package com.pratamax.pxclone.core.storage

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class CloneMeta(
    val packageName: String,
    val customName: String = "",
    val folder: String = "",
    val colorTagHex: String = "",
    val memo: String = "",
    val isHiddenInVault: Boolean = false,
    val isLocked: Boolean = false
)

@Immutable
data class PxSettings(
    val themeMode: String = "AMOLED",
    val language: String = "id",
    val hideRoot: Boolean = true,
    val bgNotification: Boolean = false,
    val keepAlive: Boolean = false,
    val allowScreenshot: Boolean = false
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
                put("isHiddenInVault", meta.isHiddenInVault)
                put("isLocked", meta.isLocked)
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
                        isHiddenInVault = m.optBoolean("isHiddenInVault", false),
                        isLocked = m.optBoolean("isLocked", false)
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
            allowScreenshot = sObj.optBoolean("allowScreenshot", false)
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
