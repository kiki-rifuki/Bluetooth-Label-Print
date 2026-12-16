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

## Cara ambil keputusan
- Jangan berhenti buat nanya hal kecil. Putusin sendiri pilihan paling sederhana, lanjut kerja, lalu laporin di akhir tugas.
- Tanya Kiki hanya kalau ada hal yang bisa bikin kode harus dibuang total.
- Jangan ngarang perintah printer di luar Referensi TSPL.

## Printer
- Model: XP-D4601B, thermal label. Asumsi 203 dpi (8 dot per mm).
- Bahasa perintah: TSPL. Kirim raw bytes ASCII, tiap baris diakhiri \r\n. Bukan PrintManager Android.
- Gunakan hanya perintah di Referensi TSPL di bawah.
- Koneksi: belum ditentukan, jangan berhenti. Bikin satu fungsi send(bytes) di printer/, implement Bluetooth SPP (RFCOMM) dulu. Tandai: shortcut: Bluetooth saja, tambah USB/LAN kalau Kiki minta.
- Satu batch = satu job: kirim semua label berurutan dalam satu koneksi, jangan buka koneksi baru per label.

## Referensi TSPL
- SIZE 50 mm,30 mm : ukuran label
- GAP 3 mm,0 mm : jarak antar label
- DIRECTION 0 : arah cetak. Kalau hasil terbalik, ganti ke 1
- DENSITY 8 : kegelapan, 0 sampai 15
- SPEED 4 : kecepatan cetak
- SET CUTTER 1 : potong setelah tiap label
- SET CUTTER BATCH : potong sekali di akhir job
- SET CUTTER OFF : jangan potong
- CLS : kosongin buffer sebelum tiap label
- TEXT x,y,"font",rotasi,xmul,ymul,"isi" : cetak teks. Contoh font "3", rotasi 0, mul 1,1
- PRINT 1,n : cetak 1 set dengan n salinan

Contoh satu job batch (header sekali, lalu per label diulang):

```
SIZE 50 mm,30 mm
GAP 3 mm,0 mm
DIRECTION 0
DENSITY 8
SPEED 4
SET CUTTER 1
CLS
TEXT 20,20,"3",0,1,1,"Label A"
PRINT 1,2
CLS
TEXT 20,20,"3",0,1,1,"Label B"
PRINT 1,1
```

- Header (SIZE sampai SET CUTTER) dikirim sekali di awal job.
- Mode potong dari config: per label = SET CUTTER 1, per batch = SET CUTTER BATCH, mati = SET CUTTER OFF.
- Kalau printer gak punya cutter, perintah SET CUTTER diabaikan printer, itu bukan bug kode.
- Kalau butuh hal printer yang gak ada di referensi ini, jangan ngarang. Tulis sebagai shortcut dan laporin di akhir tugas.

## Fitur inti
- Batch: input banyak label, tiap label punya teks dan jumlah salinan, semua dikirim dalam satu job.
- Potong: mode cut per label, per batch, atau mati, nilainya dari config.
- Ukuran label, gap, density, speed, dan margin dibaca dari satu config, jangan di-hardcode di banyak tempat.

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
- Logika non-trivial (hitung layout batch, posisi potong) wajib ada satu test kecil.
- Generator TSPL wajib ada test yang assert string hasilnya sama persis dengan contoh job di Referensi TSPL.

## Larangan
- Jangan edit file di luar scope tugas.
- Jangan commit secret, keystore, atau token.
- Jangan ganti nama aplikasi, applicationId, atau icon tanpa diminta.

## Selesai tiap tugas
Tutup dengan 1-2 baris: apa yang dilewati atau gak dicek, keputusan yang diambil sendiri, dan risikonya.

