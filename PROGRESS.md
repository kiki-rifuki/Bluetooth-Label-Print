# Progress migrasi Flutter

Dibaca di awal sesi.

- [x] Tahap 1: kerangka, tema, komponen, workflow build APK ke GitHub Release
- [x] Tahap 2: Bluetooth connect dan test print
- [ ] Tahap 3: PDF, preview, bitmap/dither, batch print
- [ ] Tahap 4: label setting, Potong, AI Potong, About, popup, animasi

## Tahap 2

- Port `BluetoothPrinter.kt` ke native channel Flutter (`PrinterChannel` + `BluetoothPrinter` di `flutter/android`), tetap RFCOMM SPP, fallback insecure ke secure, tulis per 512 byte. Tidak ada dependency Bluetooth baru.
- Permission `BLUETOOTH_CONNECT` diminta lewat native channel sebelum pilih printer; manifest membawa izin Bluetooth lama + baru.
- Flow: tombol BT/CONNECT buka sheet "Pilih printer", pilih printer -> connect -> simpan ke SharedPreferences (`labelprint`, key sama dengan versi lama) -> toast "Printer tersambung". Sheet punya tombol TEST PRINT kalau printer sudah tersimpan; hasil kirim toast.
- `Tspl` dan `PrinterSettings` label dasar di-port apa adanya; test print pakai bitmap pola (border, silang, checker) yang dikirim sebagai satu job header + label.
- Sheet dan toast memakai animasi DESIGN.md serta reduce-motion; header About, TAMBAH PDF, dan isi tab setelan masih placeholder.
- Connect diperkuat: cancelDiscovery, fetchUuidsWithSdp + daftar UUID di error, lalu fallback reflection `createRfcommSocket(1)`; socket gagal ditutup sebelum percobaan berikutnya.

## Tahap 1

- Proyek Flutter ada di `flutter/`; kode Kotlin lama dan workflow lama tidak diubah.
- Tema memakai token DESIGN.md; font Karla dan Oswald dibundel lokal.
- Komponen: `CtaButton`, `RoundButton`, `AppRow`, `BoxCard`. Shell punya header, tab Label/Potong/Bitmap dengan indikator animasi, transisi halaman, dan reduce-motion.
- Masih skeleton: tombol About, BT, TAMBAH PDF, APPLY nonaktif dan isi tab setelan masih placeholder; diisi di tahap berikutnya.
- Identitas: Labelprint, `com.kiki.labelprint.app`, minSdk 26, adaptive icon Printer M3.
- Workflow `.github/workflows/flutter-build.yml`: analyze, test, build release APK, upload artifact, lalu GitHub pre-release `flutter-pre-<run>` saat push ke main. Signing pakai secret yang sama dengan workflow lama, fallback debug key.
- Keputusan: Flutter dipin 3.50.4 (template resmi AGP 9.3.1, Kotlin 2.4.20, Gradle 9.5.0); signing config disiapkan sejak awal supaya rilis Flutter bisa pakai keystore yang ada.
