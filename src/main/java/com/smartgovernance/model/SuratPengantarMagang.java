package com.smartgovernance.model;

import java.time.LocalDateTime;

/**
 * Model pengajuan Surat Pengantar Magang.
 * Kelas ini mewarisi informasi umum dari PengajuanSurat.
 */
public class SuratPengantarMagang extends PengajuanSurat implements DapatDicetak {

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
        this(nomorPengajuan, namaMahasiswa, npm, keperluan, namaInstansi,
                STATUS_MENUNGGU, LocalDateTime.now());
    }

    /** Konstruktor untuk memulihkan data tersimpan dengan tanggal dan status asli. */
    public SuratPengantarMagang(String nomorPengajuan, String namaMahasiswa,
            String npm, String keperluan, String namaInstansi, String status,
            LocalDateTime tanggalPengajuan) {
        super(nomorPengajuan, namaMahasiswa, npm,
                JENIS_PENGANTAR_MAGANG, keperluan, status, tanggalPengajuan);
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

    /** Template surat pengantar magang. */
    @Override
    public String buatIsiSurat() {
        return "SURAT PENGANTAR MAGANG\\n"
                + "Nomor: " + getNomorPengajuan() + "\\n\\n"
                + "Kepada Yth. Pimpinan " + namaInstansi + "\\n\\n"
                + "Dengan ini mengajukan mahasiswa berikut untuk melaksanakan "
                + "kegiatan magang:\\n"
                + "Nama: " + getNamaMahasiswa() + "\\n"
                + "NPM: " + getNpm() + "\\n"
                + "Instansi Tujuan: " + namaInstansi + "\\n"
                + "Keperluan: " + getKeperluan() + "\\n\\n"
                + "Demikian surat pengantar ini dibuat untuk dipergunakan "
                + "sebagaimana mestinya.\\n"
                + "Status Pengajuan: " + getStatus();
    }

    @Override
    public String ekspor() {
        return buatIsiSurat();
    }
}
