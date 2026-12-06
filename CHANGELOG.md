# Changelog

All notable changes to **PX-Clone** are documented in this file.

## [0.1.0-alpha] - 2026-12-06

### Added
- **Core Static APK Cloning Engine:**
  - Pure-Kotlin binary `AndroidManifest.xml` StringPool patcher (`AxmlManifestPatcher`) rewriting `packageName` and package-scoped `authorities`.
  - Automatic 4-byte (`resources.arsc`) and 4096-byte (`.so`) ZIP alignment for Android 11–15 compatibility.
  - Local persistent RSA-2048 PKCS#12 keystore generator (`LocalKeystoreManager`) + Google `apksig` v1/v2/v3 signing (`StaticApkCloner`).
  - Live 4-step `CloningProgressDialog` for single & unlimited batch cloning.
  - **Pasang dari Berkas APK** native file picker (`ActivityResultContracts.OpenDocument`).
- **AMOLED Monochrome 120Hz UI:**
  - True `#000000` AMOLED dark theme with geometric Twin-Prism brand mark and Splash Screen.
  - Automatic highest refresh rate display mode lock (120Hz/144Hz) + spring physics transitions.
  - Lightweight 120fps Skeleton Loading placeholders for Dashboard Grid and App List.
  - 4-column Dashboard Grid with per-app clone number badges (green when running), Folder filtering, and docked bottom navigation (`Hentikan` | `+` | `Setelan`).
  - Complete per-clone `CloneMenuSheet` (`⋮`): rename, account memo, move folder, lock toggle, vault hide, storage settings, and uninstall.
  - Complete `SettingsScreen` with all system sections, `(i)` info dialogs, Diagnostic Log viewer, and `.pxclone` backup/restore.
- **In-App GitHub Auto-Updater & CI/CD:**
  - `GitHubUpdater` checking `pratamax00/px-clone` latest GitHub Release with live download progress and in-app APK installation.
  - Automated `android-ci.yml` and `release.yml` GitHub Actions workflows.

### Fixed
- Excluded duplicate BouncyCastle `META-INF/versions/**` and `META-INF/BCKEY.*` packaging resources in `app/build.gradle.kts` to fix `mergeDebugJavaResource` on Android Gradle Plugin 8.7.
