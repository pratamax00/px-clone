# PX-Clone Roadmap

## Phase 0 — Repo & Cloud CI Setup
- [x] Create `.gitignore` (excluding `*.apk`, build artifacts, and keystores)
- [x] Create `README.md`, `ROADMAP.md`, and `LICENSE`
- [x] Configure GitHub Actions workflow (`.github/workflows/android-ci.yml`) for automatic APK builds
- [ ] Push initial commit to `https://github.com/pratamax00/px-clone`

## Phase 1 — UI/UX Design (FigCraft Local)
- [ ] Design Dark Mode Modern UI kit in `design/px-clone.figcraft` (390x844 mobile frames):
  - **01 - Installed Apps (Home)**: Search bar, filter chips (All / User / System), app list cards
  - **02 - Clone Configuration**: App name, package suffix, clone count, icon hue/badge customization
  - **03 - Cloning Progress**: Step-by-step live pipeline (Extract → Patch → Sign → Install)
  - **04 - Cloned Apps Manager**: Installed clones, quick launch, uninstall, re-clone
  - **05 - Settings**: Signing keystore options, cache cleaner, display refresh-rate info

## Phase 2 — 120Hz Android App Shell (Kotlin + Jetpack Compose)
- [x] Scaffold Gradle Android project (Kotlin 2.0, Jetpack Compose BOM, Material 3)
- [x] Configure explicit 120Hz / highest refresh rate support + edge-to-edge Dark Mode theme
- [x] Implement smooth spring-animated bottom navigation & screens (Home, Clones, Settings)
- [x] Read installed applications via `PackageManager` (`QUERY_ALL_PACKAGES`)

## Phase 3 — Core Static APK Cloning Engine (MVP)
- [ ] Extract base APK from `ApplicationInfo.sourceDir` (and detect Split APKs)
- [ ] Patch `AndroidManifest.xml` binary AXML (`packageName`, `android:label`, `provider authorities`, `permissions`)
- [ ] Patch `resources.arsc` package ID / label overrides where needed
- [ ] Zipalign & sign APK using APK Signature Scheme v2/v3 with local auto-generated keystore
- [ ] Install cloned APK via `PackageInstaller.Session`

## Phase 4 — Customization & Polish
- [ ] Icon color shift (hue/saturation), badge overlay (number/text), and custom image picker
- [ ] Export cloned APK to `Downloads/PX-Clone/`
- [ ] Clone presets & history persistence (Room / DataStore)

## Phase 5 — Testing & Releases
- [ ] Unit tests for binary manifest patcher and signer
- [ ] Automated GitHub Releases on version tags (`v0.1.0`, etc.)
