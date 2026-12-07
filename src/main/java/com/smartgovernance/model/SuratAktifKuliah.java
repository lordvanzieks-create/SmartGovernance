package com.smartgovernance.model;

/**
 * Model pengajuan Surat Keterangan Aktif Kuliah.
 * Kelas ini mewarisi informasi umum dari PengajuanSurat.
 */
public class SuratAktifKuliah extends PengajuanSurat {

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
        super(nomorPengajuan, namaMahasiswa, npm,
                JENIS_AKTIF_KULIAH, keperluan, STATUS_MENUNGGU);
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
}
