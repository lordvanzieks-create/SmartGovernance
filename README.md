# Smart Governance

Smart Governance adalah program desktop berbasis JavaFX untuk mencatat dan melacak pengajuan surat administrasi mahasiswa. Jenis surat yang tersedia adalah Surat Keterangan Aktif Kuliah dan Surat Pengantar Magang.

## Fitur

- Menambahkan pengajuan surat dengan nomor pengajuan otomatis.
- Menampilkan daftar pengajuan pada tabel.
- Mencari data berdasarkan nomor, nama, NPM, jenis surat, detail, keperluan, atau status.
- Mengurutkan data dengan menekan judul kolom tabel.
- Mengubah data pengajuan tanpa mengganti nomor dan status yang sudah ada.
- Memperbarui status pengajuan.
- Menghapus data dengan konfirmasi.
- Menampilkan ringkasan jumlah pengajuan, menunggu verifikasi, dan disetujui.
- Menampilkan preview isi surat sesuai jenis pengajuan dan menyimpannya sebagai berkas `.txt`.
- Menampilkan dashboard statistik berbentuk diagram lingkaran per jenis surat dan diagram batang per status.
- Menampilkan panduan pengisian dan persyaratan data untuk setiap jenis surat.
- Menampilkan arsip pengajuan yang telah disetujui atau ditolak beserta riwayat aktivitas/status.
- Menyimpan data pengajuan dan riwayat secara lokal agar tetap tersedia setelah aplikasi ditutup.
- Memvalidasi isian wajib, NPM, dan semester.

## Teknologi

- Java JDK 17
- JavaFX 21.0.13
- Maven
- JUnit 5
- NetBeans atau IDE Java lain

## Struktur Project

```text
SmartGovernance/
├── src/
│   ├── main/
│   │   ├── java/com/smartgovernance/
│   │   │   ├── Main.java
│   │   │   ├── controller/PengajuanController.java
│   │   │   ├── model/
│   │   │   │   ├── PengajuanSurat.java
│   │   │   │   ├── RiwayatStatus.java
│   │   │   │   ├── SuratAktifKuliah.java
│   │   │   │   ├── SuratPengantarMagang.java
│   │   │   │   └── DapatDicetak.java
│   │   │   ├── service/
│   │   │   │   ├── PengajuanService.java
│   │   │   │   └── DataStore.java
│   │   │   └── view/MainView.java
│   │   └── resources/com/smartgovernance/style.css
│   └── test/java/com/smartgovernance/service/
│       ├── PengajuanServiceTest.java
│       └── DataStoreTest.java
├── docs/
│   ├── CHECKLIST_PENGUJIAN.md
│   └── CODE_REVIEW.md
├── pom.xml
└── README.md
```

## Pembagian MVC

- **Model:** `PengajuanSurat` merupakan abstract class untuk data umum dan kontrak perilaku surat. `SuratAktifKuliah` serta `SuratPengantarMagang` mewarisi kelas tersebut dan menyediakan template surat masing-masing.
- **Interface:** `DapatDicetak` menetapkan perilaku ekspor isi surat ke teks dan diimplementasikan oleh kedua subclass.
- **View:** `MainView` berisi komponen JavaFX seperti form, tabel, tombol, dan ringkasan. View tidak menjalankan aturan bisnis.
- **Controller:** `PengajuanController` menerima aksi pengguna dan menghubungkan View dengan Model.
- **Aturan bisnis:** `PengajuanService` membuat dan memperbarui data serta memvalidasi isian sebelum diteruskan ke Model.
- **Penyimpanan:** `DataStore` memuat dan menyimpan data pengajuan serta riwayat aktivitas di folder data lokal pengguna.

## Menjalankan Program

### Melalui NetBeans

1. Buka NetBeans.
2. Pilih **File > Open Project**.
3. Pilih folder project yang berisi `pom.xml`.
4. Tunggu Maven memuat dependency.
5. Jalankan project dengan tombol **Run Project**.

### Melalui terminal

Jalankan perintah dari folder yang berisi `pom.xml`:

```bash
mvn clean javafx:run
```

## Menjalankan Unit Test

Melalui terminal:

```bash
mvn test
```

Melalui NetBeans, klik kanan project atau folder test, lalu pilih **Test**.

Test menggunakan JUnit 5. `PengajuanServiceTest` menguji validasi dan aturan bisnis, sedangkan `DataStoreTest` menguji penyimpanan/pemulihan data dan penomoran otomatis.

## Penyimpanan Data Lokal

Data pengajuan dan aktivitas disimpan otomatis pada folder pengguna, bukan di dalam folder source project:

- Windows: `%USERPROFILE%\.smartgovernance\data`
- Linux/macOS: `~/.smartgovernance/data`

File `pengajuan.tsv` menyimpan data pengajuan, sedangkan `riwayat.tsv` menyimpan catatan aktivitas. Jangan menghapus kedua file tersebut apabila ingin mempertahankan data. Jika aplikasi dijalankan pada komputer atau akun pengguna yang berbeda, data lokal tidak otomatis ikut berpindah.

## Halaman Tambahan

- **Panduan & Persyaratan:** menjelaskan kolom yang perlu disiapkan untuk Surat Keterangan Aktif Kuliah dan Surat Pengantar Magang, alur pengajuan, serta arti setiap status.
- **Riwayat & Arsip:** menampilkan pengajuan yang berstatus Disetujui atau Ditolak serta catatan pembuatan pengajuan, perubahan data, dan perubahan status. Menghapus pengajuan juga menghapus catatan aktivitas yang terkait.
