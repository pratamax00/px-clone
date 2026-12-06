# PX-Clone

Aplikasi **Android App Cloner** open-source yang ringan, **AMOLED Hitam Pekat (`#000000`)**, dan berjalan mulus di layar **120Hz/144Hz**. Dibangun dari nol menggunakan **Kotlin** + **Jetpack Compose** dengan mesin **Static APK Cloner** sehingga aplikasi hasil klon berjalan 100% fullscreen native tanpa bar/overlay yang menutupi layar.

![PX-Clone UI Preview](./design/preview.png)

---

## Fitur Utama
- **Static APK Cloning Engine (Android 8–16 Ready)**
  - Ekstrak APK terinstall maupun dari berkas `.apk` lokal (**Pasang dari Berkas APK**).
  - Patch binary `AndroidManifest.xml` (ganti `packageName`, `authorities` provider, dan label) tanpa merusak class DEX.
  - Alignment otomatis **4-byte (`resources.arsc`)** dan **16KB (`.so`)** untuk kompatibilitas Android 15/16.
  - Tanda tangan lokal **APK Signature Scheme v1/v2/v3** (`apksig` + keystore RSA-2048 lokal).
- **Klon Tanpa Batas (Unlimited)** — Gandakan 1, 5, 10, 25, atau ketik angka bebas tanpa limit maksimal.
- **Dashboard Grid 4 Kolom + Status Live** — Badge nomor per-aplikasi yang otomatis berubah **hijau** saat aplikasi sedang aktif, lengkap dengan filter **Folder**, pencarian cepat, dan docked bottom bar (**Hentikan** | **`+`** | **Setelan**).
- **Menu Opsi Klon (`⋮`)** — Ganti nama, **Catatan Akun / Memo**, pindah folder, kunci sandi, Brankas Rahasia, Klon +1, Klon Banyak, buka penyimpanan, dan hapus klon.
- **Cadangan `.pxclone` Berversi** — Ekspor & pulihkan folder, memo, dan preferensi lewat file JSON berversi (`schemaVersion = 1`).
- **Update Langsung dari Aplikasi** — Cek rilis terbaru di GitHub Releases, unduh APK dengan progress bar, dan pasang langsung dari menu **Pengaturan Sistem**.

---

## Cara Unduh & Pasang
1. Buka halaman [**Releases**](https://github.com/pratamax00/px-clone/releases) terbaru.
2. Unduh file **`PX-Clone-vX.Y.Z.apk`** (Signed Release APK, siap pasang di Android 8–16).
3. Pasang di HP Android kamu (izinkan pemasangan dari sumber ini jika diminta).
4. Untuk pembaruan berikutnya, cukup buka **Setelan → Periksa Pembaruan** langsung dari dalam aplikasi.

---

## Arsitektur Proyek
| Modul | Lokasi | Fungsi |
| :--- | :--- | :--- |
| **Cloning Engine** | `core/engine/` | `AxmlManifestPatcher`, `LocalKeystoreManager`, `StaticApkCloner`, `DiagnosticLogger` |
| **Storage & Backup** | `core/storage/` | `PxStore` (penyimpanan persisten + ekspor/impor `.pxclone`) |
| **In-App Updater** | `core/updater/` | `GitHubUpdater` (cek GitHub Releases API, unduh & pasang APK) |
| **App Scanner** | `data/` | `AppRepository` (scan `PackageManager` async + cache ikon 120fps) |
| **UI Screens** | `ui/screens/` | `DashboardScreen`, `AddCloneScreen`, `CloneMenuSheet`, `SettingsScreen` |
| **UI Components** | `ui/components/` | `PxSplashScreen` (Twin-Prism), `SkeletonGrid/List`, `CloningProgressDialog` |

---

## Dokumentasi Terkait
- [CHANGELOG.md](./CHANGELOG.md) — Riwayat perubahan tiap versi.
- [ROADMAP.md](./ROADMAP.md) — Rencana pengembangan bertahap.
- [LICENSE](./LICENSE) — Lisensi MIT Open Source.
