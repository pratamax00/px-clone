# Aturan Domain (Domain Rules) — PX-Clone

Aturan bisnis yang berlaku pada kode PX-Clone saat ini. Setiap aturan diverifikasi langsung dari kode sumber.

## 1. Aturan Filter Paket & GMS

- **Daftar aplikasi sumber (`AppRepository.kt`)**:
  - `context.packageName` (PX-Clone sendiri) selalu dikecualikan dari daftar aplikasi yang dapat diklon.
  - Aplikasi dipilah menjadi **Utama** (`FLAG_SYSTEM == 0`), **Sistem** (`FLAG_SYSTEM != 0`), dan **Semua** (`AddCloneScreen.kt`), diurutkan non-sistem lebih dulu lalu abjad label.
- **Dashboard klon (`VirtualContainerEngine.kt`)**:
  - Seluruh paket yang memenuhi `GmsCore.isGoogleAppOrService(pkg)` (Play Services, GSF, Play Store, ConfigUpdater, dll.) **wajib disembunyikan** dari `listClones()` agar Home Dashboard bersih.
  - Paket GMS terpasang tetap ditampilkan di tempat khusus melalui `listGmsComponents()` pada dialog **Komponen GMS Terpasang** di `SettingsScreen.kt`.
- **Cakupan GMS**: pilihan GMS dapat ditentukan saat membuat klon di `BatchCloneDialog` (nilai awal mengikuti `settings.defaultGmsForNewClones`) dan diubah per-klon kapan saja di `CloneMenuSheet` (`toggleGms(enable, app.userId)`).

## 2. Aturan Penomoran & Slot Klon

- Identitas unik klon adalah `instanceKey = "$packageName#$userId"` (`VirtualCloneItem`).
- `cloneNumber` dihitung berurutan per `packageName` lintas `userId` (`#1`, `#2`, dst.).
- Jumlah duplikasi tidak dibatasi (minimal `1` di `BatchCloneDialog`). Engine mencari slot `userId` kosong dengan pengaman iterasi `guard < count + 200`.
- Timeout per slot: `15 detik` untuk aplikasi terinstall (`cloneInstalledApp`) dan `25 detik` untuk impor `.apk` (`cloneFromApkUri`).

## 3. Aturan ID Perangkat Virtual (`VirtualDeviceIdentity`)

- Disimpan per klon di `CloneMeta.deviceIdentity` (`PxStore.kt`).
- Field yang diacak oleh `VirtualDeviceIdentity.random()`:
  - `model` & `brand`: acak dari 7 preset (OnePlus 11, Galaxy S24 Ultra, Xiaomi 14 Pro, Pixel 9 Pro, Nothing Phone (2), POCO F6 Pro, ROG Phone 8).
  - `androidId`: 16 karakter hex huruf kecil acak.
  - `imei`: 15 digit berawalan `"86"`.
  - `macAddress`: 6 oktet hex dengan bit locally-administered unicast (`(byte0 & 0xFE) | 0x02`).
  - `buildId`: `TP1A.220905.001.<1000..9998>`.
- Diinisialisasi otomatis saat menu **ID Perangkat** dibuka bila `null`, dan diacak ulang lewat tombol **Acak ID Baru** (`CloneMenuSheet.kt`).
- **Catatan**: saat ini baru tersimpan di metadata `PxStore` dan belum disuntikkan ke hook runtime `Bcore` (integrasi runtime **perlu konfirmasi**).

## 4. Aturan Folder, Memo, Brankas Rahasia & Kunci Sandi

- **Folder**: nama tidak boleh kosong atau duplikat (`PxCloneApp.kt`). Dashboard menampilkan chip `Semua` + maksimal 3 folder pertama (`folders.take(3)`).
- **Memo & Nama Kustom**: disimpan per `instanceKey`. Jika `customName` kosong, dipakai `app.label`.
- **Brankas Rahasia (`isHiddenInVault`)**: mode normal menyembunyikan klon `isHiddenInVault == true`; mode Brankas hanya menampilkan klon `isHiddenInVault == true`.
- **Kunci Sandi (`isLocked`)**: boolean tersimpan di `CloneMeta`, namun verifikasi PIN/biometrik saat membuka klon atau Brankas **belum diimplementasikan** (rencana Fase 4).

## 5. Aturan Backup `.pxclone`

- Berkas JSON UTF-8 dengan `schemaVersion = 1` (`px-clone-backup.pxclone`).
- Mencakup `schemaVersion`, `folders`, `cloneMeta` (termasuk `deviceIdentity`), dan `settings`.
- Tidak mencakup APK, data login internal `Bcore`, maupun keystore.
- Impor yang gagal parse mengembalikan `null` dan tidak menimpa data lokal.

## 6. Aturan Status Running

- `isRunning` ditentukan dari `BActivityManager.get().getRunningAppProcesses(packageName, userId)` (aktif bila `mAppProcessInfoList` tidak kosong).
- Di-refresh saat startup (`LaunchedEffect(Unit)`), setiap kembali ke aplikasi (`Lifecycle.Event.ON_RESUME`), `800 ms` setelah `launchClone()`, dan setelah aksi hentikan/hapus klon.

## 7. Aturan `FLAG_SECURE`, Samarkan Root & Daemon Service

- Diteruskan ke `BlackBoxCore` lewat `ClientConfiguration` di `PxCloneApplication.kt`: `isHideRoot()` (`hideRoot`, default `true`), `isEnableDaemonService()` (`bgNotification`, default `false`), dan `isDisableFlagSecure()` (`allowScreenshot`, default `false`).
- `PxStore` tidak boleh dibaca di `attachBaseContext()` demi mencegah deadlock `SharedPreferences`; dibaca di `onCreate()` dan disinkronkan via `updateCachedSettings()`.
