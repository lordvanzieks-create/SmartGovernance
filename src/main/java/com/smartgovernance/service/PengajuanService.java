package com.smartgovernance.service;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.model.SuratAktifKuliah;
import com.smartgovernance.model.SuratPengantarMagang;
import java.util.Locale;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;

/**
 * Menangani aturan bisnis pengajuan surat dan validasi data.
 * Kelas ini tidak bergantung pada JavaFX agar logikanya mudah diuji.
 */
public class PengajuanService {

    /** Pilihan jenis surat keterangan aktif kuliah. */
    public static final String JENIS_AKTIF_KULIAH = PengajuanSurat.JENIS_AKTIF_KULIAH;
    /** Pilihan jenis surat pengantar magang. */
    public static final String JENIS_PENGANTAR_MAGANG = PengajuanSurat.JENIS_PENGANTAR_MAGANG;
    /** Status awal sebuah pengajuan. */
    public static final String STATUS_MENUNGGU = PengajuanSurat.STATUS_MENUNGGU;
    /** Status ketika pengajuan sedang diproses. */
    public static final String STATUS_DIPROSES = PengajuanSurat.STATUS_DIPROSES;
    /** Status ketika pengajuan disetujui. */
    public static final String STATUS_DISETUJUI = PengajuanSurat.STATUS_DISETUJUI;
    /** Status ketika pengajuan ditolak. */
    public static final String STATUS_DITOLAK = PengajuanSurat.STATUS_DITOLAK;

    private static final int SEMESTER_MINIMUM = 1;
    private static final int SEMESTER_MAKSIMUM = 14;
    private static final Set<String> STATUS_VALID = Set.of(
            STATUS_MENUNGGU,
            STATUS_DIPROSES,
            STATUS_DISETUJUI,
            STATUS_DITOLAK
    );

    private int nomorBerikutnya = 1;

    /** Membuat pengelola aturan bisnis dengan nomor pengajuan dimulai dari satu. */
    public PengajuanService() {
    }

    /**
     * Membuat pengajuan baru setelah memvalidasi seluruh isian.
     *
     * @param namaMahasiswa nama mahasiswa
     * @param npm NPM mahasiswa
     * @param jenisSurat jenis surat yang dipilih
     * @param keperluan alasan pengajuan
     * @param detail semester atau nama instansi
     * @return objek pengajuan yang berhasil dibuat
     * @throws IllegalArgumentException jika data tidak valid
     */
    public PengajuanSurat buatPengajuan(String namaMahasiswa, String npm,
            String jenisSurat, String keperluan, String detail) {
        validasiData(namaMahasiswa, npm, jenisSurat, keperluan, detail);
        String nomor = String.format(Locale.ROOT, "SURAT-%03d", nomorBerikutnya++);
        return buatObjek(nomor, namaMahasiswa.trim(), npm.trim(), jenisSurat,
                keperluan.trim(), detail.trim(), STATUS_MENUNGGU);
    }

    /**
     * Membuat data pengganti dengan tetap mempertahankan nomor dan status lama.
     *
     * @param dataLama data pengajuan yang akan diedit
     * @param namaMahasiswa nama baru mahasiswa
     * @param npm NPM baru mahasiswa
     * @param jenisSurat jenis surat baru
     * @param keperluan alasan pengajuan yang baru
     * @param detail semester atau nama instansi yang baru
     * @return objek pengajuan hasil perubahan
     * @throws IllegalArgumentException jika data lama atau isian baru tidak valid
     */
    public PengajuanSurat perbaruiPengajuan(PengajuanSurat dataLama,
            String namaMahasiswa, String npm, String jenisSurat,
            String keperluan, String detail) {
        if (dataLama == null) {
            throw new IllegalArgumentException("Pilih data pengajuan yang akan diedit.");
        }

        validasiData(namaMahasiswa, npm, jenisSurat, keperluan, detail);
        return buatObjek(dataLama.getNomorPengajuan(), namaMahasiswa.trim(),
                npm.trim(), jenisSurat, keperluan.trim(), detail.trim(),
                dataLama.getStatus(), dataLama.getTanggalPengajuan());
    }

    /** Memulihkan data dari penyimpanan lokal tanpa mengubah nomor dan tanggalnya. */
    public PengajuanSurat pulihkanPengajuan(String nomor, String nama, String npm,
            String jenis, String keperluan, String detail, String status,
            LocalDateTime tanggal) {
        return buatObjek(nomor, nama, npm, jenis, keperluan, detail, status, tanggal);
    }

    /** Menyesuaikan nomor otomatis agar tidak bertabrakan dengan data tersimpan. */
    public void sinkronkanNomorBerikutnya(Collection<PengajuanSurat> data) {
        int terbesar = 0;
        Pattern pola = Pattern.compile("SURAT-(\\d+)");
        for (PengajuanSurat item : data) {
            Matcher matcher = pola.matcher(item.getNomorPengajuan());
            if (matcher.matches()) {
                terbesar = Math.max(terbesar, Integer.parseInt(matcher.group(1)));
            }
        }
        nomorBerikutnya = terbesar + 1;
    }

    /**
     * Memvalidasi dan memperbarui status pengajuan.
     *
     * @param pengajuan data yang statusnya akan diubah
     * @param statusBaru status yang dipilih
     * @throws IllegalArgumentException jika data atau status tidak valid
     */
    public void perbaruiStatus(PengajuanSurat pengajuan, String statusBaru) {
        if (pengajuan == null) {
            throw new IllegalArgumentException("Pilih data pengajuan terlebih dahulu.");
        }
        if (statusBaru == null || !STATUS_VALID.contains(statusBaru)) {
            throw new IllegalArgumentException("Status pengajuan tidak tersedia.");
        }
        pengajuan.setStatus(statusBaru);
    }

    private void validasiData(String nama, String npm, String jenis,
            String keperluan, String detail) {
        wajibDiisi(nama, "Nama mahasiswa");
        wajibDiisi(npm, "NPM");
        wajibDiisi(jenis, "Jenis surat");
        wajibDiisi(keperluan, "Keperluan");
        wajibDiisi(detail, "Detail pengajuan");

        if (!npm.trim().matches("[0-9]+")) {
            throw new IllegalArgumentException("NPM harus berupa angka.");
        }

        if (JENIS_AKTIF_KULIAH.equals(jenis)) {
            validasiSemester(detail);
        } else if (!JENIS_PENGANTAR_MAGANG.equals(jenis)) {
            throw new IllegalArgumentException("Jenis surat tidak tersedia.");
        }
    }

    private void wajibDiisi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
    }

    private void validasiSemester(String detail) {
        final int semester;
        try {
            semester = Integer.parseInt(detail.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Semester harus berupa angka 1 sampai 14.");
        }

        if (semester < SEMESTER_MINIMUM || semester > SEMESTER_MAKSIMUM) {
            throw new IllegalArgumentException("Semester harus berada pada rentang 1 sampai 14.");
        }
    }

    private PengajuanSurat buatObjek(String nomor, String nama, String npm,
            String jenis, String keperluan, String detail, String status) {
        return buatObjek(nomor, nama, npm, jenis, keperluan, detail,
                status, LocalDateTime.now());
    }

    private PengajuanSurat buatObjek(String nomor, String nama, String npm,
            String jenis, String keperluan, String detail, String status,
            LocalDateTime tanggal) {
        if (JENIS_AKTIF_KULIAH.equals(jenis)) {
            return new SuratAktifKuliah(nomor, nama, npm, keperluan,
                    Integer.parseInt(detail), status, tanggal);
        }
        if (JENIS_PENGANTAR_MAGANG.equals(jenis)) {
            return new SuratPengantarMagang(nomor, nama, npm, keperluan,
                    detail, status, tanggal);
        }
        throw new IllegalArgumentException("Jenis surat tidak tersedia.");
    }
}
