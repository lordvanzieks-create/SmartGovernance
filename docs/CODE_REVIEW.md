# Catatan Code Review Smart Governance

## Hasil pemeriksaan struktur

| Bagian | Pemeriksaan | Hasil perbaikan |
|---|---|---|
| `Main.java` | Sebelumnya memuat pembuatan UI dan sebagian besar proses aplikasi | Sekarang hanya menyiapkan View, Controller, dan Stage |
| `MainView.java` | Komponen GUI perlu dipisahkan dari aturan bisnis | Berisi layout, komponen input, tabel, dan dialog |
| `PengajuanController.java` | Event tombol dan pemilihan data perlu memiliki satu pengelola | Menangani tambah, edit, hapus, pencarian, dan status |
| `PengajuanService.java` | Validasi input dan pembuatan objek perlu dapat diuji tanpa JavaFX | Aturan bisnis dipisahkan ke method yang dapat diuji |
| Model surat | Detail jenis surat sebelumnya perlu diperiksa lewat percabangan di beberapa tempat | Menggunakan overriding `getDetailTambahan()` dan `getNilaiDetail()` |
| Nilai jenis dan status | String pilihan berulang berisiko tidak konsisten | Disimpan sebagai konstanta bernama |

## Pemeriksaan logika yang sudah dilakukan

- Nomor pengajuan dibuat otomatis dan tidak bertambah saat validasi gagal.
- Pengajuan baru dimulai dengan status Menunggu Verifikasi.
- Edit data mempertahankan nomor pengajuan dan status lama.
- Semester aktif kuliah dibatasi dari 1 sampai 14.
- NPM harus berisi angka.
- Status hanya dapat diubah ke pilihan yang disediakan.
- Pencarian mencakup nomor, nama, NPM, jenis surat, keperluan, detail, dan status.
- Pengurutan tabel dilakukan melalui fitur sorting pada kolom tabel JavaFX.

## Batas pemeriksaan

Pemeriksaan di atas merupakan review terhadap source code. Pengujian GUI dengan debugger NetBeans dan verifikasi build JavaFX tetap perlu dilakukan pada komputer yang memiliki JDK, Maven, dan dependency JavaFX. Catat hasilnya pada `CHECKLIST_PENGUJIAN.md` setelah selesai.
