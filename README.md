# PX-Clone

Aplikasi **Android Virtual App Cloner** open-source yang super ringan (**~3.1 MB `arm64-v8a`**), mendukung **4 tema live** (`AMOLED #000000`, `Dark`, `Light`, `System`), **3 bahasa live** (`Indonesia`, `English`, `中文`), dan berjalan mulus di layar **120Hz/144Hz**. Dibangun dengan **Kotlin** + **Jetpack Compose** di atas mesin **Virtual Container (`Bcore`)** — semua klon berjalan langsung di dalam PX-Clone **tanpa perlu install APK baru ke HP** dan tampil **100% fullscreen**.

Mesin container menggunakan BlackBox (github.com/FBlackBox/BlackBox).

![PX-Clone UI Preview](./design/preview.png)

## Dokumentasi

| Dokumen | Isi |
| :--- | :--- |
| [docs/PRD.md](./docs/PRD.md) | Latar belakang, target pengguna, ruang lingkup aktif, dan batasan teknis |
| [docs/Tasks.md](./docs/Tasks.md) | Riwayat fase pengerjaan, tonggak, dan rencana menuju `v1.0` |
| [docs/Architecture.md](./docs/Architecture.md) | Lapisan arsitektur, pemisahan kode vs `Bcore`, alur inti, dan peta 19 file `.kt` |
| [docs/Decisions.md](./docs/Decisions.md) | Architecture Decision Records (`ADR-001` s.d. `ADR-007`) |
| [docs/Domain-Rules.md](./docs/Domain-Rules.md) | Aturan GMS per-klon, DeviceSpoofer, Biometrik, Multi-Select, Re-Clone, dan backup |
| [docs/Data-Storage.md](./docs/Data-Storage.md) | Lokasi penyimpanan, skema `PxStore` (`schemaVersion = 1`), dan format `.pxclone` |
| [docs/Glossary.md](./docs/Glossary.md) | Daftar istilah teknis dan domain PX-Clone |
| [AGENTS.md](./AGENTS.md) | Aturan kerja, invarian wajib, standar logo 1:1 PX Product, dan alur rilis |

---

## Fitur Utama
- **Virtual Container Engine (`Bcore`, Android 8–16 Ready)**
  - Klon aplikasi terinstall maupun berkas `.apk` lokal **tanpa install APK baru** dan **100% fullscreen native**.
  - **GMS Fleksibel Per-Klon:** pilih aktif/nonaktif GMS saat membuat klon atau ubah kapan saja lewat toggle di menu `⋮`; paket sistem Google otomatis disembunyikan dari Home.
  - **Perbarui Klon (`Re-Clone`):** perbarui versi APK klon dari HP tanpa menghapus data login.
  - Pengaturan container nyata: **Samarkan Root**, **Izinkan Tangkapan Layar (`FLAG_SECURE`)**, dan **Notifikasi Latar Belakang**.
- **Dashboard 3 Kolom & Mode List + Multi-Select**
  - Scroll horizontal folder, tombol **Urutkan** (*Aktif*, *A–Z*, *#No*), **Tag Warna** 7 pilihan, status berjalan real-time, tekan lama opsi singkat, dan **Mode Pilih Banyak** (pindah folder/hentikan/hapus massal).
- **Privasi & Identitas Perangkat**
  - **Spoof ID Perangkat Nyata (`DeviceSpoofer`):** acak Model HP, Brand, Android ID, IMEI, MAC, & Build ID yang disuntikkan saat klon berjalan.
  - **Kunci Biometrik / PIN (`BiometricPrompt`):** melindungi **Brankas Rahasia** dan klon terkunci.
  - **Pintasan Layar Utama:** taruh ikon klon langsung di Home Screen Android.
- **4 Tema Live, 3 Bahasa Live, Backup `.pxclone` & Auto-Update**
  - Ganti tema (`AMOLED`/`Dark`/`Light`/`System`) dan bahasa (`ID`/`EN`/`ZH`) seketika tanpa restart.
  - Ekspor/pulihkan konfigurasi `.pxclone` berversi dan update in-app langsung dari GitHub Releases.

---

## Cara Unduh & Pasang
1. Buka halaman [**Releases**](https://github.com/pratamax00/px-clone/releases) terbaru.
2. Unduh **`PX-Clone-vX.Y.Z.apk`** (Signed Release APK `arm64-v8a`, ~3.1 MB, Android 8–16).
3. Pasang di HP Android kamu.
4. Untuk pembaruan berikutnya, gunakan kartu update in-app di Dashboard atau **Setelan → Periksa Pembaruan**.

---

## Arsitektur Proyek
| Modul | Lokasi | Fungsi |
| :--- | :--- | :--- |
| **Virtual Engine** | `Bcore/`, `black-reflection/`, `compiler/` | Mesin virtualisasi Android (`BlackBoxCore`) + hook native JNI |
| **Engine & Security** | `app/.../core/engine/`, `app/.../core/security/` | `VirtualContainerEngine`, `DeviceSpoofer`, `ShortcutHelper`, `BiometricLockHelper`, `DiagnosticLogger` |
| **Storage & Updater** | `app/.../core/storage/`, `app/.../core/updater/` | `PxStore` (`.pxclone` JSON `v1`), `GitHubUpdater` (API + changelog ringkas) |
| **UI & Theme** | `app/.../ui/` | `DashboardScreen`, `AddCloneScreen`, `CloneMenuSheet`, `SettingsScreen`, `Theme`, `Strings`, `PxIcons` |

---

## Dokumentasi Terkait
- [CHANGELOG.md](./CHANGELOG.md) — Riwayat perubahan tiap versi.
- [docs/Tasks.md](./docs/Tasks.md) — Riwayat fase dan rencana pengembangan bertahap.
- [LICENSE](./LICENSE) — Lisensi MIT Open Source.
