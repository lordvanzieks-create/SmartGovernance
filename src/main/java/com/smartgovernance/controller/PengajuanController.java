package com.smartgovernance.controller;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.model.RiwayatStatus;
import com.smartgovernance.service.PengajuanService;
import com.smartgovernance.service.DataStore;
import com.smartgovernance.view.MainView;
import java.util.Locale;
import java.io.IOException;
import java.time.LocalDateTime;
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
    private final ObservableList<RiwayatStatus> daftarRiwayat;
    private final DataStore dataStore;
    private FilteredList<PengajuanSurat> dataArsipTerfilter;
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
        this.daftarRiwayat = FXCollections.observableArrayList();
        this.dataStore = new DataStore();
    }

    /**
     * Mengatur data tabel dan memasang seluruh event handler antarmuka.
     */
    public void initialize() {
        muatDataTersimpan();
        aturDataTabel();
        aturDataArsip();
        aturEventHandler();
        perbaruiRingkasan();
    }

    private void muatDataTersimpan() {
        try {
            DataStore.DataSnapshot snapshot = dataStore.muat();
            daftarPengajuan.setAll(snapshot.pengajuan());
            daftarRiwayat.setAll(snapshot.riwayat());
            pengajuanService.sinkronkanNomorBerikutnya(daftarPengajuan);
        } catch (IOException exception) {
            view.tampilkanPesan(Alert.AlertType.ERROR, "Data Tidak Dapat Dibaca",
                    "Penyimpanan lokal tidak berhasil dimuat.",
                    exception.getMessage() + "\nLokasi data: " + dataStore.getFolderData());
        }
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

    private void aturDataArsip() {
        dataArsipTerfilter = new FilteredList<>(daftarPengajuan, data -> true);
        SortedList<PengajuanSurat> dataTersortir = new SortedList<>(dataArsipTerfilter);
        dataTersortir.comparatorProperty().bind(view.getTabelArsip().comparatorProperty());
        view.getTabelArsip().setItems(dataTersortir);
        view.getTabelRiwayat().setItems(daftarRiwayat);
        terapkanFilterArsip();
    }

    private void terapkanFilterArsip() {
        if (dataArsipTerfilter == null) return;
        String status = view.getFilterArsipCombo().getValue();
        String kataKunci = view.getPencarianArsipField().getText();
        String cari = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        dataArsipTerfilter.setPredicate(data -> {
            boolean selesai = PengajuanService.STATUS_DISETUJUI.equals(data.getStatus())
                    || PengajuanService.STATUS_DITOLAK.equals(data.getStatus());
            boolean cocokStatus = status == null || "Semua".equals(status)
                    || status.equals(data.getStatus());
            boolean cocokTeks = cari.isEmpty()
                    || cocok(data.getNomorPengajuan(), cari)
                    || cocok(data.getNamaMahasiswa(), cari)
                    || cocok(data.getNpm(), cari)
                    || cocok(data.getJenisSurat(), cari);
            return selesai && cocokStatus && cocokTeks;
        });
    }

    private void catatAktivitas(PengajuanSurat data, String statusLama,
            String statusBaru, String keterangan) {
        daftarRiwayat.add(0, new RiwayatStatus(data.getNomorPengajuan(),
                data.getNamaMahasiswa(), LocalDateTime.now(), statusLama,
                statusBaru, keterangan));
    }

    private void simpanData() {
        try {
            dataStore.simpan(daftarPengajuan, daftarRiwayat);
        } catch (IOException exception) {
            view.tampilkanPesan(Alert.AlertType.ERROR, "Gagal Menyimpan Data",
                    "Perubahan hanya tersimpan selama aplikasi berjalan.",
                    exception.getMessage() + "\nLokasi data: " + dataStore.getFolderData());
        }
    }

    private void aturEventHandler() {
        view.getAjukanButton().setOnAction(event -> prosesPengajuan());
        view.getResetButton().setOnAction(event -> resetForm());
        view.getPerbaruiStatusButton().setOnAction(event -> perbaruiStatus());
        view.getEditButton().setOnAction(event -> mulaiEditPengajuan());
        view.getHapusButton().setOnAction(event -> hapusPengajuan());
        view.getJenisSuratCombo().setOnAction(event -> view.perbaruiInputTambahan());
        view.getNavFormButton().setOnAction(event -> view.tampilkanHalamanForm());
        view.getNavTabelButton().setOnAction(event -> view.tampilkanHalamanTabel());
        view.getNavPreviewButton().setOnAction(event -> tampilkanPreviewTerpilih());
        view.getNavStatistikButton().setOnAction(event -> view.tampilkanHalamanStatistik());
        view.getNavPanduanButton().setOnAction(event -> view.tampilkanHalamanPanduan());
        view.getNavArsipButton().setOnAction(event -> view.tampilkanHalamanArsip());
        view.getFilterArsipCombo().setOnAction(event -> terapkanFilterArsip());
        view.getPencarianArsipField().textProperty().addListener(
                (observable, nilaiLama, nilaiBaru) -> terapkanFilterArsip());
        view.getSimpanSuratButton().setOnAction(event -> view.simpanPreview());

        view.getTabelPengajuan().getSelectionModel().selectedItemProperty().addListener(
                (observable, dataLama, dataBaru) -> {
                    view.getStatusCombo().setValue(
                            dataBaru == null ? null : dataBaru.getStatus()
                    );
                    if (dataBaru != null) {
                        view.tampilkanPreview(dataBaru.buatIsiSurat());
                    }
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

        boolean modeEdit = pengajuanSedangDiedit != null;

        try {
            if (!modeEdit) {
                PengajuanSurat suratBaru = pengajuanService.buatPengajuan(
                        nama, npm, jenis, keperluan, detail
                );
                daftarPengajuan.add(suratBaru);
                catatAktivitas(suratBaru, "-", suratBaru.getStatus(), "Pengajuan dibuat");
                simpanData();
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
                catatAktivitas(dataBaru, dataBaru.getStatus(), dataBaru.getStatus(),
                        "Data pengajuan diperbarui");
                simpanData();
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
            if (modeEdit) {
                view.tampilkanHalamanTabel();
            }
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
        view.tampilkanHalamanForm();
        view.getNamaField().requestFocus();
    }

    private void perbaruiStatus() {
        PengajuanSurat terpilih = view.getTabelPengajuan()
                .getSelectionModel().getSelectedItem();

        try {
            String statusLama = terpilih == null ? null : terpilih.getStatus();
            String statusBaru = view.getStatusCombo().getValue();
            pengajuanService.perbaruiStatus(terpilih, statusBaru);
            if (!statusLama.equals(statusBaru)) {
                catatAktivitas(terpilih, statusLama, statusBaru, "Status pengajuan diperbarui");
                simpanData();
            }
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
        daftarRiwayat.removeIf(item -> item.getNomorPengajuan()
                .equals(terpilih.getNomorPengajuan()));
        simpanData();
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

    private void tampilkanPreviewTerpilih() {
        PengajuanSurat terpilih = view.getTabelPengajuan()
                .getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            view.tampilkanPesan(Alert.AlertType.WARNING, "Data Belum Dipilih",
                    "Pilih pengajuan terlebih dahulu.",
                    "Buka halaman Pelacakan dan pilih salah satu baris.");
            return;
        }
        view.tampilkanPreview(terpilih.buatIsiSurat());
        view.tampilkanHalamanPreview();
    }

    private void perbaruiRingkasan() {
        view.perbaruiStatistik(daftarPengajuan);
        long menunggu = daftarPengajuan.stream()
                .filter(surat -> PengajuanService.STATUS_MENUNGGU.equals(surat.getStatus()))
                .count();
        long disetujui = daftarPengajuan.stream()
                .filter(surat -> PengajuanService.STATUS_DISETUJUI.equals(surat.getStatus()))
                .count();
        view.perbaruiRingkasan(daftarPengajuan.size(), menunggu, disetujui);
        if (dataArsipTerfilter != null) {
            terapkanFilterArsip();
            view.getTabelArsip().refresh();
            view.getTabelRiwayat().refresh();
        }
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
