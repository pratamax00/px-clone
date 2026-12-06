# Changelog

Catatan perubahan resmi **PX-Clone**.

## [v0.2.0] — 2026-12-06
### Perubahan Besar — Migrasi ke Virtual Container Engine (`Bcore`)
- **Jalan Langsung di Dalam PX-Clone (Tanpa Install APK Baru):** Mengganti Static APK Cloner dengan mesin virtual container `Bcore` (`BlackBoxCore`, mendukung Android 8–16). Tap `+ Klon` langsung menambahkan klon ke dashboard tanpa memicu installer Android.
- **100% Fullscreen Native:** Proxy Activity container berjalan tanpa bar judul host, sehingga tidak ada bar yang menutupi bagian atas aplikasi klon.
- **Status Running & Hentikan Real-Time:** Badge nomor klon otomatis berubah **hijau** saat aplikasi sedang aktif, dan tombol **Hentikan** di docked navbar benar-benar menghentikan proses klon yang berjalan.
- **Integrasi Pengaturan Container Nyata:** Switch **Samarkan Root**, **Izinkan Tangkapan Layar (`FLAG_SECURE`)**, dan **Notifikasi Latar Belakang** kini langsung terhubung ke `ClientConfiguration` `Bcore`.
- **1 Workflow CI/Release Tunggal:** Menggabungkan `android-ci.yml` dan `release.yml` menjadi satu workflow rapi (`build.yml`).

## [v0.1.1] — 2026-12-06
- Adaptive Icon resmi (`@mipmap/ic_launcher`), Signed Release APK, dan dokumentasi berbahasa Indonesia.

## [v0.1.0] — 2026-12-06
- Rilis awal arsitektur modular Kotlin + Jetpack Compose AMOLED Monochrome 120Hz, Dashboard 4 kolom, Skeleton Loading, `PxStore`, dan In-App GitHub Updater.
