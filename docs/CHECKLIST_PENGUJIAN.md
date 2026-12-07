# Checklist Debugging dan Code Review

Dokumen ini disiapkan untuk mencatat verifikasi akhir di NetBeans. Centang setiap item setelah benar-benar dilakukan pada komputer pengembang.

## Code Review

- [ ] Nama class, method, dan variabel sudah menjelaskan fungsinya.
- [ ] View hanya mengatur antarmuka dan tidak menjalankan aturan bisnis.
- [ ] Controller menghubungkan event pada View dengan aturan bisnis.
- [ ] Validasi input dilakukan sebelum data dibuat atau diubah.
- [ ] Tidak ada method, variabel, atau import yang tidak digunakan.
- [ ] Tidak ada duplikasi logika validasi atau pembuatan model.
- [ ] Konstanta digunakan untuk pilihan jenis surat dan status.

## Debugging di NetBeans

- [ ] Jalankan program dengan **Debug Project**.
- [ ] Pasang breakpoint pada `PengajuanController.prosesPengajuan()`.
- [ ] Gunakan **Step Over** untuk mengikuti proses tambah pengajuan.
- [ ] Periksa nilai nama, NPM, jenis surat, detail, dan keperluan di panel Variables.
- [ ] Uji input kosong, NPM bukan angka, dan semester di luar rentang.
- [ ] Periksa proses edit agar nomor pengajuan dan status lama tetap sama.
- [ ] Periksa proses pembaruan status dan penghapusan data.

## Unit Test

- [ ] Jalankan `mvn test` atau **Test Project** dari NetBeans.
- [ ] Pastikan seluruh test pada `PengajuanServiceTest` berstatus Passed.
- [ ] Simpan screenshot hasil pengujian dari NetBeans.

## Pengujian GUI

- [ ] Tambah Surat Keterangan Aktif Kuliah.
- [ ] Tambah Surat Pengantar Magang.
- [ ] Cari data berdasarkan nama, NPM, atau nomor pengajuan.
- [ ] Urutkan data dengan klik judul kolom tabel.
- [ ] Edit data dan pastikan nomor serta status tetap.
- [ ] Ubah status pengajuan.
- [ ] Hapus data dengan konfirmasi.
- [ ] Simpan screenshot tampilan aplikasi.

**Catatan:** Checklist ini belum otomatis membuktikan proses Debugging atau GUI sudah dijalankan. Isi centang setelah pengujian dilakukan di NetBeans.
