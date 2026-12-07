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
│   │   │   ├── controller/
│   │   │   │   └── PengajuanController.java
│   │   │   ├── model/
│   │   │   │   ├── PengajuanSurat.java
│   │   │   │   ├── SuratAktifKuliah.java
│   │   │   │   └── SuratPengantarMagang.java
│   │   │   ├── service/
│   │   │   │   └── PengajuanService.java
│   │   │   └── view/
│   │   │       └── MainView.java
│   │   └── resources/com/smartgovernance/
│   │       └── style.css
│   └── test/java/com/smartgovernance/service/
│       └── PengajuanServiceTest.java
├── docs/
│   ├── CHECKLIST_PENGUJIAN.md
│   └── CODE_REVIEW.md
├── pom.xml
└── README.md
```

## Pembagian MVC

- **Model:** `PengajuanSurat`, `SuratAktifKuliah`, dan `SuratPengantarMagang` menyimpan data pengajuan.
- **View:** `MainView` berisi komponen JavaFX seperti form, tabel, tombol, dan ringkasan. View tidak menjalankan aturan bisnis.
- **Controller:** `PengajuanController` menerima aksi pengguna dan menghubungkan View dengan Model.
- **Aturan bisnis:** `PengajuanService` membuat dan memperbarui data serta memvalidasi isian sebelum diteruskan ke Model.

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

Melalui NetBeans, klik kanan project atau file test `PengajuanServiceTest.java`, lalu pilih **Test**.

Test menggunakan JUnit 5 dan pola Arrange-Act-Assert. Skenario mencakup pembuatan dua jenis surat, batas semester, validasi NPM dan field wajib, edit data, serta validasi status.

## Catatan Data

Pada versi ini data pengajuan disimpan sementara selama program berjalan. Data akan kembali kosong ketika program ditutup. Penyimpanan permanen belum menjadi bagian dari fitur versi ini.
