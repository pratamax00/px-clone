# Changelog

Catatan perubahan resmi **PX-Clone**.

## [v0.1.1] — 2026-12-06
### Diperbaiki (Android 15/16 & Infinix XOS)
- **Adaptive Icon Resmi (`@mipmap/ic_launcher` & `ic_launcher_round`)**: Mengganti referensi vector langsung di `AndroidManifest.xml` dengan `<adaptive-icon>` standar Android agar tidak ditolak package parser Android 16 / XOS.
- **Signed Release APK di CI & Releases**: Workflow `android-ci.yml` dan `release.yml` kini mem-build **`assembleRelease`** bertanda tangan RSA-2048 (`v1/v2/v3`, `debuggable = false`) bukan lagi APK debug.
- **Alignment 16KB untuk Android 15/16**: `StaticApkCloner` kini menyelaraskan library `.so` pada batas **16384-byte (16KB)** + `useLegacyPackaging = false` di Gradle.
- **Keamanan Patch Manifest (`AxmlManifestPatcher`)**: Hanya menulis ulang `packageName` utama dan `authorities`/permission spesifik agar nama class Activity/Service di DEX tidak ikut berubah.
- **Dokumentasi Rapi**: Pembaruan `README.md`, `CHANGELOG.md`, dan `ROADMAP.md` berbahasa Indonesia.

## [v0.1.0] — 2026-12-06
### Ditambahkan
- Arsitektur modular Kotlin + Jetpack Compose + Material 3 (`AMOLED #000000`, auto-lock 120Hz/144Hz).
- Mesin awal **Static APK Cloner** (`AxmlManifestPatcher`, `LocalKeystoreManager`, `StaticApkCloner`, `CloningProgressDialog`).
- Dashboard Grid 4 kolom, badge per-aplikasi + status running hijau, docked navbar, Skeleton Loading 120fps, dan **Pasang dari Berkas APK**.
- Penyimpanan persisten `PxStore` (`schemaVersion = 1`), Folder, Memo Akun, Backup `.pxclone`, dan **In-App GitHub Updater**.
