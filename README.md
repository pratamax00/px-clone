# PX-Clone

Open-source, lightweight, **120Hz-ready** Android App Cloner built from scratch with **Kotlin**, **Jetpack Compose**, and **Material 3** (Dark Mode Modern).

> **Hobby Project** — Built for personal learning and experimentation with Android APK packaging, manifest patching, signing, and high-refresh-rate Jetpack Compose UI.

## Features (Planned & In Progress)
- **Static APK Cloning Engine** — Clones installed apps into standalone APKs with isolated `packageName`, app label, and custom icon/badge (zero background container overhead).
- **120Hz Smooth UI** — Built with Jetpack Compose, spring-based physics animations, edge-to-edge layout, and explicit high-refresh-rate display mode selection.
- **Dark Mode Modern** — Clean obsidian surface hierarchy, subtle elevation, and responsive transitions.
- **Automated Cloud Builds** — Built automatically via GitHub Actions on every push.

## Architecture
- **UI**: Kotlin + Jetpack Compose + Material 3 + Navigation Compose
- **Core Engine**: Pure Kotlin/JVM static APK extractor, binary XML/resource patcher, APK v2/v3 signer, and Android `PackageInstaller` integration.
- **Design**: Local FigCraft UI kit (`design/px-clone.figcraft`).

## Build via GitHub Actions
Every push to `main` triggers `.github/workflows/android-ci.yml` to compile and upload a debug APK artifact (`px-clone-debug-apk`).

## Roadmap
See [ROADMAP.md](./ROADMAP.md) for the full phase-by-phase plan.

## License
MIT License — see [LICENSE](./LICENSE).
