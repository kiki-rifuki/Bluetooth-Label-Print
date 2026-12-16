# AGENTS.md

## Proyek
Labelprint: aplikasi Android buat print label ke printer thermal Xprinter XP-D4601B. Fitur utama: batch print banyak label sekaligus, dan potong (cut) banyak label sekaligus.

## Identitas aplikasi
- Nama aplikasi: Labelprint
- applicationId: com.labelprint.app
- Icon launcher: kosong dulu. Adaptive icon, background putih polos, foreground transparan. Jangan bikin atau download gambar icon.
- minSdk 26, targetSdk terbaru yang didukung CI.

## Lingkungan
- Dev di Termux (HP). Jangan jalanin Gradle atau Android SDK lokal.
- Build dan test cuma lewat GitHub Actions.
- Stack: Kotlin, Jetpack Compose, Material 3. Jaga dependency seminimal mungkin.
- Dilarang nambah library navigasi, DI, atau database. Navigasi pakai state biasa, simpan setting pakai SharedPreferences.

## Printer
- Model: XP-D4601B, thermal label.
- Bahasa perintah: TSPL. Kirim raw bytes, bukan PrintManager Android.
- Ukuran label, gap, density, speed diset lewat SIZE, GAP, DENSITY, SPEED di awal tiap job.
- Satu batch = satu job: kirim semua label berurutan, jangan buka koneksi baru per label.
- Jenis koneksi (USB, Bluetooth, LAN) dan ada tidaknya auto cutter: tanya Kiki, jangan nebak.
- Perintah harus sesuai manual XP-D4601B. Kalau ragu, tanya.

## Fitur inti
- Batch: input banyak label, tiap label punya teks dan jumlah salinan, semua dikirim dalam satu job.
- Potong: mode cut per label atau per batch, nilainya dari config.
- Ukuran label dan margin dibaca dari satu config, jangan di-hardcode di banyak tempat.

## UI
- Material 3, tema terang dan gelap ikut sistem, dynamic color boleh.
- Satu Activity, tiga layar yang ganti lewat state: Label, Pengaturan, Cetak.
- Layar Label: daftar label (teks + jumlah salinan), tombol tambah, hapus per item, tombol Cetak.
- Layar Pengaturan: ukuran label, gap, density, speed, mode potong, pilih printer.
- Layar Cetak: ringkasan job, progress, status sukses atau gagal beserta pesan error yang jelas.
- Tombol dan field minimal 48dp, semua elemen punya contentDescription.
- Semua string di strings.xml, bahasa Indonesia.
- Preview label sederhana boleh, tapi jangan bikin editor desain.

## Struktur
- app/src/main/java/com/labelprint/app: kode utama
- ui/: layar Compose
- printer/: koneksi dan generator perintah TSPL
- data/: model dan penyimpanan setting
- .github/workflows/build.yml: CI

## CI
- Trigger: push dan pull_request ke main.
- Langkah: checkout, setup JDK 17, setup Gradle, assembleDebug, upload APK sebagai artifact.
- Kalau gradlew belum ada, bootstrap pakai gradle/actions/setup-gradle lalu commit wrapper-nya.
- Jangan ubah workflow tanpa diminta.

## Alur kerja
1. Baca kode terkait sebelum nulis. Daftar semua file yang kena.
2. Ubah seminimal mungkin, tapi selesaikan semua bagian yang terdampak.
3. Commit kecil, pesan jelas, lalu git push.
4. Cek build: gh run watch atau gh run list --limit 1.
5. Kalau gagal: gh run view --log-failed. Cari akar masalah, fix sekali di kode bersama, push lagi.
6. Jangan bilang selesai sebelum CI hijau.

## Aturan kode
- Jangan tulis komentar deskripsi di kode.
- Shortcut yang punya batas ditandai: shortcut: <batas>, <kapan upgrade>.
- Jangan tambah dependency, abstraksi, atau fitur yang gak diminta.
- Jangan hapus validasi input, error handling, atau penanganan data hilang.
- Logika non-trivial (hitung layout batch, posisi potong, generator TSPL) wajib ada satu test kecil.

## Larangan
- Jangan edit file di luar scope tugas.
- Jangan commit secret, keystore, atau token.
- Jangan ganti nama aplikasi, applicationId, atau icon tanpa diminta.

## Selesai tiap tugas
Tutup dengan 1-2 baris: apa yang dilewati atau gak dicek, dan risikonya.

