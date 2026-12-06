# PX-Clone

Aplikasi **Android Virtual App Cloner** open-source yang ringan, **AMOLED Hitam Pekat (`#000000`)**, dan berjalan mulus di layar **120Hz/144Hz**. Dibangun dengan **Kotlin** + **Jetpack Compose** di atas mesin **Virtual Container (`Bcore`)** — semua klon berjalan langsung di dalam PX-Clone **tanpa perlu install APK baru ke HP**, dan tampil **100% fullscreen** tanpa bar atas yang menutupi aplikasi.

Mesin container menggunakan BlackBox (github.com/FBlackBox/BlackBox).

![PX-Clone UI Preview](./design/preview.png)

## Dokumentasi

| Dokumen | Isi |
| :--- | :--- |
| [docs/PRD.md](./docs/PRD.md) | Latar belakang, target pengguna, ruang lingkup MVP, dan batasan teknis |
| [docs/Tasks.md](./docs/Tasks.md) | Riwayat fase pengerjaan, tonggak, dan rencana berikutnya |
| [docs/Architecture.md](./docs/Architecture.md) | Lapisan arsitektur, pemisahan kode vs `Bcore`, alur inti, dan peta file |
| [docs/Decisions.md](./docs/Decisions.md) | Architecture Decision Records (ADR-001 s.d. ADR-006) |
| [docs/Domain-Rules.md](./docs/Domain-Rules.md) | Aturan filter GMS, penomoran klon, Virtual Device ID, backup, dan status running |
| [docs/Data-Storage.md](./docs/Data-Storage.md) | Lokasi penyimpanan, skema `PxStore` (`schemaVersion = 1`), dan format `.pxclone` |
| [docs/Glossary.md](./docs/Glossary.md) | Daftar istilah teknis dan domain PX-Clone |
| [AGENTS.md](./AGENTS.md) | Aturan kerja, invarian wajib, dan alur rilis untuk agent/kontributor |

---

## Fitur Utama
- **Virtual Container Engine (`Bcore`, Android 8–16 Ready)**
  - Klon aplikasi langsung di dalam ruang virtual PX-Clone **tanpa install APK baru** (baik dari aplikasi terinstall di HP maupun dari berkas `.apk` lokal).
  - Tampilan aplikasi klon **100% fullscreen native** tanpa bar/overlay yang menutupi bagian atas layar.
  - Mendukung fitur container nyata: **Samarkan Root**, **Izinkan Tangkapan Layar (`FLAG_SECURE`)**, dan **Notifikasi Latar Belakang**.
- **Klon Tanpa Batas (Unlimited)** — Gandakan 1, 5, 10, 25, atau ketik angka bebas tanpa limit maksimal; langsung muncul di dashboard dalam hitungan detik.
- **Dashboard Grid 4 Kolom + Status Running Real-Time** — Badge nomor per-aplikasi otomatis berubah **hijau** saat klon sedang berjalan, tombol **Hentikan** di navbar bawah benar-benar mematikan klon aktif, lengkap dengan filter **Folder**.
- **Menu Opsi Klon (`⋮`)** — Ganti nama, **Catatan Akun / Memo**, pindah folder, kunci sandi, Brankas Rahasia, Klon +1, Klon Banyak, hentikan paksa, dan hapus klon instan.
- **Cadangan `.pxclone` Berversi** — Ekspor & pulihkan folder, memo, dan preferensi lewat berkas JSON berversi (`schemaVersion = 1`).
- **Update Langsung dari Aplikasi** — Cek rilis terbaru di GitHub Releases, unduh APK dengan progress bar, dan pasang langsung dari menu **Pengaturan Sistem**.

---

## Cara Unduh & Pasang
1. Buka halaman [**Releases**](https://github.com/pratamax00/px-clone/releases) terbaru.
2. Unduh **`PX-Clone-vX.Y.Z.apk`** (Signed Release APK, mendukung Android 8–16).
3. Pasang di HP Android kamu.
4. Untuk pembaruan berikutnya, buka **Setelan → Periksa Pembaruan** langsung dari dalam aplikasi.

---

## Arsitektur Proyek
| Modul | Lokasi | Fungsi |
| :--- | :--- | :--- |
| **Virtual Engine** | `Bcore/`, `black-reflection/`, `compiler/` | Mesin virtualisasi Android (`BlackBoxCore`) + hook native JNI |
| **Engine Wrapper** | `app/.../core/engine/` | `VirtualContainerEngine`, `DiagnosticLogger` |
| **Storage & Backup** | `app/.../core/storage/` | `PxStore` (Folder, Memo, Vault, Preferensi, `.pxclone` JSON) |
| **In-App Updater** | `app/.../core/updater/` | `GitHubUpdater` (cek GitHub Releases API, unduh & pasang APK) |
| **UI Screens** | `app/.../ui/screens/` | `DashboardScreen`, `AddCloneScreen`, `CloneMenuSheet`, `SettingsScreen` |

---

## Dokumentasi Terkait
- [CHANGELOG.md](./CHANGELOG.md) — Riwayat perubahan tiap versi.
- [docs/Tasks.md](./docs/Tasks.md) — Riwayat fase dan rencana pengembangan bertahap.
- [LICENSE](./LICENSE) — Lisensi MIT Open Source.
