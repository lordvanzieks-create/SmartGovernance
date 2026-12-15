package com.smartgovernance.service;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.model.RiwayatStatus;
import com.smartgovernance.model.SuratAktifKuliah;
import com.smartgovernance.model.SuratPengantarMagang;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Menyimpan data pengajuan dan riwayat aktivitas ke berkas lokal. */
public class DataStore {

    private final Path folderData;
    private final Path filePengajuan;
    private final Path fileRiwayat;

    /** Penyimpanan standar pada folder pengguna, di luar folder source code. */
    public DataStore() {
        this(Path.of(System.getProperty("user.home"), ".smartgovernance", "data"));
    }

    /** Konstruktor dengan lokasi khusus untuk memudahkan pengujian. */
    public DataStore(Path folderData) {
        this.folderData = folderData;
        this.filePengajuan = folderData.resolve("pengajuan.tsv");
        this.fileRiwayat = folderData.resolve("riwayat.tsv");
    }

    public Path getFolderData() {
        return folderData;
    }

    /** Memuat seluruh pengajuan dan riwayat yang pernah disimpan. */
    public DataSnapshot muat() throws IOException {
        List<PengajuanSurat> pengajuan = new ArrayList<>();
        List<RiwayatStatus> riwayat = new ArrayList<>();

        if (Files.exists(filePengajuan)) {
            int nomorBaris = 0;
            for (String baris : Files.readAllLines(filePengajuan, StandardCharsets.UTF_8)) {
                nomorBaris++;
                if (baris.isBlank() || baris.startsWith("#")) continue;
                String[] kolom = baris.split("\\t", -1);
                if (kolom.length != 8) {
                    throw new IOException("Format data pengajuan tidak valid pada baris " + nomorBaris + ".");
                }
                try {
                    String nomor = decode(kolom[0]);
                    String nama = decode(kolom[1]);
                    String npm = decode(kolom[2]);
                    String jenis = decode(kolom[3]);
                    String keperluan = decode(kolom[4]);
                    String status = decode(kolom[5]);
                    String detail = decode(kolom[6]);
                    LocalDateTime tanggal = LocalDateTime.parse(decode(kolom[7]));

                    PengajuanSurat data;
                    if (PengajuanSurat.JENIS_AKTIF_KULIAH.equals(jenis)) {
                        data = new SuratAktifKuliah(nomor, nama, npm, keperluan,
                                Integer.parseInt(detail), status, tanggal);
                    } else if (PengajuanSurat.JENIS_PENGANTAR_MAGANG.equals(jenis)) {
                        data = new SuratPengantarMagang(nomor, nama, npm, keperluan,
                                detail, status, tanggal);
                    } else {
                        throw new IllegalArgumentException("Jenis surat tidak dikenal.");
                    }
                    pengajuan.add(data);
                } catch (RuntimeException ex) {
                    throw new IOException("Gagal membaca data pengajuan pada baris "
                            + nomorBaris + ": " + ex.getMessage(), ex);
                }
            }
        }

        if (Files.exists(fileRiwayat)) {
            int nomorBaris = 0;
            for (String baris : Files.readAllLines(fileRiwayat, StandardCharsets.UTF_8)) {
                nomorBaris++;
                if (baris.isBlank() || baris.startsWith("#")) continue;
                String[] kolom = baris.split("\\t", -1);
                if (kolom.length != 6) {
                    throw new IOException("Format riwayat tidak valid pada baris " + nomorBaris + ".");
                }
                try {
                    riwayat.add(new RiwayatStatus(
                            decode(kolom[0]), decode(kolom[1]),
                            LocalDateTime.parse(decode(kolom[2])),
                            decode(kolom[3]), decode(kolom[4]), decode(kolom[5])
                    ));
                } catch (RuntimeException ex) {
                    throw new IOException("Gagal membaca riwayat pada baris "
                            + nomorBaris + ": " + ex.getMessage(), ex);
                }
            }
        }
        return new DataSnapshot(pengajuan, riwayat);
    }

    /** Menyimpan data terbaru secara lokal. */
    public void simpan(List<PengajuanSurat> pengajuan,
            List<RiwayatStatus> riwayat) throws IOException {
        Files.createDirectories(folderData);
        List<String> barisPengajuan = new ArrayList<>();
        barisPengajuan.add("# SmartGovernance data v1 - jangan diedit saat aplikasi berjalan");
        for (PengajuanSurat data : pengajuan) {
            barisPengajuan.add(String.join("\t",
                    encode(data.getNomorPengajuan()),
                    encode(data.getNamaMahasiswa()),
                    encode(data.getNpm()),
                    encode(data.getJenisSurat()),
                    encode(data.getKeperluan()),
                    encode(data.getStatus()),
                    encode(data.getNilaiDetail()),
                    encode(data.getTanggalPengajuan().toString())
            ));
        }

        List<String> barisRiwayat = new ArrayList<>();
        barisRiwayat.add("# SmartGovernance activity log v1");
        for (RiwayatStatus item : riwayat) {
            barisRiwayat.add(String.join("\t",
                    encode(item.getNomorPengajuan()),
                    encode(item.getNamaMahasiswa()),
                    encode(item.getWaktu().toString()),
                    encode(item.getStatusSebelumnya()),
                    encode(item.getStatusBaru()),
                    encode(item.getKeterangan())
            ));
        }
        tulisAtomik(filePengajuan, barisPengajuan);
        tulisAtomik(fileRiwayat, barisRiwayat);
    }

    private void tulisAtomik(Path tujuan, List<String> baris) throws IOException {
        Path sementara = Files.createTempFile(folderData, tujuan.getFileName().toString(), ".tmp");
        try {
            Files.write(sementara, baris, StandardCharsets.UTF_8);
            try {
                Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(sementara);
        }
    }

    private String encode(String nilai) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
                (nilai == null ? "" : nilai).getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String nilai) {
        return new String(Base64.getUrlDecoder().decode(nilai), StandardCharsets.UTF_8);
    }

    public record DataSnapshot(List<PengajuanSurat> pengajuan,
            List<RiwayatStatus> riwayat) { }
}
