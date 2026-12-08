# Arsitektur — PX-Clone

Gambaran lapisan sistem, pemisahan kode, alur kerja utama, dan peta seluruh 19 file Kotlin di modul `app/` (`v0.4.1`).

## 1. Gambaran Lapisan

```text
UI (Compose + Material 3): PxCloneApp -> Dashboard / AddClone / Settings / CloneMenu
         |                                      |
         v                                      v
Data & Security: AppRepository (LruCache),     Engine & Updater: VirtualContainerEngine,
  PxStore (.pxclone), BiometricLockHelper        DeviceSpoofer, ShortcutHelper, GitHubUpdater
         |                                      |
         v                                      v
Android PackageManager / Biometric / Prefs     Bcore (BlackBoxCore, BActivityManager, GmsCore)
                                                |
                                                v
                                          Android OS (API 24-35, arm64-v8a)
```

## 2. Pemisahan Kode Adit vs `Bcore`

| Wilayah | Lokasi | Kepemilikan | Aturan |
| :--- | :--- | :--- | :--- |
| Kode PX-Clone | `app/src/main/java/com/pratamax/pxclone/` (19 file `.kt` + 1 unit test) | Karya Adit | Bebas dikembangkan dan direfaktor. |
| Mesin container | `Bcore/`, `black-reflection/`, `compiler/` (~526 file Java & C/C++) | Pihak ketiga (BlackBox) | Jangan diubah kecuali terpaksa untuk kompatibilitas. |

Seluruh akses ke `Bcore` dipusatkan hanya di `PxCloneApplication.kt` (init, `ClientConfiguration`, dan `AppLifecycleCallback`) serta `VirtualContainerEngine.kt` (operasi klon, proses, Re-Clone, dan GMS).

## 3. Alur Membuat & Memperbarui Klon

1. Daftar aplikasi host (`AppRepository.loadInstalledApps()`) dimuat **lazy** saat pengguna menekan `+` (`AddCloneScreen`), lalu di-cache di memori.
2. Pengguna memilih aplikasi host atau berkas `.apk` (`OpenDocument` -> `inspectExternalApk()`), menentukan jumlah salinan dan opsi GMS pada `BatchCloneDialog`.
3. `VirtualContainerEngine.cloneInstalledApp()` / `cloneFromApkUri()` membuat slot `userId` via `core.createUser()`, memasang paket via `core.installPackageAsUser()` (timeout `15 dtk` host / `25 dtk` `.apk`), dan memasang GMS hanya jika opsi GMS diaktifkan.
4. Untuk memperbarui versi APK klon tanpa menghapus data login, `reclonePackage()` menghentikan proses klon lalu menimpa paket via `installPackageAsUser()` secara in-place.

## 4. Alur Menjalankan Klon, Spoofing & Keamanan

1. Jika klon memiliki `isLocked == true` (baik dari Dashboard maupun Pintasan Home Screen `ShortcutHelper`), `BiometricLockHelper.authenticate()` meminta sidik jari/PIN dulu sebelum meluncurkan.
2. `VirtualContainerEngine.launchClone()` memanggil `BlackBoxCore.get().launchApk(packageName, userId)` secara fullscreen di Proxy Activity.
3. Saat proses klon dibuat, `AppLifecycleCallback.beforeCreateApplication()` di `PxCloneApplication.kt` membaca `CloneMeta.deviceIdentity` dan memanggil `DeviceSpoofer.apply()` untuk menyuntikkan field `android.os.Build`.
4. Status berjalan dicek real-time via `BActivityManager.get().getRunningAppProcesses(packageName, userId)` dan di-refresh otomatis saat `Lifecycle.Event.ON_RESUME`.

## 5. Integrasi GMS Virtual & Auto-Update

- **GMS per-klon**: `GmsCore` dibungkus di `VirtualContainerEngine.kt` (`toggleGms(enable, userId)`). Status GMS di-cache per `userId` saat `listClones()`, paket sistem Google disaring dari Dashboard via `GmsCore.isGoogleAppOrService(pkg)`, dan tampil terpisah di **Setelan → Komponen GMS Terpasang**.
- **Auto-Update**: `GitHubUpdater` mengecek `releases/latest` secara senyap saat startup (`PxCloneApp.kt`), meringkas maks 4 baris changelog terbaru, menampilkan kartu update non-overlapping di bawah header Dashboard, lalu mengunduh ke `cacheDir/updates/` dan membuka installer via `FileProvider`.

## 6. Peta File (`app/src/main/java/com/pratamax/pxclone/`)

| File | Tanggung Jawab |
| :--- | :--- |
| `MainActivity.kt` | `FragmentActivity` entry UI, kunci 120Hz, handler launch Pintasan Home Screen. |
| `PxCloneApplication.kt` | Init `BlackBoxCore`, `ClientConfiguration`, dan `AppLifecycleCallback` (`DeviceSpoofer`). |
| `core/engine/VirtualContainerEngine.kt` | Wrapper `BlackBoxCore`, `BActivityManager`, `GmsCore`, dan `reclonePackage()`. |
| `core/engine/CloneEngine.kt` | `DiagnosticLogger` (ring buffer 60 baris in-memory). |
| `core/engine/DeviceSpoofer.kt` | Injeksi profil `VirtualDeviceIdentity` ke `android.os.Build` via reflection. |
| `core/engine/ShortcutHelper.kt` | Pembuat Pintasan Layar Utama (`ShortcutManagerCompat.requestPinShortcut`). |
| `core/security/BiometricLockHelper.kt` | Wrapper `BiometricPrompt` (sidik jari, face unlock, PIN/pola HP). |
| `core/storage/PxStore.kt` | Model `PxSnapshot`/`CloneMeta`/`VirtualDeviceIdentity`/`PxSettings` & JSON `.pxclone`. |
| `core/updater/GitHubUpdater.kt` | Cek GitHub Releases API, ringkasan changelog, unduh APK & `FileProvider`. |
| `data/AppRepository.kt` | Scan aplikasi terinstall (`PackageManager`) & cache ikon `LruCache(60)`. |
| `ui/PxCloneApp.kt` | Root composable, state global, lazy-load host apps, Multi-Select, `ON_RESUME`. |
| `ui/components/PxCommonUi.kt` | `PxSplashScreen` (logo 1:1 `PX CLONE`), skeleton loading, pill tag. |
| `ui/components/PxIcons.kt` | 8 ikon vektor inline ringan pengganti `material-icons-extended`. |
| `ui/screens/DashboardScreen.kt` | Grid 3 kolom, Mode List, scroll folder, Sort, Multi-Select bar, kartu update. |
| `ui/screens/AddCloneScreen.kt` | Layar tambah klon, impor `.apk`, filter Utama/Sistem/Semua, `BatchCloneDialog`. |
| `ui/screens/CloneMenuSheet.kt` | Bottom sheet `⋮`, toggle GMS+spinner, tag warna, ID perangkat, Re-Clone, pintasan. |
| `ui/screens/SettingsScreen.kt` | Pengaturan sistem, pemilih 4 tema & 3 bahasa, GMS default, backup, updater, log. |
| `ui/theme/Theme.kt` | 4 palet reaktif (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) & kontrol status/nav bar. |
| `ui/theme/Strings.kt` | Kamus lokalisasi live 3 bahasa (`id`, `en`, `zh`) via `LocalPxStrings`. |
