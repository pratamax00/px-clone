# Riwayat Fase & Tonggak — PX-Clone

Dipindahkan dari `ROADMAP.md` ke `docs/Tasks.md`. Detail tiap rilis merujuk ke [CHANGELOG.md](../CHANGELOG.md).

## Fase 0 — Setup Repo & Cloud CI
Status: **selesai**
- [x] Inisialisasi repo `pratamax00/px-clone` dan `.gitignore` (abaikan `*.apk`, `design/reff/`, keystore)
- [x] Workflow GitHub Actions CI & rilis otomatis (digabung menjadi `.github/workflows/build.yml` pada `v0.2.0`)
- [x] Dokumentasi awal (`README.md`, `CHANGELOG.md`, `ROADMAP.md`, `LICENSE`)

## Fase 1 — Desain UI/UX (FigCraft Local)
Status: **selesai**
- [x] Desain UI Kit **AMOLED Monochrome** di `design/px-clone.figcraft` (berkembang dari 8 menjadi 11 layar hingga `v0.2.5`):
  - `00 - Splash & Loading`, `01 - Dashboard Klon`, `02 - Tambah Klon Aplikasi`, `03 - Duplikasi Aplikasi`
  - `04 - Buat Folder`, `05 - Pengaturan Sistem`, `06 - Menu Opsi Klon (⋮)`, `07 - Skeleton Loading`
  - `08 - Opsi Singkat (Tekan Lama)`, `09 - Identitas Perangkat Virtual`, `10 - Dashboard Mode List`

## Fase 2 — Kerangka Aplikasi Android 120Hz Modular
Status: **selesai**
- [x] Arsitektur modular Kotlin + Jetpack Compose + Material 3 (`core/`, `data/`, `ui/`)
- [x] Tema AMOLED `#000000` monokrom, kunci refresh rate tertinggi (`MainActivity.kt`), dan animasi spring
- [x] Skeleton Loading ringan (`PxCommonUi.kt`)
- [x] Penyimpanan lokal berversi (`PxStore`, `schemaVersion = 1`) dan backup/restore `.pxclone`
- [x] Auto-updater GitHub (`GitHubUpdater`) dan penampil Log Diagnostik (`DiagnosticLogger`)

## Fase 3 — Static APK Cloner (Diarsipkan sejak v0.2.0)
Status: **selesai (diganti Fase 3B)**
- [x] Ekstraksi base APK, impor `.apk`, patcher biner `AndroidManifest.xml`, ZIP alignment, dan penandatanganan v1/v2/v3
- [x] Digantikan oleh Virtual Container pada `v0.2.0` (lihat `docs/Decisions.md` ADR-002)

## Fase 3B — Virtual Container Engine (`Bcore`, v0.2.0–v0.2.5)
Status: **selesai**
- [x] Integrasi `Bcore`, `black-reflection`, dan `compiler` (`BlackBoxCore`)
- [x] Wrapper `VirtualContainerEngine.kt` (klon instan, impor `.apk`, launch fullscreen, stop, hapus)
- [x] Keystore rilis permanen via GitHub Secret `KEYSTORE_BASE64` untuk update in-place
- [x] Dukungan `BackHandler`, tekan lama opsi singkat, dan Mode List kartu individual
- [x] Toggle GMS nyata (`GmsCore`) + filter paket sistem GMS dari Home ke menu Komponen GMS Terpasang
- [x] Perbaikan status berjalan via `BActivityManager.getRunningAppProcesses` + refresh `ON_RESUME`
- [x] Modal `VirtualDeviceIdentity`, banner update floating in-app, dan logo geometris `PX`

## Fase 4 — Kustomisasi Lanjutan & Keamanan (v0.3.0–v0.4.0)
Status: **selesai**
- [x] Suntikkan `VirtualDeviceIdentity` ke hook runtime `Bcore` (`AppLifecycleCallback` + `DeviceSpoofer.kt`)
- [x] Perlindungan PIN / `BiometricPrompt` untuk Brankas Rahasia dan klon terkunci (`BiometricLockHelper.kt`)
- [x] Pintasan Home Screen untuk membuka klon langsung dari launcher HP (`ShortcutHelper.kt`)
- [x] Mode multi-select di Dashboard (pindah folder, hentikan, hapus massal)
- [x] Re-clone tanpa hapus data login, tag warna klon (`colorTagHex`), dan Urutkan (Sort)

## Fase 5 — Pengujian & Stabilisasi v1.0
Status: **berjalan**
- [x] Unit test `VirtualDeviceIdentity` & perbandingan versi `GitHubUpdater` berjalan otomatis di CI (`build.yml`)
- [x] Lokalisasi nyata (`id`, `en`, `zh`) + 4 tema live (`AMOLED`, `Dark`, `Light`, `System`)
- [x] Optimasi ringan: hapus `material-icons-extended`, fokus `arm64-v8a`, Lazy Load, `LruCache(60)`, R8 Minify + Shrink
- [ ] Pengujian kompatibilitas jangka panjang lintas perangkat Android 10–16 dengan dan tanpa GMS

## Rencana Berikutnya
1. Sambungkan `VirtualDeviceIdentity` ke hook perangkat `Bcore` agar *Acak ID Baru* langsung terbaca aplikasi klon.
2. Tambah verifikasi `BiometricPrompt` / PIN untuk Brankas Rahasia dan klon `isLocked = true`.
3. Konfirmasi kebutuhan GMS otomatis untuk slot `userId > 0`.
4. Tambah unit test Gradle di `.github/workflows/build.yml` untuk `PxStore` dan `GitHubUpdater`.
5. Bersihkan kode legacy tidak terpakai di `CloneEngine.kt` (`CloneRequest`, `AppSystemActions`).
