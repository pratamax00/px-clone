# Architecture Decision Records (ADR) — PX-Clone

Catatan keputusan arsitektur utama PX-Clone beserta konteks dan konsekuensinya (`v0.4.1`).

## ADR-001: Memakai BlackBox (`Bcore`) sebagai Mesin Container
- **Konteks**: Virtualisasi aplikasi Android tanpa root menuntut hooking Binder IPC, ActivityManager, PackageManager, ContentProvider, isolasi penyimpanan, dan JNI native lintas Android 8–16. Membangun mesin ini dari nol oleh satu pengembang tidak realistis.
- **Keputusan**: Menggunakan proyek open-source BlackBox (`Bcore`, paket `top.niunaijun.blackbox`, beserta `black-reflection` dan `compiler`), dibungkus tipis di `VirtualContainerEngine.kt` dan `PxCloneApplication.kt`.
- **Konsekuensi**: Isolasi multi-user, GMS (`GmsCore`), dan eksekusi fullscreen langsung tersedia tanpa root. Sebaliknya, repo menampung modul pihak ketiga berukuran besar, `targetSdk` tertahan di `28` (`app/build.gradle.kts`) demi eksekusi DEX/SO di Android 15–16, dan stabilitas rendah-level bergantung pada `Bcore`.

## ADR-002: Migrasi dari Static APK Cloner (`v0.1.x`) ke Virtual Container (`v0.2.0`)
- **Konteks**: Pada `v0.1.0`–`v0.1.1`, PX-Clone memodifikasi `AndroidManifest.xml`, mengganti package name, lalu menandatangani ulang APK agar diinstall ke sistem. Cara ini lambat, memicu Package Installer berulang, sering gagal pada Split APK / signature check, dan memenuhi launcher HP.
- **Keputusan**: Menghentikan Static APK Cloner dan bermigrasi penuh ke Virtual Container (`Bcore`) mulai `v0.2.0`. Klon dipasang ke slot `userId` virtual di dalam PX-Clone tanpa install APK ke host.
- **Konsekuensi**: Pembuatan klon menjadi instan dan mendukung jumlah tak terbatas tanpa mengotori launcher. Konsekuensinya, data seluruh klon terikat pada penyimpanan internal PX-Clone — uninstall PX-Clone otomatis menghapus semua klon.

## ADR-003: Kotlin + Jetpack Compose + Material 3, Bukan Java/XML
- **Konteks**: Lapisan UI PX-Clone membutuhkan antarmuka 120Hz yang responsif dengan banyak dialog interaktif, tema reaktif, dan lokalisasi live tanpa restart.
- **Keputusan**: Seluruh kode karya Adit di `app/src/main/java/com/pratamax/pxclone/` (19 file `.kt`) ditulis dengan Kotlin, Jetpack Compose (`compose-bom:2024.12.01`), Material 3, dan Coroutines. Java hanya ada pada modul pihak ketiga `Bcore`.
- **Konsekuensi**: Pengembangan UI, transisi, tema live, dan i18n jauh lebih ringkas dan cepat. Konsekuensinya, build mewajibkan Kotlin 2.x, Compose compiler plugin, dan JDK 21.

## ADR-004: Tema AMOLED `#000000` sebagai Default + 4 Mode Tema Live & Target 120Hz
- **Konteks**: PX-Clone mengutamakan identitas AMOLED hitam pekat `#000000` yang hemat daya OLED dan halus di 120Hz/144Hz, namun pengguna juga membutuhkan fleksibilitas tema Gelap, Terang, dan Ikuti Sistem (`v0.2.7`).
- **Keputusan**: Menetapkan `AMOLED` (`#000000`) sebagai default, dengan 4 palet reaktif (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) via `LocalPxColors` di `Theme.kt` plus penyesuaian status/nav bar otomatis. `MainActivity.enableHighestRefreshRate()` mengunci refresh rate tertinggi secara senyap.
- **Konsekuensi**: Identitas AMOLED tetap terjaga sambil mendukung preferensi tema terang/sistem secara instan tanpa restart.

## ADR-005: Keystore Rilis Permanen di GitHub Secret `KEYSTORE_BASE64`
- **Konteks**: Tanpa keystore tetap, CI membuat keystore baru tiap build sehingga tanda tangan APK berubah dan Android menolak update timpa langsung (*package conflicts*).
- **Keputusan**: Menyimpan satu keystore RSA-2048 permanen di GitHub Actions Secret `KEYSTORE_BASE64` (`.github/workflows/build.yml` dan `app/build.gradle.kts`) untuk semua build rilis.
- **Konsekuensi**: In-app update (`GitHubUpdater`) dapat menimpa versi lama tanpa kehilangan data klon. **Risiko kritis**: mengganti atau kehilangan keystore ini membuat **semua pengguna eksisting tidak bisa update** dan terpaksa uninstall dulu (seluruh data klon virtual hilang).

## ADR-006: Penyimpanan Lokal `PxStore` dengan `schemaVersion = 1` (JSON Berversi)
- **Konteks**: Aplikasi menyimpan data ringan (folder, metadata klon, identitas perangkat virtual, tag warna, setelan) sekaligus butuh ekspor/impor cadangan `.pxclone` yang portabel.
- **Keputusan**: Menyimpan satu snapshot JSON di `SharedPreferences` (`px_clone_store`, key `px_snapshot_v1`) dengan `schemaVersion = 1` (`PxStore.kt`), memakai serializer yang sama untuk berkas `.pxclone`.
- **Konsekuensi**: Ringan tanpa overhead Room/SQLite dan mudah dimigrasikan lintas versi. Konsekuensinya, tidak cocok untuk data biner besar dan seluruh snapshot ditulis ulang setiap `save()`.

## ADR-007: Optimasi Ringan (`R8` + `arm64-v8a` Only + Ikon Inline `PxIcons`)
- **Konteks**: Pada `v0.3.2`, ukuran APK mencapai `13.50 MB` karena memuat `material-icons-extended`, library native 32-bit `armeabi-v7a`, serta tanpa R8 minification.
- **Keputusan**: Menghapus `material-icons-extended` (diganti 8 ikon inline di `PxIcons.kt`), memfokuskan ABI pada `arm64-v8a`, membatasi cache ikon dengan `LruCache(60)`, menerapkan lazy-load scan aplikasi host, serta mengaktifkan `isMinifyEnabled = true` + `isShrinkResources = true` dengan aturan `-keep` ketat untuk `Bcore` di `app/proguard-rules.pro`.
- **Konsekuensi**: Ukuran APK turun 77% dari `13.50 MB` menjadi **`3.11 MB`** (`v0.4.0`), startup lebih cepat, dan RAM lebih stabil. Konsekuensinya, perangkat 32-bit lama tidak didukung dan setiap penambahan library berbasis reflection wajib didaftarkan di `proguard-rules.pro`.
