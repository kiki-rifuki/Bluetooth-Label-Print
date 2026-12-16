# AGENTS.md

## Proyek
Labelprint: aplikasi Android buat print label dari file PDF ke printer thermal Xprinter XP-D4601B. Biasanya PDF resi pengiriman. Fitur utama:
- Batch cut PDF: satu halaman PDF isi beberapa resi dipotong (crop) jadi beberapa label.
- Batch print: pilih banyak PDF, semua label hasil potong dicetak dalam satu job.
- Setelan bitmap bisa diatur.

## Identitas aplikasi
- Nama aplikasi: Labelprint
- applicationId: com.labelprint.app
- Icon launcher: kosong dulu. Adaptive icon, background putih polos, foreground transparan. Jangan bikin atau download gambar icon.
- minSdk 26, targetSdk terbaru yang didukung CI.

## Lingkungan
- Dev di Termux (HP). Jangan jalanin Gradle atau Android SDK lokal.
- Build dan test cuma lewat GitHub Actions.
- Stack: Kotlin, Jetpack Compose, Material 3. Jaga dependency seminimal mungkin.
- Dilarang nambah library navigasi, DI, database, atau PDF. Navigasi pakai state biasa, simpan setting pakai SharedPreferences.

## Cara ambil keputusan
- Jangan berhenti buat nanya hal kecil. Putusin sendiri pilihan paling sederhana, lanjut kerja, lalu laporin di akhir tugas.
- Tanya Kiki hanya kalau ada hal yang bisa bikin kode harus dibuang total.
- Jangan ngarang perintah printer di luar Referensi TSPL.

## Alur pemrosesan satu halaman
1. Render halaman PDF jadi bitmap penuh.
2. Potong (crop) jadi sel-sel sesuai setelan grid. Satu sel = satu label.
3. Lewati sel kosong kalau opsinya aktif.
4. Per sel: rotasi, skala ke ukuran label, offset.
5. Ubah ke 1-bit (threshold atau dither, invert kalau aktif).
6. Kirim ke printer sebagai BITMAP.
Urutan label: file berurutan, halaman berurutan, sel berurutan kiri ke kanan lalu atas ke bawah.

## Fitur inti
- Pilih banyak PDF sekaligus pakai ACTION_OPEN_DOCUMENT dengan EXTRA_ALLOW_MULTIPLE. Jangan minta izin storage.
- Tiap file punya jumlah salinan (default 1).
- Setelan potong PDF berlaku sama untuk semua file dalam satu batch.
- Batch: semua label dari semua file dikirim dalam satu job.
- Semua setelan dibaca dari satu config. Jangan hardcode nilai di banyak tempat.
- Bukan editor PDF. Jangan bikin crop bebas (drag), anotasi, atau edit halaman kecuali diminta.

## Setelan (semua disimpan di SharedPreferences)
Label dan printer:
- Ukuran label mm (default 100 x 150), gap mm, density 0-15, speed.

Potong PDF (crop):
- Kolom dan baris grid (default 1 x 1, artinya tidak dipotong).
- Margin halaman mm dan jarak antar sel mm.
- Lewati sel kosong (default aktif). Sel kosong = hampir semua pixel putih.
- Crop sisi per sel dalam mm: atas, bawah, kiri, kanan (default 0 semua). Dibuang dari tiap sel setelah grid dipotong, sebelum rotasi dan fit. Tolak nilai negatif atau yang bikin sel habis.

Bitmap:
- Mode: threshold atau dither (Floyd-Steinberg).
- Nilai threshold 0-255 (default 128).
- Invert.
- Rotasi 0, 90, 180, 270.
- Skala: muat (fit) atau penuh (fill).
- Offset x dan y dalam dot.

## UI
- Material 3, tema terang dan gelap ikut sistem, dynamic color boleh.
- Satu Activity, tiga layar yang ganti lewat state: File, Pengaturan, Cetak.
- Layar File: tombol Pilih PDF, daftar file (nama, jumlah halaman, jumlah salinan), hapus per file, tombol Cetak.
- Layar Pengaturan: semua setelan di atas dikelompokkan (Label, Potong PDF, Bitmap, Printer). Ada satu preview hasil akhir 1-bit untuk label pertama dari file pertama, ter-update tiap setelan berubah.
- Layar Cetak: total label, progress per label, status sukses atau gagal beserta pesan error yang jelas.
- Tombol dan field minimal 48dp, semua elemen punya contentDescription.
- Semua string di strings.xml, bahasa Indonesia.
- Tidak ada input teks label.

## Printer
- Model: XP-D4601B, thermal label. Asumsi 203 dpi (8 dot per mm).
- Bahasa perintah: TSPL. Kirim raw bytes, tiap perintah teks diakhiri \r\n. Bukan PrintManager Android.
- Gunakan hanya perintah di Referensi TSPL di bawah.
- Koneksi: belum ditentukan, jangan berhenti. Satu fungsi send(bytes) di printer/, implement Bluetooth SPP (RFCOMM) dulu. Tandai: shortcut: Bluetooth saja, tambah USB/LAN kalau Kiki minta.
- Satu batch = satu job, satu koneksi.
- Kirim data bitmap per potongan (chunk) sekitar 512 byte. Satu label 100 x 150 mm sekitar 120 KB.
- Printer tanpa cutter, label sudah die-cut. Jangan kirim perintah SET CUTTER apa pun.

## Render PDF
- Pakai android.graphics.pdf.PdfRenderer. Jangan tambah library PDF.
- Render halaman pada 203 dpi: lebar px = lebar halaman pt / 72 x 203. Jangan render lebih besar dari itu.
- Isi bitmap dengan putih sebelum render, karena PdfRenderer menghasilkan latar transparan.
- Lebar label dalam dot = lebar mm x 8, dibulatkan ke kelipatan 8. Tinggi = tinggi mm x 8.
- Proses satu halaman lalu lepas bitmap (recycle) sebelum halaman berikutnya. Jangan simpan semua halaman di memori.
- Setelah crop, bitmap halaman penuh langsung dilepas, hanya sel yang diproses.

## Referensi TSPL
- SIZE 100 mm,150 mm : ukuran label, harus sama dengan label asli di printer
- GAP 3 mm,0 mm : jarak antar label
- DIRECTION 0 : arah cetak. Kalau hasil terbalik, ganti ke 1
- DENSITY 8 : kegelapan, 0 sampai 15
- SPEED 4 : kecepatan cetak
- CLS : kosongin buffer sebelum tiap label
- BITMAP 0,0,lebar_byte,tinggi,0,data : cetak gambar 1-bit. lebar_byte = lebar dot / 8. data adalah raw bytes langsung setelah koma terakhir, per baris dari kiri ke kanan. Bit 0 = titik hitam, bit 1 = putih. Setelah data kirim \r\n.
- PRINT 1,n : cetak 1 set dengan n salinan

Urutan satu job, header sekali lalu per label diulang (data bitmap digambarkan sebagai <data>):

```
SIZE 100 mm,150 mm
GAP 3 mm,0 mm
DIRECTION 0
DENSITY 8
SPEED 4
CLS
BITMAP 0,0,100,1200,0,<data>
PRINT 1,1
CLS
BITMAP 0,0,100,1200,0,<data>
PRINT 1,2
```

- Header (SIZE sampai SPEED) dikirim sekali di awal job.
- Kalau butuh hal printer yang gak ada di referensi ini, jangan ngarang. Tulis sebagai shortcut dan laporin di akhir tugas.

## Sumber kebenaran printer
- Manual resmi ada di docs/manual.txt. Baca bagian SIZE, GAP, DIRECTION, BITMAP, PRINT sebelum nulis atau ubah kode di printer/.
- Kalau Referensi TSPL bertentangan dengan manual, manual yang benar. Perbaiki Referensi dan laporkan di akhir tugas.
- Lebar cetak maksimal 104 mm (832 dot). Tolak ukuran label yang lebih lebar dengan pesan jelas.

## Struktur
- app/src/main/java/com/labelprint/app: kode utama
- ui/: layar Compose
- printer/: koneksi dan generator perintah TSPL
- pdf/: render halaman PDF, crop grid, konversi bitmap 1-bit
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
- Validasi setelan: grid minimal 1 x 1, threshold 0-255, ukuran label lebih dari 0. Nilai tidak valid ditolak, bukan dipakai diam-diam.
- Logika non-trivial wajib ada satu test kecil. Minimal tiga test:
  1. Header TSPL sama persis dengan contoh job di Referensi TSPL.
  2. Konversi 1-bit dites pakai gambar kecil (misal 8x2 dot) dengan hasil byte yang diketahui, termasuk kasus invert.
  3. Crop grid dites pakai ukuran halaman dan grid yang diketahui, assert koordinat tiap sel dan urutannya.

## Larangan
- Jangan edit file di luar scope tugas.
- Jangan commit secret, keystore, atau token.
- Jangan ganti nama aplikasi, applicationId, atau icon tanpa diminta.

## Selesai tiap tugas
Tutup dengan 1-2 baris: apa yang dilewati atau gak dicek, keputusan yang diambil sendiri, dan risikonya.

