<h1>Labelprint</h1>
<p>Aplikasi Android untuk mencetak label pengiriman dari file PDF ke printer thermal Xprinter XP-D4601B lewat Bluetooth. Tiap halaman PDF dipotong per sel sesuai grid, diubah ke bitmap 1-bit, lalu dikirim ke printer sebagai perintah TSPL.</p>

<h2>Fitur</h2>
<ul>
  <li>Pilih beberapa PDF sekaligus, tiap file punya jumlah salinan sendiri</li>
  <li>Potong halaman jadi grid kolom &times; baris, dengan margin, jarak antar sel, dan potong atas/bawah/kiri/kanan per sel</li>
  <li>Lewati sel kosong otomatis</li>
  <li>Bitmap: threshold atau dither Floyd-Steinberg, invert, rotasi 0/90/180/270, skala muat/penuh, offset x/y</li>
  <li>Satu batch dicetak dalam satu job dan satu koneksi</li>
  <li>Preview hasil 1-bit di layar setelan, tombol Berhenti saat mencetak</li>
</ul>

<h2>Cara pakai</h2>
<ol>
  <li>Tekan tombol <b>+</b> lalu pilih <b>Tambah PDF</b>.</li>
  <li>Atur jumlah salinan tiap file dengan tombol &minus; dan +.</li>
  <li>Buka <b>Setelan</b> untuk mengatur ukuran label, grid potong, dan bitmap. Cek preview-nya.</li>
  <li>Pilih printer Bluetooth di setelan Printer (pair dulu di pengaturan Bluetooth HP).</li>
  <li>Tekan <b>Cetak</b>.</li>
</ol>

<h2>Setelan</h2>
<table>
  <thead>
    <tr><th>Kelompok</th><th>Isi</th><th>Bawaan</th></tr>
  </thead>
  <tbody>
    <tr><td>Label</td><td>Lebar &times; tinggi (mm), gap (mm), density 0&ndash;15, speed</td><td>100 &times; 150 mm, gap 3, density 8, speed 4</td></tr>
    <tr><td>Potong PDF</td><td>Kolom &times; baris, margin halaman, jarak antar sel, potong atas/bawah/kiri/kanan per sel (mm), lewati sel kosong</td><td>1 &times; 1, semua 0, lewati sel kosong aktif</td></tr>
    <tr><td>Bitmap</td><td>Threshold atau dither, nilai threshold 0&ndash;255, invert, rotasi, skala, offset x/y (dot)</td><td>threshold 128, rotasi 0, skala muat, offset 0</td></tr>
  </tbody>
</table>

<h2>Printer</h2>
<p>Model XP-D4601B, 203 dpi (8 dot/mm), perintah TSPL. Lebar cetak maksimal 104 mm. Label sudah die-cut, jadi tidak ada perintah potong. Koneksi hanya Bluetooth SPP; USB dan LAN belum ada.</p>
<p>Manual perintah resmi ada di <a href="docs/manual.txt">docs/manual.txt</a>.</p>

<h2>Unduh</h2>
<p>APK rilis ada di halaman <a href="../../releases/latest">Releases</a>. Butuh Android 8.0 (API 26) atau lebih baru.</p>

<h2>Build</h2>
<p>Tidak ada build lokal: semua lewat GitHub Actions dengan JDK 17. Push ke <code>main</code> menjalankan <code>assembleDebug</code>, <code>assembleRelease</code>, dan unit test, lalu mengunggah debug APK dan membuat pre-release. Rilis stabil ditandatangani dengan keystore dari secret <code>KEYSTORE_BASE64</code> dan <code>KEYSTORE_PASSWORD</code>; tanpa secret itu build memakai debug key.</p>

<h2>Struktur</h2>
<table>
  <tbody>
    <tr><td><code>ui/</code></td><td>Layar Compose Material 3</td></tr>
    <tr><td><code>printer/</code></td><td>Koneksi Bluetooth SPP dan perintah TSPL</td></tr>
    <tr><td><code>pdf/</code></td><td>Render PDF, crop grid, konversi 1-bit</td></tr>
    <tr><td><code>data/</code></td><td>Model dan setelan SharedPreferences</td></tr>
    <tr><td><code>docs/manual.txt</code></td><td>Manual perintah printer</td></tr>
    <tr><td><code>DESIGN.md</code></td><td>Arah desain UI</td></tr>
    <tr><td><code>AGENTS.md</code></td><td>Aturan proyek</td></tr>
  </tbody>
</table>

<h2>Batasan</h2>
<ul>
  <li>Hanya printer Bluetooth SPP, belum USB atau LAN.</li>
  <li>Tidak ada cutter dan bukan editor PDF.</li>
  <li>Daftar file hanya disimpan di memori selama aplikasi terbuka.</li>
</ul>
