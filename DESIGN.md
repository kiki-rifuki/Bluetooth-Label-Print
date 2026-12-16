# DESIGN.md

## Arah
Labelprint itu alat kerja cepat buat orang yang nyetak puluhan resi. Rasanya harus tegas, padat, dan gesit: preview selalu kelihatan, aksi utama selalu satu jempol, status printer jelas. Gaya: Material 3 dengan sentuhan expressive (sudut besar, angka besar, gerak pegas). Gelap itu gaya utama, tapi terang juga harus bagus.

## Batas (jangan dilanggar)
- Cuma ubah tampilan di ui/ dan tema. Jangan ubah logika, pipeline PDF, perintah TSPL, nama key SharedPreferences, atau test.
- Jangan tambah dependency, file font, gambar, atau library ikon extended. Ikon cuma dari material-icons-core (Add, Settings, PlayArrow, Delete, Check, CheckCircle, Warning, Refresh, Close, Info, ArrowDropDown, KeyboardArrowDown/Up). Selebihnya gambar pakai Canvas atau teks.
- Jangan ubah icon launcher atau nama aplikasi.
- Semua string tetap di strings.xml, bahasa Indonesia, singkat.

## Warna (matikan dynamic color, pakai palet merek)
Gelap:
- background #0E0F11, surface #16181B, kartu #1E2125, garis #2C3036
- teks #ECEEF1, teks redup #9AA0A8
- primary #FF9F1C, onPrimary #1A1100, primaryContainer #3A2A08, onPrimaryContainer #FFD9A0
- sukses #3DDC84, error #FF5C5C

Terang:
- background #F7F5F0, surface #FFFFFF, kartu #F0EDE6, garis #D9D4C7
- teks #16140F, teks redup #6B665A
- primary #C96A00, onPrimary #FFFFFF, primaryContainer #FFE2BF, onPrimaryContainer #3A1F00
- sukses #1E8E4E, error #C62828

Aturan: satu warna aksen aja (primary). Sukses dan error cuma buat status. Kontras teks minimal 4.5:1.

## Bentuk dan jarak
- Radius: kartu 28dp, preview 20dp, input 16dp, chip 12dp, tombol utama pill penuh.
- Jarak pakai kelipatan 4dp. Padding layar 20dp. Antar kartu 12dp. Antar grup 24dp.
- Tombol utama tinggi 56dp. Semua target sentuh minimal 48dp.

## Tipografi (font sistem)
- Judul layar 28sp bold.
- Label seksi 12sp, huruf besar, letter spacing 1.2sp, warna teks redup.
- Isi 15sp. Keterangan 12sp redup.
- Angka besar (jumlah label, progress) 44sp black, tabular kalau bisa.

## Navigasi
- Ganti tab atas dengan NavigationBar di bawah: File (Add), Atur (Settings), Cetak (PlayArrow). Tetap pakai state biasa, tanpa library navigasi.
- Ganti layar pakai AnimatedContent: fade plus geser horizontal 24dp, 250ms.
- Edge-to-edge, hormati insets status dan navigasi.

## Layar File
- Header: judul Labelprint, di kanannya chip status printer (titik hijau plus nama, atau titik abu plus "Belum dipilih", tap pindah ke Atur bagian Printer).
- Kosong: kotak besar bergaris putus-putus (Canvas), ikon Add, teks "Pilih PDF resi", tap membuka picker.
- Ada file: kartu per file berisi nama file (satu baris, ellipsis tengah), "N halaman", stepper salinan (tombol minus, angka, tombol plus, 1 sampai 99), dan ikon hapus.
- Tombol "Tambah PDF" kecil (tonal) di atas daftar.
- Bar bawah menempel di atas NavigationBar: kiri "N label siap cetak" (N pakai angka besar), kanan tombol utama "Cetak". Nonaktif kalau 0 label.
- Hapus dua tombol besar di dasar layar yang sekarang.

## Layar Atur
- Preview menempel di atas (sticky), tinggi maksimal 38 persen layar. Kertas putih dengan bayangan lembut di atas latar gelap. Garis tipis penanda sel hasil grid. Di pojok chip kecil: "100 x 150 mm" dan "2 label".
- Update preview dengan debounce 300ms, tampilkan indikator tipis (LinearProgressIndicator) saat merender.
- Di bawahnya daftar seksi bisa dilipat (kartu): Label, Potong PDF, Bitmap, Printer. Label terbuka, lainnya tertutup. Header seksi: judul, ringkasan nilai di kanan (misal "2 x 1"), panah. animateContentSize.
- Input angka dibikin ringkas, dua sampai tiga kolom per baris: Lebar dan Tinggi sebaris, Gap, Density, Speed sebaris, Kolom dan Baris sebaris, Margin dan Jarak sebaris, crop atas bawah kiri kanan dalam grid 2 x 2, Offset x dan y sebaris.
- Threshold pakai Slider 0 sampai 255 dengan angka di kanan. Mode bitmap, Rotasi, dan Skala pakai SingleChoiceSegmentedButtonRow, bukan radio.
- Invert dan Lewati sel kosong pakai Switch dengan teks di kiri.
- Printer: kartu dengan status, nama printer, dan tombol "Pilih printer". Pindahkan ke seksi sendiri yang gampang ketemu.

## Layar Cetak
- Sebelum cetak: kartu ringkasan, angka besar jumlah label, di bawahnya chip ukuran, gap, density, speed. Kalau printer belum dipilih: kartu peringatan (ikon Warning) dengan tombol "Pilih printer", dan tombol Cetak nonaktif.
- Saat mencetak: progress melingkar besar dengan "3 / 12" di tengah, teks "Mencetak label", progress animasi halus. Tombol tidak bisa ditekan dua kali.
- Sukses: ikon CheckCircle hijau yang muncul dengan skala pegas, teks "Selesai", haptic sekali, tombol tonal "Cetak lagi".
- Gagal: kartu error merah redup dengan pesan jelas dan tombol "Coba lagi".
- Tombol "Cetak lagi" cuma muncul setelah ada job selesai.

## Gerak
- Pakai spring (dampingRatio sekitar 0.8, kaku sedang) buat skala dan posisi, tween 200 sampai 300ms buat fade.
- Tombol saat ditekan mengecil ke 0.97.
- Kalau skala animasi sistem 0 (ANIMATOR_DURATION_SCALE), matikan animasi dekoratif.

## Aksesibilitas
- Semua ikon dan tombol punya contentDescription.
- Status jangan cuma warna, selalu ada ikon atau teks.
- Teks bisa membesar sampai 200 persen tanpa terpotong.

## Cara ngerjain
Kerjakan berurutan, satu langkah satu commit, CI harus hijau tiap langkah:
1. Tema (warna, tipografi, bentuk).
2. Komponen bersama (kartu seksi, stepper, chip status, bar bawah).
3. Navigasi bawah dan transisi.
4. Layar File.
5. Layar Atur.
6. Layar Cetak.
Selesai kalau ketiga layar sesuai dokumen ini dan semua fitur lama tetap jalan seperti sebelumnya.

