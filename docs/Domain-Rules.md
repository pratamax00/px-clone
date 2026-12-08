# Aturan Domain (Domain Rules) — PX-Clone

Aturan bisnis yang berlaku pada kode PX-Clone (`v0.4.1`). Setiap aturan diverifikasi langsung dari kode sumber.

## 1. Aturan Filter Paket & GMS Fleksibel Per-Klon

- **Daftar aplikasi sumber (`AppRepository.kt`)**:
  - `context.packageName` (PX-Clone sendiri) selalu dikecualikan.
  - Aplikasi dipilah menjadi **Utama** (`FLAG_SYSTEM == 0`), **Sistem** (`FLAG_SYSTEM != 0`), dan **Semua** (`AddCloneScreen.kt`), dimuat **lazy** saat pengguna membuka layar `+` (`ensureHostAppsLoaded()`).
- **Dashboard klon (`VirtualContainerEngine.kt`)**:
  - Seluruh paket `GmsCore.isGoogleAppOrService(pkg)` (Play Services, GSF, Play Store, ConfigUpdater, dll.) **wajib disembunyikan** dari `listClones()` agar Home Dashboard bersih.
  - Paket GMS terpasang tetap dapat dipantau di **Setelan → Komponen GMS Terpasang** (`listGmsComponents()`).
- **Cakupan GMS**: pilihan GMS ditentukan saat membuat klon di `BatchCloneDialog` (nilai awal mengikuti `settings.defaultGmsForNewClones`, default `false`) dan dapat diubah kapan saja per-klon di `CloneMenuSheet` (`toggleGms(enable, app.userId)`).

## 2. Aturan Penomoran, Slot & Re-Clone

- Identitas unik klon adalah `instanceKey = "$packageName#$userId"` (`VirtualCloneItem`).
- `cloneNumber` dihitung berurutan per `packageName` lintas `userId` (`#1`, `#2`, dst.).
- Jumlah duplikasi tidak dibatasi (minimal `1` di `BatchCloneDialog`); pencarian slot memakai pengaman iterasi `guard < count + 200`.
- Timeout per slot: `15 detik` (aplikasi terinstall), `25 detik` (impor `.apk`), dan `20 detik` (`reclonePackage()`).
- **Re-Clone (`reclonePackage`)**: menghentikan proses klon lalu memanggil `installPackageAsUser()` in-place untuk menyinkronkan versi APK terbaru dari HP tanpa menghapus data login klon.

## 3. Aturan ID Perangkat Virtual (`VirtualDeviceIdentity` & `DeviceSpoofer`)

- Disimpan per klon di `CloneMeta.deviceIdentity` (`PxStore.kt`).
- `VirtualDeviceIdentity.random()` mengacak: `model` & `brand` (7 preset), `androidId` (16 hex), `imei` (15 digit berawalan `"86"`), `macAddress` (locally-administered unicast), dan `buildId` (`TP1A.220905.001.<1000..9998>`).
- Diinisialisasi saat menu **ID Perangkat** dibuka bila `null`, dan diacak ulang lewat tombol **Acak ID Baru**.
- **Injeksi Runtime**: `PxCloneApplication.onCreate()` mendaftarkan `AppLifecycleCallback.beforeCreateApplication()` yang memanggil `DeviceSpoofer.apply(identity)` untuk memperbarui `android.os.Build` (`MODEL`, `BRAND`, `MANUFACTURER`, `DEVICE`, `PRODUCT`, `ID`, `DISPLAY`, `FINGERPRINT`) saat proses klon dimulai.

## 4. Aturan Folder, Tag Warna, Sort, Multi-Select, Brankas & Kunci Biometrik

- **Folder**: nama tidak boleh kosong atau duplikat. Dashboard menampilkan chip `Semua` + daftar folder yang dapat di-scroll horizontal, plus tombol **+ Buat Folder** langsung di dialog **Pilih Folder**.
- **Tag Warna (`colorTagHex`)**: 7 pilihan warna di `CloneMenuSheet` tampil sebagai titik warna & border halus pada kartu klon.
- **Urutkan (`DashboardSortMode`)**: 3 mode — `RUNNING` (*Aktif dulu*), `NAME` (*A–Z*), dan `NUMBER` (*#Nomor*).
- **Multi-Select**: diaktifkan dari menu tekan lama (`Pilih Banyak`), mengubah bottom bar menjadi **Action Bar Massal** (Pindah Folder, Hentikan, Hapus). Tombol Back keluar dari mode seleksi.
- **Brankas Rahasia & Kunci Sandi (`BiometricLockHelper`)**: masuk ke Brankas Rahasia maupun membuka klon dengan `isLocked == true` (dari Dashboard atau Pintasan Home Screen) **wajib melewati verifikasi `BiometricPrompt`** (sidik jari, face unlock, atau PIN/pola HP).

## 5. Aturan Backup `.pxclone`, Status Running & Container Flags

- **Backup `.pxclone`**: JSON UTF-8 `schemaVersion = 1` mencakup `folders`, `cloneMeta` (termasuk `deviceIdentity`, `colorTagHex`, `memo`, `isLocked`, `isHiddenInVault`), dan `settings`. Tidak mencakup APK, data login `Bcore`, atau keystore.
- **Status Running**: dicek lewat `BActivityManager.get().getRunningAppProcesses(packageName, userId)` dan di-refresh pada startup, `ON_RESUME`, `800 ms` pasca-launch, serta pasca-stop/hapus. Tombol **Hentikan Paksa** nonaktif (`enabled = false`) saat klon tidak berjalan.
- **Container Flags (`PxCloneApplication.kt`)**: `isHideRoot()` (`hideRoot`, default `true`), `isEnableDaemonService()` (`bgNotification`, default `false`), dan `isDisableFlagSecure()` (`allowScreenshot`, default `false`). `PxStore` tidak boleh dibaca di `attachBaseContext()`.
