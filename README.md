# PX-Clone

Open-source, lightweight, **120Hz-ready** Android App Cloner built from scratch with **Kotlin**, **Jetpack Compose**, and **AMOLED Monochrome** design (`#000000`).

> **Hobby Project** — Standalone Static APK Cloner with unlimited clone count, zero background container overhead, and 100% fullscreen native app execution.

![PX-Clone UI Preview](./design/preview.png)

## Key Features
- **Static APK Cloning Engine** — Extracts APK, patches binary `AndroidManifest.xml` (`packageName`, provider `authorities`, label), aligns `resources.arsc` (4-byte) & `.so` native libraries (4KB), signs with **APK Signature Scheme v1/v2/v3** (`apksig` + local persistent RSA-2048 keystore), and installs standalone.
- **100% Fullscreen Native Clones** — Cloned apps run natively edge-to-edge without any container overlay bar covering the top UI.
- **Unlimited Clones & Batch Duplication** — Clone 1, 5, 10, 25, or type any custom number without artificial limits.
- **Install from Local `.apk` File** — Pick any `.apk` from Downloads/storage and clone it directly.
- **AMOLED Monochrome 120Hz UI** — True `#000000` black, docked bottom navigation (`Hentikan` | `+` | `Setelan`), 4-column dashboard grid with per-app clone badges (green when running), lightweight 120fps skeleton loading, and spring animations.
- **Organization & Backup (`.pxclone`)** — Folders, per-clone rename, account memos, versioned JSON backup/restore (`schemaVersion = 1`), and Diagnostic Log viewer.
- **In-App GitHub Auto-Updater** — Checks `pratamax00/px-clone` GitHub Releases, displays changelog, downloads APK with live progress, and installs directly from inside the app.

## Project Structure
```text
app/src/main/java/com/pratamax/pxclone/
├── MainActivity.kt                  # Edge-to-edge & automatic highest refresh rate lock (120Hz+)
├── core/
│   ├── engine/
│   │   ├── AxmlManifestPatcher.kt   # Pure-Kotlin binary AndroidManifest.xml StringPool patcher
│   │   ├── LocalKeystoreManager.kt  # Persistent local RSA-2048 PKCS#12 keystore generator
│   │   ├── StaticApkCloner.kt       # Extract, 4B/4KB align, v1/v2/v3 sign & FileProvider install
│   │   └── CloneEngine.kt           # App launch, storage settings, uninstall & DiagnosticLogger
│   ├── storage/
│   │   └── PxStore.kt               # Versioned persistent storage & .pxclone JSON backup/restore
│   └── updater/
│       └── GitHubUpdater.kt         # In-App GitHub Releases checker & APK downloader/installer
├── data/
│   └── AppRepository.kt             # Async PackageManager scanner & icon bitmap cache
└── ui/
    ├── PxCloneApp.kt                # Route orchestrator & Android ActivityResult launchers
    ├── components/
    │   ├── PxCommonUi.kt            # Twin-prism Splash screen, 120fps Skeleton placeholders
    │   └── CloningProgressDialog.kt # Live 4-step cloning pipeline modal
    ├── screens/
    │   ├── DashboardScreen.kt       # 4-col grid, folders, running badges & docked bottom nav
    │   ├── AddCloneScreen.kt        # Segmented filter, APK file import & unlimited batch dialog
    │   ├── CloneMenuSheet.kt        # Per-clone menu (rename, memo, folder, lock, vault, delete)
    │   └── SettingsScreen.kt        # All system settings, toggles, info dialogs & In-App Updater
    └── theme/
        └── Theme.kt                 # AMOLED Monochrome (#000000 / #141414 / #FFFFFF / #FF4D00)
```

## Releases & CI/CD
- **Android CI** (`.github/workflows/android-ci.yml`): Builds debug APK on every push to `main`.
- **Release APK** (`.github/workflows/release.yml`): Publishes downloadable APKs to GitHub Releases on every `v*` tag for the In-App Updater.

See [CHANGELOG.md](./CHANGELOG.md) and [ROADMAP.md](./ROADMAP.md) for version history and upcoming milestones.

## License
MIT License — see [LICENSE](./LICENSE).
