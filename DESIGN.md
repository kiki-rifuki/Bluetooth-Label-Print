# DESIGN.md: Labelprint

Menggantikan semua versi DESIGN.md sebelumnya. Arahnya Material You (Material 3) murni: pakai komponen bawaan, jangan bikin gaya sendiri.

## Tema

- Dynamic color di Android 12 ke atas, fallback ke color scheme Material 3. Ikut tema sistem.
- Warna hanya dari `MaterialTheme.colorScheme`. Typography dan shape bawaan.
- Tanpa font monospace, garis putus-putus, atau outline hiasan.
- Jarak: tepi layar 16 dp, antar item 8 dp.

## Layar utama

Satu layar, tanpa tab.

```
Labelprint          [o XP-D4601B]

[thumb] Label Pengiriman-5.pdf
        1 hlm        [-] 1 [+]  [hapus]

[thumb] Label Pengiriman-4.pdf
        1 hlm        [-] 1 [+]  [hapus]

                               [ + ]
8 label                     [ Cetak ]
```

| Bagian | Komponen |
|---|---|
| Judul | `TopAppBar` |
| Status printer | `AssistChip` dengan titik status dan nama printer |
| Item file | `Card` (`surfaceContainer`) |
| Jumlah salinan | `FilledTonalIconButton` kurang dan tambah |
| Total dan Cetak | `BottomAppBar` dengan `Button` |
| Menu | `FloatingActionButton` |

Nama file boleh 2 baris. Daftar diberi padding bawah supaya item terakhir tidak tertutup FAB.

## FAB dan popup

- Tekan FAB "+": popup `DropdownMenu` muncul menempel di atas FAB.
- Isinya: "Tambah PDF" (ikon file) dan "Setelan" (ikon tune).
- Ikon FAB berubah jadi "x" selama popup terbuka.
- Popup tertutup saat item dipilih, tekan di luar, atau tombol back.

## Setelan

`ModalBottomSheet`, bisa di-scroll, urutannya:

1. Preview hasil potong
2. Label: lebar, tinggi (sebaris), lalu gap, density, speed
3. Potong PDF: kolom x baris
4. Bitmap: mode dan setelannya
5. Printer: pilih printer dan status

Input pakai `OutlinedTextField` dengan keyboard angka. Kalau belum ada PDF, preview menampilkan "Tambah PDF untuk melihat preview".

## State

- Kosong: ikon file, teks "Belum ada PDF. Tekan + untuk menambah."
- Printer putus: chip memakai warna error, Cetak nonaktif. Tekan chip membuka Setelan.
- Mencetak: `LinearProgressIndicator` di atas bottom bar, teks "Mencetak 3 dari 8", Cetak nonaktif.
- Gagal: `Snackbar` berisi penyebabnya. Daftar tetap utuh.
- Hapus file: `Snackbar` dengan aksi "Urungkan".

## Aksesibilitas

- Target sentuh minimal 48 dp.
- Semua tombol ikon punya `contentDescription`.
- Status tidak boleh dibedakan hanya lewat warna.
- Layout tidak pecah saat font sistem diperbesar.
