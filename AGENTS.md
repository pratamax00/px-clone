# AGENTS.md — Panduan Agent untuk PX-Clone

File ini berisi aturan wajib bagi AI agent maupun kontributor yang bekerja di repo `pratamax00/px-clone`.

## 1. Lingkungan & Batas

| Komponen | Spesifikasi |
| :--- | :--- |
| Platform | Android (`minSdk = 24`, `compileSdk = 35`, `targetSdk = 28`) |
| Bahasa & UI | Kotlin, Jetpack Compose (`compose-bom:2024.12.01`), Material 3 |
| Toolchain Build | JDK 21 (Temurin), Gradle `8.11.1`, NDK stabil bawaan runner CI |
| ABI | `arm64-v8a`, `armeabi-v7a` |
| CI/CD | GitHub Actions tunggal di `.github/workflows/build.yml` |
| Branch utama | `main`; tag rilis memakai format `vX.Y.Z` (mis. `v0.2.5`) |

`lint { checkReleaseBuilds = false; abortOnError = false }` di `app/build.gradle.kts` disengaja karena `targetSdk = 28` dibutuhkan oleh `Bcore` di Android 15–16.

## 2. Batas Kode Adit vs `Bcore`

- **Kode milik proyek**: seluruh 14 file `.kt` di `app/src/main/java/com/pratamax/pxclone/` beserta resource di `app/src/main/res/`.
- **Kode pihak ketiga**: `Bcore/`, `black-reflection/`, dan `compiler/` (~265 file Java/C++ dari proyek BlackBox).
- **Aturan keras**: **JANGAN mengubah `Bcore/`, `black-reflection/`, atau `compiler/` kecuali terpaksa** untuk bug fatal atau kompatibilitas OS yang tidak bisa diatasi dari wrapper `app/`. Perubahan sembarangan di `Bcore` berisiko merusak hooking Binder/JNI lintas versi Android dan menyulitkan pembaruan upstream.
- Semua pemanggilan ke `Bcore` harus melewati `PxCloneApplication.kt` atau `VirtualContainerEngine.kt`, bukan langsung dari lapisan UI.

## 3. Invarian Wajib

1. **Keystore rilis PERMANEN**: build rilis di CI memakai secret `KEYSTORE_BASE64`. Jangan pernah mengganti, menghapus, atau mem-commit berkas `.jks`/`.keystore` ke repo. Mengganti keystore memutus jalur update in-place bagi seluruh pengguna yang sudah memasang aplikasi.
2. **Kompatibilitas `schemaVersion`**: `PxStore` menggunakan `schemaVersion = 1`. Setiap perubahan skema JSON harus menjaga backward-compatibility dengan berkas backup `.pxclone` versi sebelumnya.
3. **Tema AMOLED `#000000` monokrom**: pertahankan palet di `Theme.kt` (latar `#000000`, permukaan `#141414`, CTA `#FFFFFF`, hijau `#22C55E` khusus indikator berjalan). Hindari tema warna-warni atau gradien berat.
4. **Filter GMS di Dashboard**: paket `GmsCore.isGoogleAppOrService(pkg)` wajib tetap disaring dari Home Dashboard dan hanya tampil di menu Komponen GMS Terpasang.
5. **Tanpa `SharedPreferences` di `attachBaseContext()`**: `PxStore` baru boleh dibaca di `PxCloneApplication.onCreate()` untuk menghindari deadlock saat inisialisasi `Bcore`.
6. **File aset wajib `Bcore`**: `.gitignore` menyertakan pengecualian `!Bcore/src/main/assets/*.jar` — jangan hapus aturan ini.
7. **Sinkronisasi wajib UI ↔ FigCraft**: setiap perubahan desain UI di kode Compose **wajib** disinkronkan juga ke `design/px-clone.figcraft` (layar terkait dan papan `11 - Component Kit & Design Tokens`), diverifikasi lewat screenshot agar identik dengan kode, lalu diekspor ulang ke `design/preview.png`.

## 4. Peta Struktur Kode

```text
px-clone/
├── .github/workflows/build.yml   # Build & Release APK otomatis
├── app/
│   ├── build.gradle.kts          # Versi, signingConfig, dependensi
│   └── src/main/java/com/pratamax/pxclone/
│       ├── MainActivity.kt       # Entry UI + kunci 120Hz
│       ├── PxCloneApplication.kt # Init BlackBoxCore + ClientConfiguration
│       ├── core/engine/          # VirtualContainerEngine.kt, CloneEngine.kt
│       ├── core/storage/         # PxStore.kt
│       ├── core/updater/         # GitHubUpdater.kt
│       ├── data/                 # AppRepository.kt
│       └── ui/                   # PxCloneApp.kt, components/, screens/, theme/
├── Bcore/, black-reflection/, compiler/  # Mesin virtual container pihak ketiga
├── design/                       # Aset FigCraft (px-clone.figcraft, preview.png)
└── docs/                         # Dokumentasi arsitektur, PRD, ADR, aturan domain
```

## 5. Alur Build & Rilis

1. Naikkan `versionCode` dan `versionName` di `app/build.gradle.kts`.
2. Catat perubahan pada `CHANGELOG.md` di bagian paling atas.
3. Push ke branch `main` untuk memicu verifikasi build CI (`gradle :app:assembleRelease`).
4. Buat dan push tag `vX.Y.Z` untuk menerbitkan GitHub Release berisi `PX-Clone-vX.Y.Z.apk` secara otomatis.

## 6. Aturan Commit & Changelog

- Gunakan format Conventional Commits ringkas: `feat(vX.Y.Z): ...`, `fix(vX.Y.Z): ...`, atau `docs: ...`.
- Ikuti format `CHANGELOG.md`: heading `## [vX.Y.Z] — YYYY-MM-DD` diikuti daftar butir **tebal judul fitur:** penjelasan singkat berbahasa Indonesia.

## 7. Yang Tidak Boleh Dilakukan

- Jangan commit berkas `*.apk`, `*.aab`, `*.jks`, `*.keystore`, `keystore.properties`, atau folder `design/reff/`.
- Jangan decompile, bongkar, atau menyalin kode dari APK pihak ketiga mana pun.
- Jangan mengarang API `Bcore` atau field `PxStore` tanpa membaca kode sumbernya terlebih dahulu.
- Jangan menampilkan badge teks `120Hz` di antarmuka; kunci refresh rate tinggi berjalan senyap di latar belakang.
