# DESIGN.md

## Arah
Labelprint itu alat cetak, bukan app lifestyle. Tampilannya kayak panel kontrol printer label: datar, rapat, tegas, informatif. Isi utamanya adalah resi itu sendiri, jadi resi harus kelihatan di tiap layar. Jangan ada elemen yang cuma dekorasi.

## Batas (jangan dilanggar)
- Cuma ubah tampilan di ui/ dan tema. Jangan ubah logika, pipeline PDF, perintah TSPL, nama key SharedPreferences, atau test.
- Jangan tambah dependency, file font, gambar, atau library ikon extended. Ikon kalau perlu cuma dari material-icons-core (Delete, Add, Close, Check, CheckCircle, Warning, Refresh, ArrowDropDown, KeyboardArrowDown, KeyboardArrowUp). Selebihnya teks atau gambar pakai Canvas.
- Jangan ubah icon launcher atau nama aplikasi.
- Semua string tetap di strings.xml, bahasa Indonesia, singkat.

## Aturan anti-generik
- Tidak ada tumpukan kartu abu-abu radius besar. Pakai permukaan datar: latar polos, garis 1dp, tanpa isi kartu.
- Radius cuma dua: 12dp (panel, input) dan pill penuh (tombol utama dan chip). Tidak ada 28dp.
- Tidak ada warna ungu atau tonal bawaan Material. Tombol sekunder pakai garis, bukan isi warna.
- Dynamic color mati. Pakai palet di bawah.
- Satu aksi utama per layar, itu yang oranye.
- Pemisah antar grup pakai garis putus-putus (perforasi) digambar Canvas, bukan kartu.

## Warna
Gelap (utama):
- latar #0B0B0C, garis #26262A
- teks #F2F2F0, redup #8E8E93
- aksen #FF9F1C, teks di atas aksen #1A1100
- sukses #3DDC84, error #FF5C5C

Terang:
- latar #F4F2EC, garis #D8D4C8
- teks #111111, redup #6B665A
- aksen #C96A00, teks di atas aksen #FFFFFF
- sukses #1E8E4E, error #C62828

Aksen cuma buat aksi utama dan status aktif. Sukses dan error cuma buat status. Kontras teks minimal 4.5:1.

## Bentuk, jarak, tipografi
- Padding layar 16dp, antar item 8dp, dalam panel 12dp. Jarak kelipatan 4dp.
- Tombol utama tinggi 52dp, pill. Semua target sentuh minimal 48dp (ukuran visual boleh lebih kecil, area sentuh tetap 48dp).
- Kertas dan preview: putih murni, radius 4dp, bayangan tipis.
- Font sistem untuk teks biasa: judul layar 24sp bold, isi 14sp.
- Angka dan data teknis (mm, density, speed, jumlah label, "3 / 12", nama file) pakai FontFamily.Monospace.
- Label seksi 11sp monospace huruf besar, warna redup, letter spacing 1sp.
- Angka besar (jumlah label, progres) 40sp monospace bold.

## Navigasi
- Dua tab: File dan Atur, sebagai segmented teks di atas (tanpa ikon). Tidak ada NavigationBar bawah dan tidak ada tab Cetak.
- Header: judul Labelprint di kiri, chip printer di kanan (titik status plus nama, atau titik abu plus "Belum dipilih"). Tap chip membuka pilih printer.
- Pindah tab pakai AnimatedContent: fade plus geser horizontal 24dp, 250ms. Tetap state biasa, tanpa library navigasi.
- Edge-to-edge, hormati insets status dan navigasi.

## Layar File
- Daftar padat, satu baris per file:
  - thumbnail halaman pertama, 48 x 72dp, kertas putih
  - nama file satu baris, monospace 13sp, ellipsis di tengah
  - "N hlm" redup
  - stepper salinan ringkas di kanan (minus, angka, plus, 1 sampai 99)
  - ikon hapus kecil
- Thumbnail dirender kecil lewat PdfRenderer di luar main thread, di-cache per file, placeholder abu saat loading. Jangan render ulang tiap recompose.
- Enam file harus muat tanpa scroll di HP biasa.
- Kosong: teks "Belum ada PDF" dan satu tombol garis "Tambah PDF". Tanpa kotak besar.
- Tombol garis "Tambah PDF" tetap ada di atas daftar kalau sudah ada file.
- Bar bawah menempel di dasar layar: kiri "6 label" (angka monospace besar), kanan tombol Cetak oranye. Nonaktif kalau 0 label.
- Menekan Cetak tanpa printer terpilih membuka pilih printer dulu, bukan error.

## Overlay Cetak
- Layar penuh, latar gelap. Tengah: "3 / 12" monospace sangat besar, di bawahnya garis progres tipis (animasi halus) dan teks "Mengirim ke printer".
- Sukses: "Selesai", haptic sekali, tombol "Tutup".
- Gagal: pesan error apa adanya, tombol "Coba lagi" dan "Tutup".
- Tombol tidak bisa ditekan ganda saat jalan.

## Layar Atur
- Preview menempel di atas, tinggi maksimal 38 persen layar. Kertas putih di atas latar gelap, garis tipis penanda sel hasil grid.
- Di bawah preview satu baris monospace redup: "100 x 150 mm / 2 label".
- Update preview dengan debounce 300ms, tampilkan LinearProgressIndicator tipis saat merender.
- Seksi: Label, Potong PDF, Bitmap, Printer. Tanpa kartu isi: judul seksi (11sp monospace) plus garis putus-putus, isi langsung di bawahnya. Bisa dilipat, Label terbuka secara default, ringkasan nilai di kanan judul, animateContentSize.
- Input angka outline radius 12dp, rapat, dua sampai tiga kolom per baris:
  - Lebar dan Tinggi sebaris
  - Gap, Density, Speed sebaris
  - Kolom dan Baris sebaris
  - Margin dan Jarak sebaris
  - crop atas, bawah, kiri, kanan dalam grid 2 x 2
  - Offset x dan y sebaris
- Threshold pakai Slider 0 sampai 255 dengan angka monospace di kanan.
- Mode bitmap, Rotasi, dan Skala pakai SingleChoiceSegmentedButtonRow, bukan radio.
- Invert dan Lewati sel kosong pakai Switch dengan teks di kiri.
- Printer: baris dengan status, nama, dan tombol garis "Pilih printer".

## Gerak
- Spring (damping sekitar 0.8) buat skala dan posisi, tween 200 sampai 300ms buat fade.
- Tombol saat ditekan mengecil ke 0.97.
- Kalau skala animasi sistem 0 (ANIMATOR_DURATION_SCALE), matikan animasi dekoratif.

## Aksesibilitas
- Semua ikon dan tombol punya contentDescription.
- Status jangan cuma warna, selalu ada teks atau ikon.
- Teks bisa membesar sampai 200 persen tanpa terpotong.

## Cara ngerjain
Kerjakan berurutan, satu langkah satu commit, CI harus hijau tiap langkah:
1. Tema (warna, tipografi, bentuk, aturan anti-generik).
2. Komponen bersama (stepper, chip printer, seksi putus-putus, input rapat).
3. Navigasi dua tab dan header.
4. Layar File dengan thumbnail dan bar bawah.
5. Overlay Cetak.
6. Layar Atur.
Selesai kalau semua layar sesuai dokumen ini dan semua fitur lama tetap jalan seperti sebelumnya.

