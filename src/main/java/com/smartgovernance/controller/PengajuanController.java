package com.smartgovernance.controller;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.service.PengajuanService;
import com.smartgovernance.view.MainView;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.Alert;

/**
 * Menghubungkan aksi pengguna pada MainView dengan aturan bisnis dan model.
 * Controller mengatur proses tambah, edit, hapus, pencarian, dan status.
 */
public class PengajuanController {

    private final MainView view;
    private final PengajuanService pengajuanService;
    private final ObservableList<PengajuanSurat> daftarPengajuan;
    private PengajuanSurat pengajuanSedangDiedit;

    /**
     * Membuat controller untuk tampilan utama.
     *
     * @param view tampilan yang dikendalikan
     */
    public PengajuanController(MainView view) {
        if (view == null) {
            throw new IllegalArgumentException("View tidak boleh null.");
        }
        this.view = view;
        this.pengajuanService = new PengajuanService();
        this.daftarPengajuan = FXCollections.observableArrayList();
    }

    /**
     * Mengatur data tabel dan memasang seluruh event handler antarmuka.
     */
    public void initialize() {
        aturDataTabel();
        aturEventHandler();
        perbaruiRingkasan();
    }

    private void aturDataTabel() {
        FilteredList<PengajuanSurat> dataTerfilter =
                new FilteredList<>(daftarPengajuan, data -> true);
        SortedList<PengajuanSurat> dataTersortir = new SortedList<>(dataTerfilter);
        dataTersortir.comparatorProperty().bind(
                view.getTabelPengajuan().comparatorProperty()
        );
        view.getTabelPengajuan().setItems(dataTersortir);

        view.getPencarianField().textProperty().addListener(
                (observable, nilaiLama, nilaiBaru) -> terapkanPencarian(dataTerfilter, nilaiBaru)
        );
    }

    private void aturEventHandler() {
        view.getAjukanButton().setOnAction(event -> prosesPengajuan());
        view.getResetButton().setOnAction(event -> resetForm());
        view.getPerbaruiStatusButton().setOnAction(event -> perbaruiStatus());
        view.getEditButton().setOnAction(event -> mulaiEditPengajuan());
        view.getHapusButton().setOnAction(event -> hapusPengajuan());
        view.getJenisSuratCombo().setOnAction(event -> view.perbaruiInputTambahan());

        view.getTabelPengajuan().getSelectionModel().selectedItemProperty().addListener(
                (observable, dataLama, dataBaru) -> {
                    view.getStatusCombo().setValue(
                            dataBaru == null ? null : dataBaru.getStatus()
                    );
                }
        );
    }

    private void terapkanPencarian(FilteredList<PengajuanSurat> dataTerfilter,
            String kataKunci) {
        String cari = kataKunci == null
                ? ""
                : kataKunci.trim().toLowerCase(Locale.ROOT);

        dataTerfilter.setPredicate(surat -> {
            if (cari.isEmpty()) {
                return true;
            }
            return cocok(surat.getNomorPengajuan(), cari)
                    || cocok(surat.getNamaMahasiswa(), cari)
                    || cocok(surat.getNpm(), cari)
                    || cocok(surat.getJenisSurat(), cari)
                    || cocok(surat.getKeperluan(), cari)
                    || cocok(surat.getStatus(), cari)
                    || cocok(surat.getDetailTambahan(), cari);
        });
    }

    private boolean cocok(String teks, String kataKunci) {
        return teks != null && teks.toLowerCase(Locale.ROOT).contains(kataKunci);
    }

    private void prosesPengajuan() {
        String nama = view.getNamaField().getText();
        String npm = view.getNpmField().getText();
        String jenis = view.getJenisSuratCombo().getValue();
        String keperluan = view.getKeperluanArea().getText();
        String detail = view.getDetailField().getText();

        try {
            if (pengajuanSedangDiedit == null) {
                PengajuanSurat suratBaru = pengajuanService.buatPengajuan(
                        nama, npm, jenis, keperluan, detail
                );
                daftarPengajuan.add(suratBaru);
                view.tampilkanPesan(
                        Alert.AlertType.INFORMATION,
                        "Berhasil",
                        "Pengajuan berhasil dikirim.",
                        "Nomor pengajuan: " + suratBaru.getNomorPengajuan()
                                + "\nStatus: " + suratBaru.getStatus()
                );
            } else {
                int indeks = daftarPengajuan.indexOf(pengajuanSedangDiedit);
                if (indeks < 0) {
                    throw new IllegalArgumentException(
                            "Data pengajuan yang diedit sudah tidak tersedia."
                    );
                }

                PengajuanSurat dataBaru = pengajuanService.perbaruiPengajuan(
                        pengajuanSedangDiedit, nama, npm, jenis, keperluan, detail
                );
                daftarPengajuan.set(indeks, dataBaru);
                view.tampilkanPesan(
                        Alert.AlertType.INFORMATION,
                        "Berhasil",
                        "Data pengajuan berhasil diperbarui.",
                        "Nomor pengajuan tetap: " + dataBaru.getNomorPengajuan()
                                + "\nStatus tetap: " + dataBaru.getStatus()
                );
            }

            resetForm();
            perbaruiRingkasan();
        } catch (IllegalArgumentException exception) {
            view.tampilkanPesan(
                    Alert.AlertType.WARNING,
                    "Data Tidak Valid",
                    "Periksa kembali data pengajuan.",
                    exception.getMessage()
            );
        }
    }

    private void mulaiEditPengajuan() {
        PengajuanSurat terpilih = view.getTabelPengajuan()
                .getSelectionModel().getSelectedItem();

        if (terpilih == null) {
            tampilkanPeringatan("Data Belum Dipilih",
                    "Pilih salah satu baris pada tabel terlebih dahulu.");
            return;
        }

        pengajuanSedangDiedit = terpilih;
        view.isiForm(terpilih);
        view.aturModeEdit(true);
        view.getNamaField().requestFocus();
    }

    private void perbaruiStatus() {
        PengajuanSurat terpilih = view.getTabelPengajuan()
                .getSelectionModel().getSelectedItem();

        try {
            pengajuanService.perbaruiStatus(terpilih, view.getStatusCombo().getValue());
            view.getTabelPengajuan().refresh();
            perbaruiRingkasan();
            view.tampilkanPesan(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Status berhasil diperbarui.",
                    terpilih.getNomorPengajuan() + " sekarang berstatus: "
                            + terpilih.getStatus()
            );
        } catch (IllegalArgumentException exception) {
            tampilkanPeringatan("Status Tidak Dapat Diperbarui", exception.getMessage());
        }
    }

    private void hapusPengajuan() {
        PengajuanSurat terpilih = view.getTabelPengajuan()
                .getSelectionModel().getSelectedItem();

        if (terpilih == null) {
            tampilkanPeringatan("Data Belum Dipilih",
                    "Pilih salah satu baris pada tabel terlebih dahulu.");
            return;
        }

        boolean dikonfirmasi = view.konfirmasiHapus(terpilih.getNomorPengajuan());
        if (!dikonfirmasi) {
            return;
        }

        daftarPengajuan.remove(terpilih);
        if (pengajuanSedangDiedit == terpilih) {
            resetForm();
        }
        view.getTabelPengajuan().getSelectionModel().clearSelection();
        perbaruiRingkasan();
    }

    private void resetForm() {
        pengajuanSedangDiedit = null;
        view.kosongkanForm();
        view.aturModeEdit(false);
        view.getTabelPengajuan().getSelectionModel().clearSelection();
        view.getNamaField().requestFocus();
    }

    private void perbaruiRingkasan() {
        long menunggu = daftarPengajuan.stream()
                .filter(surat -> PengajuanService.STATUS_MENUNGGU.equals(surat.getStatus()))
                .count();
        long disetujui = daftarPengajuan.stream()
                .filter(surat -> PengajuanService.STATUS_DISETUJUI.equals(surat.getStatus()))
                .count();
        view.perbaruiRingkasan(daftarPengajuan.size(), menunggu, disetujui);
    }

    private void tampilkanPeringatan(String header, String pesan) {
        view.tampilkanPesan(
                Alert.AlertType.WARNING,
                "Perhatian",
                header,
                pesan
        );
    }
}
