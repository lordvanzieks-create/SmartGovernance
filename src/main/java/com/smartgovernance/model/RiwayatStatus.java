package com.smartgovernance.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Mencatat aktivitas dan perubahan status pada sebuah pengajuan. */
public class RiwayatStatus {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final String nomorPengajuan;
    private final String namaMahasiswa;
    private final LocalDateTime waktu;
    private final String statusSebelumnya;
    private final String statusBaru;
    private final String keterangan;

    public RiwayatStatus(String nomorPengajuan, String namaMahasiswa,
            LocalDateTime waktu, String statusSebelumnya,
            String statusBaru, String keterangan) {
        this.nomorPengajuan = nomorPengajuan;
        this.namaMahasiswa = namaMahasiswa;
        this.waktu = waktu == null ? LocalDateTime.now() : waktu;
        this.statusSebelumnya = statusSebelumnya;
        this.statusBaru = statusBaru;
        this.keterangan = keterangan;
    }

    public String getNomorPengajuan() { return nomorPengajuan; }
    public String getNamaMahasiswa() { return namaMahasiswa; }
    public LocalDateTime getWaktu() { return waktu; }
    public String getWaktuText() { return waktu.format(FORMAT_TANGGAL); }
    public String getStatusSebelumnya() { return statusSebelumnya; }
    public String getStatusBaru() { return statusBaru; }
    public String getKeterangan() { return keterangan; }
}
