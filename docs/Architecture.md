# Arsitektur — PX-Clone

Gambaran lapisan sistem, pemisahan kode, alur kerja utama, dan peta seluruh file Kotlin di modul `app/`.

## 1. Gambaran Lapisan

```text
UI (Compose + Material 3): PxCloneApp -> Dashboard / AddClone / Settings / CloneMenu
         |                                      |
         v                                      v
Data & Storage: AppRepository, PxStore    Engine & Updater: VirtualContainerEngine, GitHubUpdater
         |                                      |
         v                                      v
Android PackageManager & SharedPrefs      Bcore (BlackBoxCore, BActivityManager, GmsCore)
                                                |
                                                v
                                          Android OS (API 24-35)
```

## 2. Pemisahan Kode Adit vs `Bcore`

| Wilayah | Lokasi | Kepemilikan | Aturan |
| :--- | :--- | :--- | :--- |
| Kode PX-Clone | `app/src/main/java/com/pratamax/pxclone/` (14 file `.kt`) | Karya Adit | Bebas dikembangkan dan direfaktor. |
| Mesin container | `Bcore/`, `black-reflection/`, `compiler/` (~265 file Java/C++) | Pihak ketiga (BlackBox) | Jangan diubah kecuali terpaksa untuk kompatibilitas. |

Seluruh akses ke `Bcore` dipusatkan hanya di `PxCloneApplication.kt` (init & `ClientConfiguration`) dan `VirtualContainerEngine.kt` (operasi klon, proses, dan GMS).

## 3. Alur Membuat Klon

1. Pengguna membuka `AddCloneScreen`, memilih aplikasi host (`AppRepository.loadInstalledApps()`) atau berkas `.apk` (`OpenDocument` -> `inspectExternalApk()`).
2. Jumlah salinan dipilih pada `BatchCloneDialog` (tanpa limit).
3. `PxCloneApp.runVirtualClone()` memanggil `cloneInstalledApp()` atau `cloneFromApkUri()` di `Dispatchers.IO`.
4. Engine membaca `core.users`, membuat slot `userId` via `core.createUser()`, lalu memanggil `core.installPackageAsUser()` (timeout `15 dtk` host / `25 dtk` `.apk`).
5. File sementara `cacheDir/imports/` dihapus di `finally`, lalu `listClones()` menyegarkan Dashboard.

## 4. Alur Menjalankan Klon

1. Ketuk kartu klon memanggil `VirtualContainerEngine.launchClone()` -> `BlackBoxCore.get().launchApk(packageName, userId)`.
2. `Bcore` meluncurkan klon di dalam Proxy Activity secara fullscreen tanpa bar host.
3. Status berjalan dicek real-time via `BActivityManager.get().getRunningAppProcesses(packageName, userId)`.
4. Observer `Lifecycle.Event.ON_RESUME` di `PxCloneApp.kt` otomatis memanggil `refreshVirtualClones()` saat pengguna kembali ke PX-Clone.

## 5. Integrasi GMS Virtual

`VirtualContainerEngine` membungkus `GmsCore` (`isGmsSupported`, `isGmsInstalled(0)`, `toggleGms(enable, 0)`). Saat aktif, paket layanan Google dipasang di ruang virtual, disaring dari `listClones()` memakai `GmsCore.isGoogleAppOrService(pkg)`, dan ditampilkan terpisah lewat `listGmsComponents()` di **Setelan → Komponen GMS Terpasang**.

## 6. Auto-Update dari GitHub Releases

`GitHubUpdater.checkLatestRelease()` mengecek `releases/latest` `pratamax00/px-clone` secara senyap saat startup (`PxCloneApp.kt`) maupun manual di `SettingsScreen.kt`. Jika lebih baru dari `BuildConfig.VERSION_NAME`, `FloatingUpdateBanner` muncul di Dashboard; `downloadApk()` mengunduh ke `cacheDir/updates/px-clone-update.apk` lalu `launchApkInstaller()` membuka installer via `FileProvider`.

## 7. Peta File (`app/src/main/java/com/pratamax/pxclone/`)

| File | Tanggung Jawab |
| :--- | :--- |
| `MainActivity.kt` | Entry UI, edge-to-edge, kunci refresh rate tertinggi, wiring dependensi. |
| `PxCloneApplication.kt` | Init `BlackBoxCore` dan `ClientConfiguration` dari `PxSettings`. |
| `core/engine/VirtualContainerEngine.kt` | Wrapper `BlackBoxCore`, `BActivityManager`, dan `GmsCore`. |
| `core/engine/CloneEngine.kt` | `DiagnosticLogger` (maks 60 baris) + `CloneRequest` & `AppSystemActions` (legacy). |
| `core/storage/PxStore.kt` | Model `PxSnapshot`/`CloneMeta`/`VirtualDeviceIdentity`/`PxSettings` & JSON `.pxclone`. |
| `core/updater/GitHubUpdater.kt` | Cek GitHub Releases API, unduh APK dengan progres, buka installer `FileProvider`. |
| `data/AppRepository.kt` | Baca aplikasi terinstall (`PackageManager`) dan cache ikon `ConcurrentHashMap`. |
| `ui/PxCloneApp.kt` | Root composable, state global, navigasi 3 rute, `BackHandler`, `ON_RESUME`. |
| `ui/components/PxCommonUi.kt` | `PxSplashScreen` (logo geometris `PX`), skeleton loading, chip bersama. |
| `ui/screens/DashboardScreen.kt` | Grid 3 kolom, Mode List, filter folder, banner floating update, opsi tekan lama. |
| `ui/screens/AddCloneScreen.kt` | Layar tambah klon, impor `.apk`, filter Utama/Sistem/Semua, `BatchCloneDialog`. |
| `ui/screens/CloneMenuSheet.kt` | Bottom sheet `⋮`, dialog ganti nama, memo, folder, dan Identitas Perangkat Virtual. |
| `ui/screens/SettingsScreen.kt` | Pengaturan sistem, toggle GMS + komponen GMS, backup/restore, updater, log. |
| `ui/theme/Theme.kt` | Palet AMOLED `PxColors`, `PxDarkColorScheme`, `PxTypography`. |
