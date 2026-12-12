# Changelog

Catatan perubahan resmi **PX-Clone**.

## [v0.6.3] — 2026-12-12
- **Bersihkan Cache Klon Kini Ikut Bersihkan Cache WebView:** Tombol **Bersihkan Cache Klon** yang sudah ada di menu `⋮` kini otomatis ikut menghitung & membersihkan cache internal `app_webview_*` (`Cache`, `Code Cache`, `GPUCache`, serta sisa folder WebView lama) tanpa menghapus sesi login, sehingga klon lama yang sempat kena `ERR_CACHE_MISS` bisa langsung pulih tanpa harus dihapus atau logout.

## [v0.6.2] — 2026-12-12
- **Perbaikan `WebView` `net::ERR_CACHE_MISS` (Akun Meta / Login In-App):** Mengizinkan pengecekan izin jaringan (`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`) dan meneruskan `packageName` host pada `IPackageManagerProxy.checkPermission` / `checkSelfPermission`, serta menormalkan suffix direktori `WebView.setDataDirectorySuffix` di `BActivityThread` (tanpa karakter `:`) agar halaman WebView di dalam aplikasi klon (seperti Akun Meta `accountscenter.meta.com`) dapat dimuat normal.

## [v0.6.1] — 2026-12-12
- **Perbaikan Buka Tautan Eksternal & Account Center di Dalam Klon:** Menambahkan daftar browser host (Chrome, Samsung Internet, Firefox, Edge, Brave, Opera, Mi Browser, OPPO/ColorOS, Vivo, Via, dll.) ke `AppSystemEnv` `Bcore` serta fallback `ACTION_VIEW` bersih di `ActivityManagerCommonProxy` agar aplikasi klon (seperti Muse Account Center, OAuth, dan Chrome Custom Tabs) dapat membuka tautan web dengan lancar ke browser HP.

## [v0.6.0] — 2026-12-09
- **Katalog Spoof Perangkat Lengkap (18 Brand • 120+ Tipe HP):** Pemilih bertingkat **Brand → Tipe HP** dengan pencarian instan (*Samsung, Google, Xiaomi, POCO, Redmi, OPPO, Vivo, iQOO, OnePlus, Realme, ASUS/ROG, Nothing, Infinix, Tecno, Motorola, Sony, Honor, Huawei*) lengkap dengan kode model asli.
- **Pengaturan Lanjutan (Advanced) Saat Membuat Klon Baru:** Kini di dialog tambah klon bisa langsung atur **Tipe HP (Spoof / Acak per klon / Asli)**, **Nama Klon Kustom**, **Folder Tujuan**, **Tag Warna**, **Sematkan di Atas (Pin ★)**, dan **Kunci Biometrik / PIN** sebelum klon dibuat.

## [v0.5.0] — 2026-12-09
- **Penyimpanan, Bersihkan Cache & Reset Data per Klon:** Menu `⋮` kini menampilkan ukuran `Data` & `Cache` ruang virtual tiap klon secara real-time, lengkap dengan tombol **Bersihkan Cache Klon** (tanpa logout) dan **Reset Data Klon** (dengan konfirmasi aman).
- **Pin / Sematkan Klon Favorit (★):** Sematkan klon penting dari menu `⋮` atau tekan lama agar selalu tampil paling atas di Dashboard (dengan ikon bintang amber `★`) apa pun mode sortirnya.
- **Sheet Kelola Klon Aktif:** Menekan tombol **Hentikan** di bottom bar kini membuka bottom sheet daftar klon yang sedang berjalan untuk menghentikan satu per satu atau klik **Hentikan Semua**.
- **Preset Perangkat Nyata di Spoof ID (`DeviceSpoofer`):** Tambah 10 preset HP populer (*Galaxy S24 Ultra*, *Pixel 9 Pro*, *Xiaomi 14 Pro*, *OnePlus 12*, *ROG Phone 8*, *POCO F6 Pro*, *iQOO 12*, *Vivo X100 Pro*, *OPPO Find X7 Ultra*, *Nothing Phone 2*) yang bisa dipilih 1-tap + opsi kembalikan ke perangkat asli.

## [v0.4.5] — 2026-12-09
- **Samakan Alur & Banner Pembaruan dengan PX-Player:** Menghapus ring progres putih palsu (`72%`) pada kartu update sebelum tombol **Perbarui** ditekan, serta menyamakan tombol **Cek Pembaruan** di Setelan agar saat versi baru ditemukan langsung kembali ke Dashboard menampilkan kartu update (dengan Snackbar notifikasi, tanpa popup dialog terpisah).

## [v0.4.4] — 2026-12-09
- **Penyesuaian Ukuran & Posisi Snackbar:** Memperbesar kartu notifikasi Snackbar (`15sp` SemiBold, padding `20dp × 18dp`, radius `16dp`) dan mengangkat posisinya lebih tinggi (`bottom = 112dp`) agar jauh lebih lega dan mudah terbaca.

## [v0.4.3] — 2026-12-09
- **Perbaikan Ikon Tombol Sortir:** Mengganti karakter Unicode `↕` (yang tampil aneh di sebagian font Android) menjadi ikon vektor presisi `PxIcons.SwapVert` di samping label `Aktif` / `A–Z` / `#No`.
- **Snackbar Notifikasi Lebih Lega & Terangkat:** Memperbesar kartu notifikasi Snackbar (`14sp`, padding lega, border halus, elevasi) serta mengangkat posisinya (`bottom = 78dp`) agar tampil jelas di atas bar navigasi bawah.

## [v0.4.2] — 2026-12-08
- **Auto-Hapus Sisa APK Update:** Sisa berkas `*.apk` di cache internal (`cacheDir/updates/`) kini otomatis dibersihkan di background thread saat aplikasi dibuka setelah pembaruan.
- **Notifikasi Snackbar Saat Sudah Versi Terbaru:** Menekan **Cek Pembaruan** di Setelan kini langsung menampilkan notifikasi Snackbar ringkas (seragam dengan `PX-Player` dan notifikasi hentikan sesi) tanpa membuka popup dialog baru ketika versi sudah terbaru.

## [v0.4.1] — 2026-12-07
- **Perapian Bar Filter Folder & Urutkan:** Pill filter kini memiliki tinggi seragam `32dp` dengan border rapi, folder dapat di-scroll horizontal tanpa batas, dan dipisahkan garis vertikal tipis dari tombol `Urutkan` (`↕ Aktif` / `↕ A–Z` / `↕ #No`).

## [v0.4.0] — 2026-12-07
- **R8 Minify + Resource Shrinking:** Mengaktifkan optimasi R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) dengan aturan `-keep` khusus `Bcore`, `black.**`, dan `DeviceSpoofer` untuk memangkas ukuran APK & RAM DEX secara maksimal.
- **Mode Pilih Banyak (Multi-Select):** Masuk dari opsi tekan lama (`Pilih Banyak`), centang beberapa klon sekaligus, lalu lakukan **Pindah Folder massal**, **Hentikan massal**, atau **Hapus massal** dari action bar bawah.
- **Tag Warna Klon (`colorTagHex`) & Urutkan (`Sort`):** Pemilih 7 warna di menu `⋮` (tampil sebagai titik & aksen border halus pada kartu) + tombol `Urutkan` di Dashboard (*Aktif dulu*, *A–Z*, *#Nomor*).
- **Perbarui Klon (`Re-Clone`) Tanpa Hapus Data Login:** Menghidupkan opsi **Perbarui Klon** di menu `⋮` untuk menyinkronkan versi APK terbaru dari HP ke ruang virtual tanpa kehilangan sesi login.
- **Unit Test Otomatis di CI:** Menambahkan `PxStoreAndUpdaterTest` (`junit:4.13.2`) yang dijalankan otomatis oleh `.github/workflows/build.yml` sebelum build APK rilis.

## [v0.3.3] — 2026-12-07
- **Optimasi Ringan & Pangkas Ukuran APK (~6–7 MB):**
  - Menghapus `material-icons-extended` dan menggantinya dengan `PxIcons.kt` (ikon vektor inline super ringan).
  - **Lazy Load Daftar Aplikasi HP:** Pemindaian ratusan aplikasi HP kini baru berjalan saat tombol `+` ditekan (hemat CPU, baterai, & RAM saat membuka Dashboard).
  - **`LruCache(60)` untuk Ikon (`AppRepository.kt`):** Membatasi cache bitmap ikon agar pemakaian RAM selalu stabil.
  - **Cache Status GMS per `userId` (`VirtualContainerEngine.kt`):** Mengurangi panggilan IPC berulang saat memuat daftar klon.
  - **Fokus ABI 64-bit (`arm64-v8a`):** Memangkas library native 32-bit lama agar APK makin ramping untuk perangkat Android modern.

## [v0.3.2] — 2026-12-07
- **Standarisasi Logo 1:1 PX Product (`PX CLONE` ↔ `PX PLAYER`):** Menyamakan bobot huruf, warna `#D4D4D8`, proporsi 1:1 (`92dp` in-app, `84×84` FigCraft, `108×108` adaptive icon), dan gaya wordmark lintas produk PX.

## [v0.3.1] — 2026-12-07
- **Logo Se-Seri PX-Player (`PX` + `CLONE`):** Memperbarui ikon launcher (`ic_launcher_foreground.xml`), Splash Screen (`PxCommonUi.kt`), dan FigCraft menjadi monogram `PX` geometris dengan wordmark `C L O N E` di bawahnya, seragam dengan identitas visual PX-Player.

## [v0.3.0] — 2026-12-07
- **Dashboard Instan Tanpa Nunggu Scan Aplikasi HP:** Memisahkan `isLoadingClones` dan `isLoadingHostApps` di `PxCloneApp.kt` sehingga daftar klon di Dashboard tampil seketika tanpa menunggu pemindaian seluruh aplikasi sistem HP selesai.
- **Spoof ID Perangkat Nyata (`DeviceSpoofer.kt`):** Profil `VirtualDeviceIdentity` kini disuntikkan otomatis ke `android.os.Build` (`MODEL`, `BRAND`, `MANUFACTURER`, `DEVICE`, `PRODUCT`, `ID`, `DISPLAY`, `FINGERPRINT`) saat proses klon dimulai via `AppLifecycleCallback` di `PxCloneApplication.kt`.
- **Kunci Biometrik / PIN Nyata (`BiometricLockHelper.kt`):** Brankas Rahasia dan klon dengan `isLocked = true` kini dilindungi `BiometricPrompt` (sidik jari, face unlock, atau PIN/pola HP).
- **Pintasan Layar Utama (`ShortcutHelper.kt`):** Tambah opsi **Buat Pintasan Layar Utama** di menu `⋮` untuk menaruh ikon klon langsung di Home Screen Android dan membukanya dalam sekali tap.

## [v0.2.11] — 2026-12-07
- **Toggle GMS + Loading Spinner di Detail Klon (`⋮`):** Opsi GMS di `CloneMenuSheet` kini berupa Switch Toggle dengan spinner loading melingkar saat memproses pemasangan/penghapusan GMS.
- **Tombol Disabled Tidak Bisa Diketuk:** Aksi `Hentikan Paksa` saat aplikasi tidak berjalan kini benar-benar nonaktif (`enabled = false`) dan berwarna redup.
- **Buat Folder Baru Langsung dari Pindah Folder:** Dialog `Pilih Folder` di detail klon kini dilengkapi tombol `+ Buat Folder` yang langsung membuat folder & memindahkan klon.
- **Ikon Info Asli di Panduan Setelan:** Banner panduan di `SettingsScreen` kini menampilkan ikon `Icons.Rounded.Info` asli (bukan teks `(i)`).
- **Perbaikan Layout Preview FigCraft Screen 01:** Elemen Search Bar, Filter Pill, dan Grid pada `01 - Dashboard Klon` digeser rapi di bawah kartu update sehingga 100% bebas tumpang tindih.

## [v0.2.10] — 2026-12-07
- **Kartu Update Rapi Tanpa Menutupi UI:** Kartu pembaruan kini berada rapi di bawah header `PX-CLONE` tanpa stack peek, tanpa menutupi elemen UI lain, dengan tombol tutup `✕` di pojok kanan atas kartu, outer glow lembut, dan tap kartu untuk melihat changelog ringkas.

## [v0.2.9] — 2026-12-07
- **Ikon Aplikasi Asli di Detail Klon (`⋮`):** Header `CloneMenuSheet` kini menampilkan ikon aplikasi asli dari `AppRepository` (bukan huruf inisial).
- **Label "Memuat daftar klon..." di Skeleton Loading:** Indikator spinner mini + teks status ditambahkan di atas skeleton Grid & List.
- **Perapian Pemilih Tema & Bahasa:** Modal pilih tema kini menampilkan swatch warna per tema, modal bahasa menampilkan badge (`ID`/`EN`/`中`), dan kartu opsi berborder rapi.
- **Outer Glow & Modal Changelog Ringkas:** Floating Update Window kini memiliki outer glow/shadow lembut, dapat diketuk untuk melihat ringkasan perubahan terbaru (maks 4 poin inti tanpa clutter GitHub), berlaku juga di dialog Periksa Pembaruan.
- **Snackbar Instan Tanpa Antrean Delay:** Notifikasi bawah (pindah Dashboard/Brankas, tekan Hentikan, dll.) langsung menimpa snackbar lama seketika saat ada aksi baru.

## [v0.2.8] — 2026-12-07
- **Redesign Floating Update Window (Persis Referensi):** Kartu pembaruan kini benar-benar melayang (overlay) tepat di bawah header dengan efek stacked card di tepi bawah, ring progres `46dp` mengelilingi mini logo `PX`, progres `MB / MB` real-time, pill aksi tunggal `Perbarui`, dan chip melayang di pojok kanan bawah (`⌄` expand changelog + `✕` tutup).

## [v0.2.7] — 2026-12-07
- **Pengganti Tema Live (AMOLED, Gelap, Terang, Sistem):** Menambahkan pemilih tema di **Pengaturan Sistem → Tema Tampilan** yang langsung memperbarui seluruh palet UI dan warna status bar/nav bar secara instan tanpa restart.
- **Pengganti Bahasa Live (`Indonesia`, `English`, `中文`):** Menambahkan modul lokalisasi `Strings.kt` (`LocalPxStrings`) dan dialog pemilih bahasa di **Pengaturan Sistem → Bahasa Aplikasi**.
- **Sinkronisasi FigCraft:** Menambahkan layar **`12 - Pilih Tema & Bahasa`** beserta pratinjau Light Mode di `design/px-clone.figcraft`.

## [v0.2.6] — 2026-12-07
- **GMS Fleksibel Per-Klon:** Tambah switch **Dukungan Google Play (GMS)** saat membuat klon (`BatchCloneDialog`) dan opsi edit GMS per-klon di menu `⋮` (`CloneMenuSheet`), sementara switch di Setelan menjadi **Default GMS untuk Klon Baru**.
- **Notifikasi Update Floating Gaya MuseBox:** Banner pembaruan kini tampil rapi tepat di bawah header `PX-CLONE` tanpa menutupi judul, lengkap dengan ukuran APK (MB), ring progres melingkar, dan garis progres tipis di tepi bawah.
- **Pembersihan Kode Legacy:** Menghapus sisa `CloneRequest` dan `AppSystemActions` dari era Static Cloner di `CloneEngine.kt`.

## [v0.2.5] — 2026-12-07
- **Logo Geometris `PX` Baru:** Redesign ikon & Splash Screen menjadi monogram geometris tebal dengan potongan presisi `X` beraksen perak `#D4D4D8` di atas latar AMOLED hitam pekat `#000000`.

## [v0.2.4] — 2026-12-06
- **Perbaikan Status Berjalan Real-Time:** Mengganti cek proses klon ke `BActivityManager.get().getRunningAppProcesses(...)` + auto-refresh saat kembali ke aplikasi (`ON_RESUME`) agar status `Berjalan` & hitungan `N berjalan` akurat.
- **Filter Paket Sistem GMS dari Home Dashboard:** Paket sistem Google (`Google Play Services`, `ConfigUpdater`, `GSF`, dll.) disembunyikan otomatis dari Home Dashboard agar tetap bersih dan dipindahkan ke tempat khusus di **Setelan → Komponen GMS Terpasang**.
- **Logo Hitam Pekat AMOLED:** Ikon & Splash Screen diperbarui ke latar hitam pekat `#000000` dengan monogram **`PX`** putih `#FFFFFF` se-tema MuseBox versi dark.
- **Perbaikan Warna Menu Opsi Singkat:** Aksi `Hentikan Paksa` kini berwarna putih bersih (tidak lagi hijau).

## [v0.2.3] — 2026-12-06
- **ID Perangkat Virtual (Acak ID):** Tambah menu `ID Perangkat` di opsi klon (`⋮`) dengan modal *Identitas Perangkat Virtual* (Model HP, Brand, Android ID, IMEI, MAC Address, Build ID) + tombol `Acak ID Baru`.
- **Notifikasi Update Floating In-App:** Banner pil melayang otomatis di bagian atas Dashboard saat versi baru tersedia di GitHub Releases (bukan notifikasi sistem Android), lengkap dengan progres unduhan & pasang langsung.
- **Integrasi GMS (`GmsCore`):** Switch `Layanan Google Play (GMS)` di Setelan kini benar-benar memasang/menghapus GMS virtual via `GmsCore`.
- **Logo Baru Se-Tema MuseBox:** Ikon & Splash screen diperbarui menjadi squircle putih bersih `#FFFFFF` dengan monogram `PX` biru laut `#0284C7`.
- **Dashboard Mode List Lebih Rapi:** Tampilan List kini memakai kartu individual bergaya AMOLED dengan tombol `Buka` cepat, status real-time, dan menu `⋮` sejajar rapi.

## [v0.2.2] — 2026-12-06
- **Perbaikan Klon & Navigasi:** Optimasi kecepatan klon dengan timeout 15 detik, dukungan tombol kembali bawaan Android (`BackHandler`), keystore rilis permanen untuk update timpa langsung, opsi singkat tekan lama, dan tombol `⋮` yang lebih besar.

## [v0.2.0] — 2026-12-06
### Perubahan Besar — Migrasi ke Virtual Container Engine (`Bcore`)
- **Jalan Langsung di Dalam PX-Clone (Tanpa Install APK Baru):** Mengganti Static APK Cloner dengan mesin virtual container `Bcore` (`BlackBoxCore`, mendukung Android 8–16). Tap `+ Klon` langsung menambahkan klon ke dashboard tanpa memicu installer Android.
- **100% Fullscreen Native:** Proxy Activity container berjalan tanpa bar judul host, sehingga tidak ada bar yang menutupi bagian atas aplikasi klon.
- **Status Running & Hentikan Real-Time:** Badge nomor klon otomatis berubah **hijau** saat aplikasi sedang aktif, dan tombol **Hentikan** di docked navbar benar-benar menghentikan proses klon yang berjalan.
- **Integrasi Pengaturan Container Nyata:** Switch **Samarkan Root**, **Izinkan Tangkapan Layar (`FLAG_SECURE`)**, dan **Notifikasi Latar Belakang** kini langsung terhubung ke `ClientConfiguration` `Bcore`.
- **1 Workflow CI/Release Tunggal:** Menggabungkan `android-ci.yml` dan `release.yml` menjadi satu workflow rapi (`build.yml`).

## [v0.1.1] — 2026-12-06
- Adaptive Icon resmi (`@mipmap/ic_launcher`), Signed Release APK, dan dokumentasi berbahasa Indonesia.

## [v0.1.0] — 2026-12-06
- Rilis awal arsitektur modular Kotlin + Jetpack Compose AMOLED Monochrome 120Hz, Dashboard 4 kolom, Skeleton Loading, `PxStore`, dan In-App GitHub Updater.
