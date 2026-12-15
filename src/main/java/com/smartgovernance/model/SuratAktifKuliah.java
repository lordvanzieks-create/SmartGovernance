package com.smartgovernance.model;

import java.time.LocalDateTime;

/**
 * Model pengajuan Surat Keterangan Aktif Kuliah.
 * Kelas ini mewarisi informasi umum dari PengajuanSurat.
 */
public class SuratAktifKuliah extends PengajuanSurat implements DapatDicetak {

    private int semester;

    /**
     * Membuat pengajuan Surat Keterangan Aktif Kuliah.
     *
     * @param nomorPengajuan nomor unik pengajuan
     * @param namaMahasiswa nama mahasiswa pemohon
     * @param npm NPM mahasiswa
     * @param keperluan alasan pengajuan
     * @param semester semester aktif mahasiswa
     */
    public SuratAktifKuliah(String nomorPengajuan, String namaMahasiswa,
            String npm, String keperluan, int semester) {
        this(nomorPengajuan, namaMahasiswa, npm, keperluan, semester,
                STATUS_MENUNGGU, LocalDateTime.now());
    }

    /** Konstruktor untuk memulihkan data tersimpan dengan tanggal dan status asli. */
    public SuratAktifKuliah(String nomorPengajuan, String namaMahasiswa,
            String npm, String keperluan, int semester, String status,
            LocalDateTime tanggalPengajuan) {
        super(nomorPengajuan, namaMahasiswa, npm,
                JENIS_AKTIF_KULIAH, keperluan, status, tanggalPengajuan);
        this.semester = semester;
    }

    /** Mengambil semester aktif mahasiswa.
     * @return semester aktif mahasiswa
     */
    public int getSemester() {
        return semester;
    }

    /**
     * Mengubah semester mahasiswa.
     *
     * @param semester semester baru
     */
    public void setSemester(int semester) {
        this.semester = semester;
    }

    /** @return detail semester dalam bentuk teks */
    @Override
    public String getDetailTambahan() {
        return "Semester " + semester;
    }

    /** @return angka semester dalam bentuk teks untuk form */
    @Override
    public String getNilaiDetail() {
        return String.valueOf(semester);
    }

    /** Template surat keterangan aktif kuliah. */
    @Override
    public String buatIsiSurat() {
        return "SURAT KETERANGAN AKTIF KULIAH\\n"
                + "Nomor: " + getNomorPengajuan() + "\\n\\n"
                + "Dengan ini menerangkan bahwa mahasiswa berikut:\\n"
                + "Nama: " + getNamaMahasiswa() + "\\n"
                + "NPM: " + getNpm() + "\\n"
                + "Semester: " + semester + "\\n"
                + "Keperluan: " + getKeperluan() + "\\n\\n"
                + "Surat ini dibuat untuk dipergunakan sebagaimana mestinya.\\n"
                + "Status Pengajuan: " + getStatus();
    }

    @Override
    public String ekspor() {
        return buatIsiSurat();
    }
}
