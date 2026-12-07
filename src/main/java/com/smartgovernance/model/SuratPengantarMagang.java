package com.smartgovernance.model;

/**
 * Model pengajuan Surat Pengantar Magang.
 * Kelas ini mewarisi informasi umum dari PengajuanSurat.
 */
public class SuratPengantarMagang extends PengajuanSurat {

    private String namaInstansi;

    /**
     * Membuat pengajuan Surat Pengantar Magang.
     *
     * @param nomorPengajuan nomor unik pengajuan
     * @param namaMahasiswa nama mahasiswa pemohon
     * @param npm NPM mahasiswa
     * @param keperluan alasan pengajuan
     * @param namaInstansi nama instansi tujuan magang
     */
    public SuratPengantarMagang(String nomorPengajuan, String namaMahasiswa,
            String npm, String keperluan, String namaInstansi) {
        super(nomorPengajuan, namaMahasiswa, npm,
                JENIS_PENGANTAR_MAGANG, keperluan, STATUS_MENUNGGU);
        this.namaInstansi = namaInstansi;
    }

    /** Mengambil nama instansi tujuan magang.
     * @return nama instansi tujuan magang
     */
    public String getNamaInstansi() {
        return namaInstansi;
    }

    /**
     * Mengubah nama instansi tujuan.
     *
     * @param namaInstansi nama instansi baru
     */
    public void setNamaInstansi(String namaInstansi) {
        this.namaInstansi = namaInstansi;
    }

    /** @return nama instansi untuk ditampilkan pada tabel */
    @Override
    public String getDetailTambahan() {
        return namaInstansi;
    }

    /** @return nama instansi untuk dimasukkan kembali ke form */
    @Override
    public String getNilaiDetail() {
        return namaInstansi;
    }
}
