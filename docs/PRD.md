# Product Requirements Document (PRD) — PX-Clone

Dokumen ini mendefinisikan tujuan produk, cakupan fitur, batasan teknis, dan kriteria selesai untuk **PX-Clone** (versi saat ini: `v0.2.5`, `versionCode = 8`).

## 1. Latar Belakang & Masalah

Pengguna Android yang mengelola lebih dari satu akun pada aplikasi yang sama (pesan instan, e-commerce, finansial, atau game) terbatasi karena sistem operasi hanya mengizinkan satu instance per package name.

Sebagian besar app cloner publik memiliki masalah berikut:
- Membutuhkan instalasi APK tambahan ke launcher sistem yang memicu installer berulang dan memenuhi daftar aplikasi HP.
- Mengandung iklan agresif, pelacak, atau berbayar (closed-source).
- Menampilkan bar overlay di atas aplikasi klon sehingga tidak fullscreen.
- Tidak memanfaatkan refresh rate tinggi pada layar modern (120Hz/144Hz).

PX-Clone hadir sebagai solusi open-source (MIT), ringan, bebas iklan, bertema AMOLED `#000000` monokrom dengan mesin virtual container.

## 2. Target Pengguna

| Segmen | Kebutuhan Utama |
| :--- | :--- |
| Pengguna multi-akun harian | Menjalankan beberapa akun WhatsApp, Telegram, e-commerce, atau aplikasi finansial terpisah di satu HP. |
| Power user & hobi | Mengatur banyak klon memakai folder, memo akun, brankas rahasia, dan identitas perangkat virtual tanpa limit. |
| Pengguna Android 14–16 | Membutuhkan virtual container stabil di Android terbaru tanpa akses root. |

## 3. Ruang Lingkup MVP (v0.2.x)

- Virtual container berbasis `Bcore` (`BlackBoxCore`) untuk menggandakan aplikasi terinstall maupun berkas `.apk` lokal tanpa install APK baru.
- Duplikasi tanpa batas (preset 1, 5, 10, 25, atau angka bebas).
- Dashboard Grid 3 kolom dan Mode List dengan pencarian, filter folder, status berjalan real-time, tekan lama (opsi singkat), dan menu lengkap (`⋮`).
- Metadata lokal lewat `PxStore` (`schemaVersion = 1`): ganti nama, folder, memo akun, Brankas Rahasia, dan modal Identitas Perangkat Virtual (Acak ID).
- Pengaturan container: Samarkan Root, Izinkan Tangkapan Layar (`FLAG_SECURE`), Notifikasi Latar Belakang, serta toggle GMS + daftar Komponen GMS Terpasang.
- Backup dan restore konfigurasi ke berkas `.pxclone` (JSON berversi).
- Auto-update GitHub Releases dengan banner floating in-app dan Log Diagnostik.

## 4. Di Luar Cakupan

- Server backend, akun cloud, analitik, atau sinkronisasi daring.
- Monetisasi, iklan, atau fitur berbayar.
- Bypass DRM, pembayaran, atau anti-cheat tingkat kernel.
- Platform iOS atau desktop; khusus Android.
- Menulis ulang mesin virtualisasi Android dari nol.

## 5. Kriteria Selesai (Menuju v1.0)

Kriteria berikut bersifat usulan dari kondisi kode dan **perlu konfirmasi** dari Adit:
- `VirtualDeviceIdentity` benar-benar disuntikkan ke hook runtime `Bcore` (saat ini baru tersimpan di `PxStore`).
- Brankas Rahasia dan klon terkunci dilindungi `BiometricPrompt` / PIN nyata.
- Teruji stabil pada Android 10–16 untuk aplikasi populer dengan dan tanpa GMS.
- Unit test untuk `PxStore` dan `GitHubUpdater` berjalan otomatis di CI.

## 6. Batasan Teknis

- `minSdk = 24`, `compileSdk = 35`, `targetSdk = 28` (`app/build.gradle.kts`); `targetSdk = 28` dipertahankan demi eksekusi DEX/SO `Bcore` di Android 15–16.
- ABI didukung: `arm64-v8a` dan `armeabi-v7a`.
- Bergantung pada modul pihak ketiga `Bcore`, `black-reflection`, dan `compiler` untuk virtualisasi proses, IPC, dan `GmsCore`.
- Aplikasi dengan proteksi Play Integrity tingkat hardware dapat menolak berjalan di ruang virtual.
