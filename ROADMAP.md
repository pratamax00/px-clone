# PX-Clone Roadmap

## Phase 0 — Repo & Cloud CI Setup
- [x] Initialize Git repo (`pratamax00/px-clone`) & `.gitignore` (excluding `*.apk` & `design/reff/`)
- [x] Configure GitHub Actions CI (`android-ci.yml`) & automated Releases (`release.yml`)
- [x] Complete project documentation (`README.md`, `CHANGELOG.md`, `ROADMAP.md`, `LICENSE`)

## Phase 1 — UI/UX Design (FigCraft Local)
- [x] Design 8-screen **AMOLED Monochrome** UI Kit in `design/px-clone.figcraft`:
  - `00 - Splash & Loading` (Geometric Twin-Prism Mark)
  - `01 - Dashboard Klon (Grid)` (4-col grid, per-app & green running badges, docked navbar)
  - `02 - Tambah Klon Aplikasi` (Pasang dari APK, segmented filter bar & list)
  - `03 - Duplikasi Aplikasi (Unlimited)`
  - `04 - Buat Folder`
  - `05 - Pengaturan Sistem (Lengkap)`
  - `06 - Menu Opsi Klon (⋮)`
  - `07 - Skeleton Loading`

## Phase 2 — Modular 120Hz Android App Shell
- [x] Modular Kotlin + Jetpack Compose + Material 3 architecture (`core/`, `data/`, `ui/`)
- [x] True `#000000` AMOLED Monochrome theme, 120Hz display mode lock & spring animations
- [x] Lightweight 120fps Skeleton Loading placeholders
- [x] Versioned local storage (`PxStore`, `schemaVersion = 1`) for Folders, Memos, Vault & `.pxclone` backup/restore
- [x] In-App GitHub Auto-Updater (`GitHubUpdater`) & Diagnostic Log viewer

## Phase 3 — Core Static APK Cloning Engine (MVP)
- [x] Extract base APK & import external `.apk` files via Android File Picker
- [x] Pure-Kotlin binary `AndroidManifest.xml` StringPool patcher (`AxmlManifestPatcher`)
- [x] Automatic 4-byte (`resources.arsc`) & 4KB (`.so`) ZIP alignment
- [x] Local persistent RSA-2048 keystore + APK Signature Scheme v1/v2/v3 (`apksig`)
- [x] Live 4-step `CloningProgressDialog` + `FileProvider` installation

## Phase 4 — Advanced Customization & Polish
- [ ] Re-Clone / Perbarui Klon in-place (preserve exact package name & signing key)
- [ ] Custom icon tinting, clone number badge overlay on launcher icon & custom gallery icon picker
- [ ] Split APK (App Bundle) merger / warning helper
- [ ] Export signed cloned APK directly to `Downloads/PX-Clone/`
- [ ] Real PIN / BiometricPrompt lock for Brankas Rahasia & locked clones

## Phase 5 — Testing & Stable Releases
- [ ] Unit tests for `AxmlManifestPatcher`, `PxStore` migrations, and `StaticApkCloner`
- [ ] Release signing keystore via GitHub Actions Secrets for seamless in-app upgrades
