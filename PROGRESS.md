# Progress migrasi Flutter

Dibaca di awal sesi.

- [x] Tahap 1: kerangka, tema, komponen, workflow build APK ke GitHub Release
- [ ] Tahap 2: Bluetooth connect dan test print
- [ ] Tahap 3: PDF, preview, bitmap/dither, batch print
- [ ] Tahap 4: label setting, Potong, AI Potong, About, popup, animasi

## Tahap 1

- Proyek Flutter ada di `flutter/`; kode Kotlin lama dan workflow lama tidak diubah.
- Tema memakai token DESIGN.md; font Karla dan Oswald dibundel lokal.
- Komponen: `CtaButton`, `RoundButton`, `AppRow`, `BoxCard`. Shell punya header, tab Label/Potong/Bitmap dengan indikator animasi, transisi halaman, dan reduce-motion.
- Masih skeleton: tombol About, BT, TAMBAH PDF, APPLY nonaktif dan isi tab setelan masih placeholder; diisi di tahap berikutnya.
- Identitas: Labelprint, `com.kiki.labelprint.app`, minSdk 26, adaptive icon Printer M3.
- Workflow `.github/workflows/flutter-build.yml`: analyze, test, build release APK, upload artifact, lalu GitHub pre-release `flutter-pre-<run>` saat push ke main. Signing pakai secret yang sama dengan workflow lama, fallback debug key.
- Keputusan: Flutter dipin 3.50.4 (template resmi AGP 9.3.1, Kotlin 2.4.20, Gradle 9.5.0); signing config disiapkan sejak awal supaya rilis Flutter bisa pakai keystore yang ada.
