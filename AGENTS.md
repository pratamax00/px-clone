# AGENTS.md — Panduan Agent untuk PX-Clone

File ini berisi aturan wajib bagi AI agent maupun kontributor yang bekerja di repo `pratamax00/px-clone`. Standar lintas produk PX Suite berada di `D:\Data Adit\project\px-standards\`.

## 1. Lingkungan & Batas

| Komponen | Spesifikasi |
| :--- | :--- |
| Platform | Android (`minSdk = 24`, `compileSdk = 35`, `targetSdk = 28`) |
| Bahasa & UI | Kotlin, Jetpack Compose (`compose-bom:2024.12.01`), Material 3 |
| Toolchain Build | JDK 21 (Temurin), Gradle `8.11.1`, NDK stabil bawaan runner CI |
| ABI & Optimasi | Khusus `arm64-v8a`; R8 `isMinifyEnabled = true` + `isShrinkResources = true` |
| CI/CD | GitHub Actions tunggal di `.github/workflows/build.yml` (unit test + release APK) |
| Branch utama | `main`; tag rilis memakai format `vX.Y.Z` (mis. `v0.4.1`) |

`lint { checkReleaseBuilds = false; abortOnError = false }` di `app/build.gradle.kts` disengaja karena `targetSdk = 28` dibutuhkan oleh `Bcore` di Android 15–16.

## 2. Batas Kode Adit vs `Bcore`

- **Kode milik proyek**: seluruh 19 file `.kt` di `app/src/main/java/com/pratamax/pxclone/`, unit test di `app/src/test/`, serta resource di `app/src/main/res/`.
- **Kode pihak ketiga**: `Bcore/`, `black-reflection/`, dan `compiler/` (Java/C++ dari proyek BlackBox).
- **Aturan keras**: **JANGAN mengubah `Bcore/`, `black-reflection/`, atau `compiler/` kecuali terpaksa** untuk bug fatal atau kompatibilitas OS yang tidak bisa diatasi dari wrapper `app/`.
- Semua pemanggilan ke `Bcore` harus melewati `PxCloneApplication.kt` atau `VirtualContainerEngine.kt`, bukan langsung dari lapisan UI.

## 3. Invarian Wajib

1. **Keystore rilis PERMANEN**: build rilis di CI memakai secret `KEYSTORE_BASE64`. Jangan pernah mengganti, menghapus, atau mem-commit berkas `.jks`/`.keystore` ke repo. Mengganti keystore memutus jalur update in-place bagi seluruh pengguna.
2. **Kompatibilitas `schemaVersion`**: `PxStore` menggunakan `schemaVersion = 1`. Setiap perubahan skema JSON harus menjaga backward-compatibility dengan berkas backup `.pxclone` versi sebelumnya.
3. **Aturan R8/ProGuard `Bcore`**: jangan menghapus aturan `-keep` untuk `top.niunaijun.blackbox.**`, `black.**`, `me.weishu.reflection.**`, `DeviceSpoofer`, dan `PxStore` di `app/proguard-rules.pro`.
4. **Filter GMS di Dashboard**: paket `GmsCore.isGoogleAppOrService(pkg)` wajib tetap disaring dari Home Dashboard dan hanya tampil di menu Komponen GMS Terpasang.
5. **Tanpa `SharedPreferences` di `attachBaseContext()`**: `PxStore` baru boleh dibaca di `PxCloneApplication.onCreate()` untuk menghindari deadlock saat inisialisasi `Bcore`.
6. **File aset wajib `Bcore`**: `.gitignore` menyertakan pengecualian `!Bcore/src/main/assets/*.jar` — jangan hapus aturan ini.
7. **Sinkronisasi wajib UI ↔ FigCraft**: setiap perubahan desain UI di kode Compose **wajib** disinkronkan juga ke `design/px-clone.figcraft` (layar terkait dan papan `11 - Component Kit & Design Tokens`), diverifikasi lewat screenshot, lalu diekspor ulang ke `design/preview.png`.
8. **Standar Logo 1:1 PX Product**: logo `PX CLONE` wajib menjaga rasio kotak 1:1 (`92dp` in-app, `84×84` FigCraft, `108×108` adaptive icon) dengan monogram `PX` + wordmark `#D4D4D8` seragam dengan `PX PLAYER`.
9. **Tanpa `material-icons-extended`**: gunakan ikon core atau tambah `ImageVector` inline ringan di `ui/components/PxIcons.kt` agar APK tetap ramping (~3 MB).

## 4. Peta Struktur Kode

```text
px-clone/
├── .github/workflows/build.yml   # Unit Test + Build & Release APK otomatis
├── app/
│   ├── build.gradle.kts          # Versi, signingConfig, R8, arm64-v8a
│   ├── proguard-rules.pro        # Aturan -keep wajib Bcore & DeviceSpoofer
│   ├── src/test/java/...         # Unit tests (PxStoreAndUpdaterTest.kt)
│   └── src/main/java/com/pratamax/pxclone/
│       ├── MainActivity.kt       # FragmentActivity + kunci 120Hz + shortcut launch
│       ├── PxCloneApplication.kt # Init BlackBoxCore + AppLifecycleCallback
│       ├── core/engine/          # VirtualContainerEngine, DeviceSpoofer, ShortcutHelper, CloneEngine
│       ├── core/security/        # BiometricLockHelper
│       ├── core/storage/         # PxStore
│       ├── core/updater/         # GitHubUpdater
│       ├── data/                 # AppRepository (LruCache)
│       └── ui/                   # PxCloneApp, components/ (PxCommonUi, PxIcons), screens/, theme/ (Theme, Strings)
├── Bcore/, black-reflection/, compiler/  # Mesin virtual container pihak ketiga
├── design/                       # Aset FigCraft (px-clone.figcraft, preview.png)
└── docs/                         # Dokumentasi standar PX Project
```

## 5. Alur Build & Rilis

1. Naikkan `versionCode` dan `versionName` di `app/build.gradle.kts`.
2. Catat perubahan pada `CHANGELOG.md` di bagian paling atas.
3. Push ke branch `main` untuk memicu `testReleaseUnitTest` + `assembleRelease`.
4. Buat dan push tag `vX.Y.Z` untuk menerbitkan GitHub Release berisi `PX-Clone-vX.Y.Z.apk` secara otomatis.

## 6. Aturan Commit & Changelog

- Gunakan format Conventional Commits ringkas: `feat(vX.Y.Z): ...`, `fix(vX.Y.Z): ...`, `perf(vX.Y.Z): ...`, atau `docs: ...`.
- Ikuti format `CHANGELOG.md`: heading `## [vX.Y.Z] — YYYY-MM-DD` diikuti daftar butir **tebal judul fitur:** penjelasan singkat berbahasa Indonesia.

## 7. Yang Tidak Boleh Dilakukan

- Jangan commit berkas `*.apk`, `*.aab`, `*.jks`, `*.keystore`, `keystore.properties`, atau folder `design/reff/`.
- Jangan decompile, bongkar, atau menyalin kode dari APK pihak ketiga mana pun.
- Jangan mengarang API `Bcore` atau field `PxStore` tanpa membaca kode sumbernya terlebih dahulu.
- Jangan menampilkan badge teks `120Hz` di antarmuka; kunci refresh rate tinggi berjalan senyap di latar belakang.
