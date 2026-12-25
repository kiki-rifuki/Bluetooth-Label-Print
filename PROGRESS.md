# Progress migrasi Flutter

Dibaca di awal sesi.

- [x] Tahap 1: kerangka, tema, komponen, workflow build APK ke GitHub Release
- [x] Tahap 2: Bluetooth connect dan test print
- [x] Tahap 3: PDF, preview, bitmap/dither, batch print
- [ ] Tahap 4: label setting, Potong, AI Potong, About, popup, animasi

## Tahap 3

- Port native `PrinterSettings`, `SettingsStore`, `Raster`, `AutoCrop`, `PdfLabels`, `Tspl` ke `flutter/android`; `PdfChannel` menangani pilih banyak PDF (`ACTION_OPEN_DOCUMENT` + `EXTRA_ALLOW_MULTIPLE`, izin persisten), render preview, hitung label, simpan/muat setelan, dan `printBatch` dalam satu koneksi Bluetooth.
- UI: home state kosong/ada file (daftar file, salinan 1-99, hapus, total label), tombol TAMBAH PDF/PRINT/HAPUS SEMUA; preview label di tab Label/Potong/Bitmap; tab Bitmap berisi Tampilan Asli/Hasil, Mode Dither/Threshold, Invert, dan threshold 0-255; APPLY menyimpan setelan lalu kembali ke home.
- Batch print memakai `Raster.pack` 1-bit (threshold atau Floyd-Steinberg) dan `Tspl` yang sama dengan preview; error native diteruskan sebagai toast.
- State printer: setelan dan printer dibaca saat app dibuka; alamat printer tersimpan langsung dianggap siap sehingga banner "Printer belum tersambung" tidak muncul dan cetak langsung memakai alamat itu tanpa connect manual.
- Test Flutter: validasi/peta setelan, jumlah label, toggle Bitmap, persistensi printer via mock channel, alur tambah PDF + hitung label + print batch via mock channel. Test JUnit native di-port ke `flutter/android/app/src/test` (tidak dijalankan workflow CI yang hanya `flutter test`).
- Keputusan scope: kontrol Label, Potong/AI Potong, transform (rotasi/skala/offset), About, dan popup lanjutan tetap ditunda ke Tahap 4; PRINT batch langsung berjalan tanpa sheet konfirmasi.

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
