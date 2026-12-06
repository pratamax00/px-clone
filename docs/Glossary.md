# Glosarium — PX-Clone

Daftar istilah teknis dan domain yang digunakan di dalam kode dan dokumentasi PX-Clone.

| Istilah | Arti | Muncul di mana |
| :--- | :--- | :--- |
| Klon | Salinan aplikasi Android yang berjalan terisolasi pada slot `userId` virtual di dalam PX-Clone. | `VirtualContainerEngine.kt`, `DashboardScreen.kt`, `CloneMenuSheet.kt` |
| Container | Ruang isolasi virtual tempat aplikasi klon dijalankan tanpa menginstall APK baru ke sistem HP. | `PxCloneApplication.kt`, `VirtualContainerEngine.kt`, `README.md` |
| Bcore | Modul Android pihak ketiga di repo ini yang membungkus mesin virtualisasi BlackBox beserta JNI native. | `Bcore/`, `app/build.gradle.kts`, `PxCloneApplication.kt` |
| BlackBox | Proyek open-source mesin virtualisasi Android (`top.niunaijun.blackbox`) yang menjadi inti `Bcore`. | `PxCloneApplication.kt`, `VirtualContainerEngine.kt`, `README.md` |
| GMS Virtual | Layanan Google Play Services (`GmsCore`) yang dipasang ke dalam ruang virtual agar Login Google berfungsi. | `VirtualContainerEngine.kt`, `SettingsScreen.kt` |
| Proxy Activity | Activity perantara milik `Bcore` yang menampung tampilan aplikasi klon secara fullscreen tanpa bar host. | `Bcore/` (manifest & proxy stack), `docs/Architecture.md` |
| AMOLED | Skema warna hitam pekat `#000000` dengan kontras tinggi untuk menghemat daya layar OLED. | `Theme.kt`, `PxCommonUi.kt`, `SettingsScreen.kt` |
| PxStore | Penyimpanan lokal berbasis `SharedPreferences` yang menyimpan snapshot JSON berversi (`schemaVersion = 1`). | `PxStore.kt`, `PxCloneApp.kt`, `PxCloneApplication.kt` |
| `.pxclone` | Ekstensi berkas cadangan JSON UTF-8 hasil ekspor `PxStore` (folder, memo, metadata klon, dan setelan). | `PxStore.kt`, `PxCloneApp.kt`, `SettingsScreen.kt` |
| `FLAG_SECURE` | Flag jendela Android yang memblokir tangkapan layar; dapat dinonaktifkan di container lewat `isDisableFlagSecure()`. | `PxCloneApplication.kt`, `SettingsScreen.kt` |
| Samarkan Root | Fitur `isHideRoot()` pada `Bcore` untuk menyembunyikan indikator root dari aplikasi perbankan atau game. | `PxCloneApplication.kt`, `SettingsScreen.kt` |
| Keystore | Berkas sertifikat kriptografi (`.jks`) penanda tangan APK rilis; disimpan permanen di secret `KEYSTORE_BASE64`. | `.github/workflows/build.yml`, `app/build.gradle.kts` |
| Virtual Device ID | Profil identitas perangkat virtual (Model HP, Brand, Android ID, IMEI, MAC, Build ID) per klon. | `PxStore.kt`, `CloneMenuSheet.kt` |
