# Checklist Debugging dan Pengujian Smart Governance

Dokumen ini digunakan untuk mencatat pengujian akhir di NetBeans atau IDE Java lain. Centang item setelah benar-benar dilakukan pada komputer penguji.

## Code Review

- [ ] View hanya mengatur antarmuka dan tidak menjalankan aturan bisnis.
- [ ] Controller menghubungkan event pada View dengan aturan bisnis.
- [ ] Validasi input dilakukan sebelum data dibuat atau diubah.
- [ ] Data dan riwayat disimpan melalui `DataStore`.
- [ ] Nomor pengajuan berikutnya disesuaikan dengan data yang sudah tersimpan.

## Pengujian Fitur Utama

- [ ] Tambah Surat Keterangan Aktif Kuliah.
- [ ] Tambah Surat Pengantar Magang.
- [ ] Uji input kosong, NPM bukan angka, dan semester di luar rentang 1–14.
- [ ] Cari data berdasarkan nomor, nama, NPM, jenis surat, detail, keperluan, atau status.
- [ ] Edit data dan pastikan nomor, status, serta tanggal awal pengajuan tetap.
- [ ] Ubah status dari Menunggu Verifikasi ke Diproses, Disetujui, atau Ditolak.
- [ ] Hapus data dengan konfirmasi dan pastikan data serta riwayat terkait ikut terhapus.
- [ ] Pilih pengajuan dan buka halaman Preview Surat.
- [ ] Simpan preview sebagai berkas `.txt`.
- [ ] Buka Dashboard Statistik dan pastikan grafik berubah setelah data berubah.

## Pengujian Halaman Tambahan

- [ ] Buka Panduan & Persyaratan.
- [ ] Pastikan kedua jenis surat, kolom wajib, rentang semester, tahapan, dan arti status ditampilkan.
- [ ] Buka Riwayat & Arsip.
- [ ] Ubah status salah satu pengajuan menjadi Disetujui dan pastikan masuk arsip.
- [ ] Ubah status pengajuan lain menjadi Ditolak dan pastikan masuk arsip.
- [ ] Gunakan filter status dan pencarian arsip.
- [ ] Pastikan tabel riwayat mencatat pembuatan, perubahan data, dan perubahan status.

## Pengujian Penyimpanan Lokal

- [ ] Buat pengajuan dan tutup aplikasi.
- [ ] Jalankan kembali aplikasi dan pastikan data masih tampil.
- [ ] Pastikan riwayat aktivitas tetap tampil setelah aplikasi dibuka kembali.
- [ ] Tambah pengajuan baru dan pastikan nomor tidak mengulang nomor sebelumnya.
- [ ] Periksa folder `%USERPROFILE%\\.smartgovernance\\data` pada Windows.

## Unit Test

- [ ] Jalankan `mvn test` atau **Test Project** dari NetBeans.
- [ ] Pastikan `PengajuanServiceTest` dan `DataStoreTest` berstatus Passed.
- [ ] Simpan screenshot hasil pengujian.

**Catatan:** Checklist ini tidak otomatis membuktikan pengujian GUI sudah dijalankan. Isi centang setelah langkah tersebut benar-benar dilakukan.
