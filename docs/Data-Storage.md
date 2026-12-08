# Penyimpanan Data (Data Storage) — PX-Clone

PX-Clone tidak memakai SQLite/Room maupun server jarak jauh. Metadata disimpan lokal via `PxStore` (`SharedPreferences` JSON berversi), sedangkan data internal klon dikelola `Bcore`.

## 1. Lokasi Penyimpanan

| Jenis Data | Lokasi | Pengelola |
| :--- | :--- | :--- |
| Metadata klon, folder, setelan | `SharedPreferences` `px_clone_store`, key `px_snapshot_v1` | `PxStore.kt` |
| Cache unduhan update APK | `<cacheDir>/updates/px-clone-update.apk` | `GitHubUpdater.kt` |
| Cache sementara impor APK | `<cacheDir>/imports/import_*.apk` & `inspect_*.apk` (dihapus di `finally`) | `VirtualContainerEngine.kt` |
| Log diagnostik runtime | Memori in-process (`ArrayDeque`, maks 60 baris) | `DiagnosticLogger` (`CloneEngine.kt`) |
| Data internal aplikasi klon | Ruang data virtual `Bcore` per `userId` | `Bcore` (`BEnvironment`) |

## 2. Skema `PxStore` (`schemaVersion = 1`)

Diverifikasi dari `app/src/main/java/com/pratamax/pxclone/core/storage/PxStore.kt`.

### Root (`PxSnapshot`)
| Field | Tipe | Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `schemaVersion` | `Int` | `1` | `CURRENT_SCHEMA_VERSION = 1`. |
| `folders` | `List<String>` | `[]` | Daftar nama folder. |
| `cloneMeta` | `Map<String, CloneMeta>` | `{}` | Key memakai `instanceKey` (`"$packageName#$userId"`). |
| `settings` | `PxSettings` | default | Preferensi global aplikasi & container. |

### `CloneMeta`
| Field | Tipe | Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `packageName` | `String` | key map | Diisi `instanceKey` (`packageName#userId`). |
| `customName` | `String` | `""` | Nama kustom klon. |
| `folder` | `String` | `""` | Nama folder tujuan. |
| `colorTagHex` | `String` | `""` | Tag warna klon (7 pilihan warna, tampil sebagai titik & border aksen). |
| `memo` | `String` | `""` | Catatan akun milik pengguna. |
| `isHiddenInVault` | `Boolean` | `false` | Status Brankas Rahasia (dilindungi `BiometricPrompt`). |
| `isLocked` | `Boolean` | `false` | Kunci klon nyata via `BiometricPrompt` (sidik jari/PIN HP). |
| `deviceIdentity` | `VirtualDeviceIdentity?` | `null` | Opsional; berisi `model`, `brand`, `androidId`, `imei`, `macAddress`, `buildId`. |

### `PxSettings`
| Field | Tipe | Default | Keterangan |
| :--- | :--- | :--- | :--- |
| `themeMode` | `String` | `"AMOLED"` | Mode tema: `"AMOLED"`, `"DARK"`, `"LIGHT"`, atau `"SYSTEM"`. |
| `language` | `String` | `"id"` | Kode bahasa aktif: `"id"`, `"en"`, atau `"zh"` (live via `Strings.kt`). |
| `hideRoot` | `Boolean` | `true` | `ClientConfiguration.isHideRoot()`. |
| `bgNotification` | `Boolean` | `false` | `ClientConfiguration.isEnableDaemonService()`. |
| `keepAlive` | `Boolean` | `false` | Preferensi tetap aktif (belum terhubung ke service). |
| `allowScreenshot` | `Boolean` | `false` | `ClientConfiguration.isDisableFlagSecure()`. |
| `defaultGmsForNewClones` | `Boolean` | `false` | Default switch GMS pada dialog pembuatan klon baru. |

## 3. Format Backup `.pxclone`

Menggunakan `toJson(snapshot)` (`JSONObject.toString(2)`, UTF-8) melalui Storage Access Framework (`CreateDocument("application/json")`, default `px-clone-backup.pxclone`). Pemulihan (`importBackupJson`) memakai pembacaan defensif `opt*` dengan nilai bawaan aman.

## 4. Aturan Migrasi Versi Skema

- Field `schemaVersion` wajib selalu ditulis pada root JSON.
- Field opsional baru dengan default aman boleh ditambahkan tanpa menaikkan versi selama backward-compatible.
- Perubahan struktural yang memecah kompatibilitas wajib menaikkan `CURRENT_SCHEMA_VERSION` dan menambah cabang migrasi di `parseJson()` agar `.pxclone` `schemaVersion = 1` tetap dapat dipulihkan.

## 5. Yang TIDAK Disimpan

- Keystore rilis (`*.jks`, `*.keystore`, `*.p12`, `keystore.properties`) — diabaikan di `.gitignore`, disimpan hanya di secret `KEYSTORE_BASE64`.
- Berkas APK/AAB mentah (`*.apk`, `*.aab`) — berkas impor sementara selalu dihapus setelah selesai.
- Kredensial login atau data aplikasi di dalam `Bcore` — tidak pernah dibaca atau diekspor oleh `PxStore`.
