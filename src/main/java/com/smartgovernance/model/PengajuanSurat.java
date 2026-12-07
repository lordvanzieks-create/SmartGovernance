package com.smartgovernance.model;

/**
 * Model dasar yang menyimpan informasi umum pengajuan surat mahasiswa.
 * Kelas turunan menambahkan detail khusus sesuai jenis surat.
 */
public class PengajuanSurat {

    /** Nama jenis surat keterangan aktif kuliah. */
    public static final String JENIS_AKTIF_KULIAH = "Surat Keterangan Aktif Kuliah";
    /** Nama jenis surat pengantar magang. */
    public static final String JENIS_PENGANTAR_MAGANG = "Surat Pengantar Magang";
    /** Status awal setiap pengajuan baru. */
    public static final String STATUS_MENUNGGU = "Menunggu Verifikasi";
    /** Status saat pengajuan sedang diproses. */
    public static final String STATUS_DIPROSES = "Diproses";
    /** Status saat pengajuan telah disetujui. */
    public static final String STATUS_DISETUJUI = "Disetujui";
    /** Status saat pengajuan ditolak. */
    public static final String STATUS_DITOLAK = "Ditolak";

    private final String nomorPengajuan;
    private final String jenisSurat;
    private String namaMahasiswa;
    private String npm;
    private String keperluan;
    private String status;

    /**
     * Membuat data pengajuan surat.
     *
     * @param nomorPengajuan nomor unik pengajuan
     * @param namaMahasiswa nama mahasiswa pemohon
     * @param npm nomor pokok mahasiswa
     * @param jenisSurat jenis surat yang diminta
     * @param keperluan alasan pengajuan surat
     * @param status status awal pengajuan
     */
    public PengajuanSurat(String nomorPengajuan, String namaMahasiswa,
            String npm, String jenisSurat, String keperluan, String status) {
        this.nomorPengajuan = nomorPengajuan;
        this.namaMahasiswa = namaMahasiswa;
        this.npm = npm;
        this.jenisSurat = jenisSurat;
        this.keperluan = keperluan;
        this.status = status;
    }

    /** Mengambil nomor unik pengajuan.
     * @return nomor unik pengajuan
     */
    public String getNomorPengajuan() {
        return nomorPengajuan;
    }

    /** Mengambil nama mahasiswa pemohon.
     * @return nama mahasiswa pemohon
     */
    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    /**
     * Mengubah nama mahasiswa.
     *
     * @param namaMahasiswa nama baru mahasiswa
     */
    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    /** Mengambil NPM mahasiswa.
     * @return NPM mahasiswa
     */
    public String getNpm() {
        return npm;
    }

    /**
     * Mengubah NPM mahasiswa.
     *
     * @param npm NPM baru
     */
    public void setNpm(String npm) {
        this.npm = npm;
    }

    /** Mengambil jenis surat yang diajukan.
     * @return jenis surat yang diajukan
     */
    public String getJenisSurat() {
        return jenisSurat;
    }

    /** Mengambil keperluan pengajuan surat.
     * @return keperluan pengajuan surat
     */
    public String getKeperluan() {
        return keperluan;
    }

    /**
     * Mengubah keperluan pengajuan.
     *
     * @param keperluan keperluan baru
     */
    public void setKeperluan(String keperluan) {
        this.keperluan = keperluan;
    }

    /** Mengambil status pengajuan saat ini.
     * @return status pengajuan saat ini
     */
    public String getStatus() {
        return status;
    }

    /**
     * Mengubah status pengajuan.
     * Validasi pilihan status dilakukan oleh PengajuanService.
     *
     * @param status status baru
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Mengambil detail khusus dari masing-masing jenis surat.
     *
     * @return detail tambahan untuk ditampilkan pada tabel
     */
    public String getDetailTambahan() {
        return "-";
    }

    /**
     * Mengambil nilai detail yang bisa dimasukkan kembali ke form.
     *
     * @return nilai detail asli, bukan teks format tabel
     */
    public String getNilaiDetail() {
        return "";
    }
}
