package com.smartgovernance.view;

import com.smartgovernance.model.PengajuanSurat;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Menyusun komponen antarmuka Smart Governance tanpa menjalankan aturan bisnis.
 * Semua aksi pengguna dihubungkan oleh PengajuanController.
 */
public class MainView {

    private final BorderPane root;
    private final TextField namaField;
    private final TextField npmField;
    private final TextField detailField;
    private final TextField pencarianField;
    private final TextArea keperluanArea;
    private final ComboBox<String> jenisSuratCombo;
    private final ComboBox<String> statusCombo;
    private final TableView<PengajuanSurat> tabelPengajuan;
    private final Button ajukanButton;
    private final Button resetButton;
    private final Button perbaruiStatusButton;
    private final Button editButton;
    private final Button hapusButton;
    private final Label totalValue;
    private final Label menungguValue;
    private final Label disetujuiValue;
    private final Label detailLabel;

    /**
     * Membuat seluruh komponen tampilan dan tata letaknya.
     */
    public MainView() {
        root = new BorderPane();
        root.setPadding(new Insets(15));

        namaField = new TextField();
        namaField.setPromptText("Nama mahasiswa");

        npmField = new TextField();
        npmField.setPromptText("NPM");

        detailField = new TextField();
        keperluanArea = new TextArea();
        keperluanArea.setPromptText("Keperluan pengajuan");
        keperluanArea.setWrapText(true);
        keperluanArea.setPrefRowCount(3);
        keperluanArea.setMaxHeight(90);

        jenisSuratCombo = new ComboBox<>(FXCollections.observableArrayList(
                PengajuanSurat.JENIS_AKTIF_KULIAH,
                PengajuanSurat.JENIS_PENGANTAR_MAGANG
        ));
        jenisSuratCombo.setMaxWidth(Double.MAX_VALUE);
        jenisSuratCombo.setValue(PengajuanSurat.JENIS_AKTIF_KULIAH);

        statusCombo = new ComboBox<>(FXCollections.observableArrayList(
                PengajuanSurat.STATUS_MENUNGGU,
                PengajuanSurat.STATUS_DIPROSES,
                PengajuanSurat.STATUS_DISETUJUI,
                PengajuanSurat.STATUS_DITOLAK
        ));
        statusCombo.setPromptText("Pilih status");

        pencarianField = new TextField();
        pencarianField.setPromptText("Cari nomor pengajuan, nama, atau NPM");
        pencarianField.getStyleClass().add("search-field");

        tabelPengajuan = new TableView<>();
        ajukanButton = new Button("Kirim Pengajuan");
        resetButton = new Button("Reset");
        perbaruiStatusButton = new Button("Perbarui Status");
        editButton = new Button("Edit Data");
        hapusButton = new Button("Hapus Pengajuan");

        totalValue = new Label("0");
        menungguValue = new Label("0");
        disetujuiValue = new Label("0");
        detailLabel = new Label("Semester");

        root.setTop(buatHeader());
        VBox halaman = new VBox(15, buatRingkasan(), buatAreaUtama());
        root.setCenter(halaman);
        BorderPane.setMargin(halaman, new Insets(15, 0, 0, 0));

        aturKolomTabel();
        perbaruiInputTambahan();
    }

    private HBox buatHeader() {
        Label judul = new Label("Smart Governance");
        judul.getStyleClass().add("app-title");

        Label deskripsi = new Label(
                "Sistem Pengajuan dan Pelacakan Surat Mahasiswa"
        );
        deskripsi.getStyleClass().add("app-subtitle");

        VBox header = new VBox(5, judul, deskripsi);
        HBox hasil = new HBox(header);
        hasil.setAlignment(Pos.CENTER_LEFT);
        return hasil;
    }

    private HBox buatRingkasan() {
        VBox total = buatKartuRingkasan("Total Pengajuan", totalValue);
        VBox menunggu = buatKartuRingkasan("Menunggu Verifikasi", menungguValue);
        VBox disetujui = buatKartuRingkasan("Disetujui", disetujuiValue);
        return new HBox(15, total, menunggu, disetujui);
    }

    private VBox buatKartuRingkasan(String judul, Label nilai) {
        Label label = new Label(judul);
        label.getStyleClass().add("stat-label");
        nilai.getStyleClass().add("stat-value");

        VBox kartu = new VBox(5, label, nilai);
        kartu.getStyleClass().add("stat-card");
        HBox.setHgrow(kartu, Priority.ALWAYS);
        return kartu;
    }

    private HBox buatAreaUtama() {
        VBox form = buatKartuForm();
        VBox tabel = buatKartuTabel();

        HBox area = new HBox(15, form, tabel);
        area.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(tabel, Priority.ALWAYS);
        return area;
    }

    private VBox buatKartuForm() {
        Label judul = new Label("Form Pengajuan Surat");
        judul.getStyleClass().add("section-title");

        detailLabel.getStyleClass().add("field-label");
        VBox detailInput = new VBox(5, detailLabel, detailField);
        VBox form = new VBox(10,
                buatInput("Nama Mahasiswa", namaField),
                buatInput("NPM", npmField),
                buatInput("Jenis Surat", jenisSuratCombo),
                detailInput,
                buatInput("Keperluan", keperluanArea)
        );

        ajukanButton.setMaxWidth(Double.MAX_VALUE);
        resetButton.setMaxWidth(Double.MAX_VALUE);
        HBox tombol = new HBox(10, ajukanButton, resetButton);
        HBox.setHgrow(ajukanButton, Priority.ALWAYS);
        HBox.setHgrow(resetButton, Priority.ALWAYS);

        VBox kartu = new VBox(12, judul, form, tombol);
        kartu.getStyleClass().add("content-card");
        kartu.setPrefWidth(300);
        kartu.setMinWidth(280);
        return kartu;
    }

    private VBox buatInput(String judul, Region input) {
        Label label = new Label(judul);
        label.getStyleClass().add("field-label");
        input.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, label, input);
    }

    private VBox buatKartuTabel() {
        Label judul = new Label("Pelacakan Pengajuan");
        judul.getStyleClass().add("section-title");

        tabelPengajuan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelPengajuan.setPlaceholder(new Label("Belum ada pengajuan."));
        tabelPengajuan.setPrefHeight(430);

        HBox kontrolStatus = new HBox(8,
                new Label("Status:"), statusCombo,
                perbaruiStatusButton, editButton, hapusButton
        );
        kontrolStatus.setAlignment(Pos.CENTER_LEFT);
        kontrolStatus.getStyleClass().add("status-controls");

        VBox kartu = new VBox(12, judul, pencarianField, tabelPengajuan, kontrolStatus);
        kartu.getStyleClass().add("content-card");
        VBox.setVgrow(tabelPengajuan, Priority.ALWAYS);
        return kartu;
    }

    private void aturKolomTabel() {
        TableColumn<PengajuanSurat, String> nomorCol = new TableColumn<>("Nomor");
        nomorCol.setCellValueFactory(new PropertyValueFactory<>("nomorPengajuan"));

        TableColumn<PengajuanSurat, String> namaCol = new TableColumn<>("Nama");
        namaCol.setCellValueFactory(new PropertyValueFactory<>("namaMahasiswa"));

        TableColumn<PengajuanSurat, String> npmCol = new TableColumn<>("NPM");
        npmCol.setCellValueFactory(new PropertyValueFactory<>("npm"));

        TableColumn<PengajuanSurat, String> jenisCol = new TableColumn<>("Jenis Surat");
        jenisCol.setCellValueFactory(new PropertyValueFactory<>("jenisSurat"));

        TableColumn<PengajuanSurat, String> detailCol = new TableColumn<>("Detail");
        detailCol.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(cellData.getValue().getDetailTambahan())
        );

        TableColumn<PengajuanSurat, String> keperluanCol = new TableColumn<>("Keperluan");
        keperluanCol.setCellValueFactory(new PropertyValueFactory<>("keperluan"));

        TableColumn<PengajuanSurat, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        tabelPengajuan.getColumns().setAll(
                nomorCol, namaCol, npmCol, jenisCol, detailCol, keperluanCol, statusCol
        );
    }

    /**
     * Mengubah label dan placeholder detail sesuai jenis surat yang dipilih.
     */
    public void perbaruiInputTambahan() {
        if (PengajuanSurat.JENIS_AKTIF_KULIAH.equals(jenisSuratCombo.getValue())) {
            detailLabel.setText("Semester");
            detailField.setPromptText("Masukkan semester (1-14)");
        } else {
            detailLabel.setText("Nama Instansi Tujuan");
            detailField.setPromptText("Nama instansi");
        }
        detailField.clear();
    }

    /**
     * Mengisi form dengan data pengajuan yang akan diedit.
     *
     * @param data pengajuan yang dipilih
     */
    public void isiForm(PengajuanSurat data) {
        namaField.setText(data.getNamaMahasiswa());
        npmField.setText(data.getNpm());
        jenisSuratCombo.setValue(data.getJenisSurat());
        perbaruiInputTambahan();
        detailField.setText(data.getNilaiDetail());
        keperluanArea.setText(data.getKeperluan());
    }

    /**
     * Mengosongkan form dan mengembalikannya ke jenis surat default.
     */
    public void kosongkanForm() {
        namaField.clear();
        npmField.clear();
        detailField.clear();
        keperluanArea.clear();
        jenisSuratCombo.setValue(PengajuanSurat.JENIS_AKTIF_KULIAH);
        perbaruiInputTambahan();
    }

    /**
     * Mengubah tulisan tombol sesuai kondisi tambah atau edit.
     *
     * @param sedangEdit true saat form sedang mengedit data
     */
    public void aturModeEdit(boolean sedangEdit) {
        ajukanButton.setText(sedangEdit ? "Simpan Perubahan" : "Kirim Pengajuan");
        resetButton.setText(sedangEdit ? "Batal Edit" : "Reset");
    }

    /**
     * Memperbarui nilai ringkasan dashboard.
     *
     * @param total jumlah seluruh pengajuan
     * @param menunggu jumlah pengajuan yang menunggu verifikasi
     * @param disetujui jumlah pengajuan yang disetujui
     */
    public void perbaruiRingkasan(int total, long menunggu, long disetujui) {
        totalValue.setText(String.valueOf(total));
        menungguValue.setText(String.valueOf(menunggu));
        disetujuiValue.setText(String.valueOf(disetujui));
    }

    /**
     * Menampilkan kotak pesan kepada pengguna.
     *
     * @param tipe jenis alert JavaFX
     * @param judul judul jendela pesan
     * @param header teks header pesan
     * @param pesan isi pesan
     */
    public void tampilkanPesan(Alert.AlertType tipe, String judul,
            String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        if (root.getScene() != null) {
            alert.initOwner(root.getScene().getWindow());
        }
        alert.showAndWait();
    }

    /**
     * Meminta konfirmasi sebelum data pengajuan dihapus.
     *
     * @param nomorPengajuan nomor pengajuan yang akan dihapus
     * @return true jika pengguna memilih OK
     */
    public boolean konfirmasiHapus(String nomorPengajuan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Hapus Pengajuan");
        alert.setHeaderText("Yakin ingin menghapus pengajuan ini?");
        alert.setContentText("Nomor pengajuan: " + nomorPengajuan);
        if (root.getScene() != null) {
            alert.initOwner(root.getScene().getWindow());
        }
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /** Mengambil root layout untuk ditampilkan di Scene.
     * @return root layout JavaFX
     */
    public Parent getRoot() {
        return root;
    }

    /** Mengambil field nama mahasiswa.
     * @return field nama mahasiswa
     */
    public TextField getNamaField() { return namaField; }
    /** Mengambil field NPM mahasiswa.
     * @return field NPM mahasiswa
     */
    public TextField getNpmField() { return npmField; }
    /** Mengambil field detail surat.
     * @return field detail surat
     */
    public TextField getDetailField() { return detailField; }
    /** Mengambil field pencarian tabel.
     * @return field pencarian tabel
     */
    public TextField getPencarianField() { return pencarianField; }
    /** Mengambil area teks keperluan.
     * @return area teks keperluan
     */
    public TextArea getKeperluanArea() { return keperluanArea; }
    /** Mengambil pilihan jenis surat.
     * @return pilihan jenis surat
     */
    public ComboBox<String> getJenisSuratCombo() { return jenisSuratCombo; }
    /** Mengambil pilihan status pengajuan.
     * @return pilihan status pengajuan
     */
    public ComboBox<String> getStatusCombo() { return statusCombo; }
    /** Mengambil tabel daftar pengajuan.
     * @return tabel pengajuan
     */
    public TableView<PengajuanSurat> getTabelPengajuan() { return tabelPengajuan; }
    /** Mengambil tombol kirim atau simpan perubahan.
     * @return tombol pengajuan
     */
    public Button getAjukanButton() { return ajukanButton; }
    /** Mengambil tombol reset atau batal edit.
     * @return tombol reset
     */
    public Button getResetButton() { return resetButton; }
    /** Mengambil tombol untuk memperbarui status.
     * @return tombol status
     */
    public Button getPerbaruiStatusButton() { return perbaruiStatusButton; }
    /** Mengambil tombol edit data.
     * @return tombol edit
     */
    public Button getEditButton() { return editButton; }
    /** Mengambil tombol hapus data.
     * @return tombol hapus
     */
    public Button getHapusButton() { return hapusButton; }
}
