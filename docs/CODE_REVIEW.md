# Catatan Code Review Smart Governance

## Pemeriksaan struktur

| Bagian | Tanggung jawab |
|---|---|
| `Main.java` | Menyiapkan View, Controller, dan jendela JavaFX. |
| `MainView.java` | Menyediakan enam halaman: Form Pengajuan, Pelacakan, Preview Surat, Statistik, Panduan & Persyaratan, serta Riwayat & Arsip. |
| `PengajuanController.java` | Menangani event, validasi alur, filter, pencatatan aktivitas, dan sinkronisasi tampilan. |
| `PengajuanService.java` | Membuat dan memperbarui data serta menjalankan validasi tanpa bergantung pada JavaFX. |
| `DataStore.java` | Memuat dan menyimpan pengajuan serta riwayat ke berkas lokal. |
| `PengajuanSurat` dan subclass | Menyimpan data umum dan detail sesuai jenis surat. |
| `RiwayatStatus.java` | Mewakili satu catatan aktivitas atau perubahan status. |

## Pemeriksaan logika

- Nomor pengajuan dibuat otomatis dan tidak bertambah ketika validasi gagal.
- Nomor berikutnya disesuaikan dengan nomor tertinggi yang berhasil dimuat dari penyimpanan.
- Edit data mempertahankan nomor, status, dan tanggal pengajuan awal.
- Semester aktif kuliah dibatasi dari 1 sampai 14 dan NPM harus berupa angka.
- Arsip hanya menampilkan data berstatus Disetujui atau Ditolak.
- Riwayat mencatat pembuatan, perubahan data, dan perubahan status.
- Penghapusan data menghapus catatan riwayat yang terkait.
- Data pengajuan dan riwayat dimuat kembali ketika aplikasi dijalankan.
- Panduan menyesuaikan dua jenis surat dan empat status yang tersedia pada aplikasi.

## Hasil pemeriksaan lokal

- Source model dan service dikompilasi menggunakan JDK 21.
- Uji smoke test penyimpanan, pemuatan ulang data, pemulihan status, riwayat, dan penomoran otomatis berhasil.
- Seluruh file Java lolos pemeriksaan sintaks.
- Build penuh JavaFX dan uji JUnit belum dijalankan pada lingkungan penyusunan karena Maven dan library JavaFX tidak tersedia. Jalankan `mvn test` dan `mvn clean javafx:run` pada komputer yang memiliki Maven serta akses dependency JavaFX.
