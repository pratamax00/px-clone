# Product Requirements Document (PRD) — PX-Clone

Dokumen ini mendefinisikan tujuan produk, cakupan fitur, batasan teknis, dan kriteria selesai untuk **PX-Clone** (versi saat ini: `v0.4.1`, `versionCode = 20`).

## 1. Latar Belakang & Masalah

Pengguna Android yang mengelola lebih dari satu akun pada aplikasi yang sama (pesan instan, e-commerce, finansial, atau game) terbatasi karena sistem operasi hanya mengizinkan satu instance per package name.

Sebagian besar app cloner publik memiliki masalah berikut:
- Membutuhkan instalasi APK tambahan ke launcher sistem yang memicu installer berulang dan memenuhi daftar aplikasi HP.
- Mengandung iklan agresif, pelacak, atau berbayar (closed-source).
- Menampilkan bar overlay di atas aplikasi klon sehingga tidak fullscreen.
- Berukuran besar dan tidak memanfaatkan refresh rate tinggi pada layar modern (120Hz/144Hz).

PX-Clone hadir sebagai solusi open-source (MIT), ringan (~3.1 MB `arm64-v8a`), bebas iklan, dan bagian dari keluarga **PX Product** (`PX CLONE` & `PX PLAYER`).

## 2. Target Pengguna

| Segmen | Kebutuhan Utama |
| :--- | :--- |
| Pengguna multi-akun harian | Menjalankan beberapa akun WhatsApp, Telegram, e-commerce, atau aplikasi finansial terpisah di satu HP. |
| Power user & hobi | Mengatur banyak klon memakai folder, tag warna, memo akun, multi-select, brankas biometrik, dan spoof perangkat virtual tanpa limit. |
| Pengguna Android 14–16 | Membutuhkan virtual container ringan dan stabil di perangkat 64-bit modern tanpa akses root. |

## 3. Ruang Lingkup Aktif (v0.4.x)

- Virtual container berbasis `Bcore` (`BlackBoxCore`) untuk menggandakan aplikasi terinstall maupun berkas `.apk` lokal tanpa install APK baru, plus **Re-Clone** in-place tanpa hapus data login.
- Duplikasi tanpa batas (preset 1, 5, 10, 25, atau angka bebas) dengan opsi **GMS fleksibel per-klon** saat membuat maupun lewat switch di menu `⋮`.
- Dashboard Grid 3 kolom & Mode List, scroll horizontal folder, **Urutkan (Sort)**, **Tag Warna**, **Mode Multi-Select** (pindah folder/hentikan/hapus massal), status berjalan real-time, dan **Pintasan Layar Utama**.
- **Spoof ID Perangkat Nyata** (`DeviceSpoofer`) yang menyuntikkan profil `VirtualDeviceIdentity` ke `android.os.Build` saat proses klon dimulai.
- **Kunci Biometrik / PIN** (`BiometricPrompt`) untuk melindungi Brankas Rahasia dan klon terkunci (`isLocked`).
- **4 Tema Live** (`AMOLED`, `Dark`, `Light`, `System`) dan **3 Bahasa Live** (`Indonesia`, `English`, `中文`).
- Backup/restore konfigurasi `.pxclone` (`schemaVersion = 1`) dan auto-update GitHub Releases dengan kartu update in-app + ringkasan changelog.

## 4. Di Luar Cakupan

- Server backend, akun cloud, analitik, atau sinkronisasi daring.
- Monetisasi, iklan, atau fitur berbayar.
- Bypass DRM, pembayaran, atau anti-cheat tingkat kernel.
- Platform iOS, desktop, atau perangkat 32-bit lama (`armeabi-v7a`).
- Menulis ulang mesin virtualisasi Android dari nol.

## 5. Kriteria Selesai (Menuju v1.0)

- Stabilitas teruji pada perangkat Android 10–16 (64-bit) untuk aplikasi populer dengan dan tanpa GMS.
- Pengujian R8 release build terverifikasi bebas crash reflection di seluruh fitur utama.
- Unit test CI (`PxStoreAndUpdaterTest` dan tambahan uji serialisasi `.pxclone`) hijau di setiap rilis.

## 6. Batasan Teknis

- `minSdk = 24`, `compileSdk = 35`, `targetSdk = 28` (`app/build.gradle.kts`); `targetSdk = 28` dipertahankan demi eksekusi DEX/SO `Bcore` di Android 15–16.
- ABI target: khusus `arm64-v8a` (64-bit modern) dengan R8 Minify + Resource Shrinking.
- Bergantung pada modul pihak ketiga `Bcore`, `black-reflection`, dan `compiler` untuk virtualisasi proses, IPC, dan `GmsCore`.
- Aplikasi dengan verifikasi Play Integrity tingkat hardware dapat menolak berjalan di ruang virtual.
