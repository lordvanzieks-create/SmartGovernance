package com.smartgovernance.view;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.model.RiwayatStatus;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;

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
    private final Label judulFormLabel;
    private final Button navFormButton;
    private final Button navTabelButton;
    private final Button navPreviewButton;
    private final Button navStatistikButton;
    private final Button navPanduanButton;
    private final Button navArsipButton;
    private final Button simpanSuratButton;
    private final TextField pencarianArsipField;
    private final ComboBox<String> filterArsipCombo;
    private final TableView<PengajuanSurat> tabelArsip;
    private final TableView<RiwayatStatus> tabelRiwayat;
    private final TextArea previewArea;
    private final VBox halamanForm;
    private final VBox halamanTabel;
    private final VBox halamanPreview;
    private final VBox halamanStatistik;
    private final VBox halamanPanduan;
    private final VBox halamanArsip;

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
        judulFormLabel = new Label("Form Pengajuan Surat");

        navFormButton = new Button("Form Pengajuan");
        navTabelButton = new Button("Pelacakan");
        navPreviewButton = new Button("Preview Surat");
        navStatistikButton = new Button("Statistik");
        navPanduanButton = new Button("Panduan");
        navArsipButton = new Button("Riwayat & Arsip");
        pencarianArsipField = new TextField();
        pencarianArsipField.setPromptText("Cari nomor, nama, atau NPM pada arsip");
        pencarianArsipField.getStyleClass().add("search-field");
        filterArsipCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Semua", PengajuanSurat.STATUS_DISETUJUI, PengajuanSurat.STATUS_DITOLAK));
        filterArsipCombo.setValue("Semua");
        tabelArsip = new TableView<>();
        tabelRiwayat = new TableView<>();
        simpanSuratButton = new Button("Simpan ke .txt");
        previewArea = new TextArea();
        previewArea.setEditable(false);
        previewArea.setWrapText(true);
        previewArea.setPrefRowCount(20);

        halamanForm = buatHalamanForm();
        halamanTabel = buatHalamanTabel();
        halamanPreview = buatHalamanPreview();
        halamanStatistik = buatHalamanStatistik();
        halamanPanduan = buatHalamanPanduan();
        halamanArsip = buatHalamanArsip();
        StackPane areaHalaman = new StackPane(
                halamanForm, halamanTabel, halamanPreview, halamanStatistik,
                halamanPanduan, halamanArsip
        );

        root.setTop(buatHeader());
        root.setCenter(areaHalaman);
        BorderPane.setMargin(areaHalaman, new Insets(15, 0, 0, 0));

        aturKolomTabel();
        perbaruiInputTambahan();
        tampilkanHalamanForm();
    }

    private HBox buatHeader() {
        Label judul = new Label("Smart Governance");
        judul.getStyleClass().add("app-title");

        Label deskripsi = new Label(
                "Sistem Pengajuan dan Pelacakan Surat Mahasiswa"
        );
        deskripsi.getStyleClass().add("app-subtitle");

        VBox header = new VBox(5, judul, deskripsi);

        Button[] tombolNavigasi = {navFormButton, navTabelButton,
            navPreviewButton, navStatistikButton, navPanduanButton, navArsipButton};
        for (Button tombol : tombolNavigasi) {
            tombol.getStyleClass().add("nav-button");
        }
        HBox navigasi = new HBox(6, navFormButton, navTabelButton,
                navPreviewButton, navStatistikButton, navPanduanButton, navArsipButton);
        navigasi.setAlignment(Pos.CENTER_RIGHT);

        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);

        HBox hasil = new HBox(12, header, pengisi, navigasi);
        hasil.setAlignment(Pos.CENTER_LEFT);
        return hasil;
    }

    /**
     * Halaman 1: form untuk menambah atau mengedit pengajuan surat.
     */
    private VBox buatHalamanForm() {
        VBox kartu = buatKartuForm();
        VBox halaman = new VBox(kartu);
        halaman.setAlignment(Pos.TOP_CENTER);
        return halaman;
    }

    /**
     * Halaman 2: ringkasan, pencarian, dan tabel pelacakan pengajuan.
     */
    private VBox buatHalamanTabel() {
        VBox kartuTabel = buatKartuTabel();
        VBox halaman = new VBox(15, buatRingkasan(), kartuTabel);
        VBox.setVgrow(kartuTabel, Priority.ALWAYS);
        return halaman;
    }

    /** Halaman 3: pratinjau isi surat yang dipilih dari tabel pelacakan. */
    private VBox buatHalamanPreview() {
        Label judul = new Label("Preview dan Cetak Surat");
        judul.getStyleClass().add("section-title");
        simpanSuratButton.setDisable(true);
        VBox kartu = new VBox(12, judul, previewArea, simpanSuratButton);
        kartu.getStyleClass().add("content-card");
        VBox.setVgrow(previewArea, Priority.ALWAYS);
        return new VBox(kartu);
    }

    /** Halaman 4: visualisasi jumlah pengajuan menurut jenis dan status. */
    private VBox buatHalamanStatistik() {
        Label judul = new Label("Dashboard Statistik");
        judul.getStyleClass().add("section-title");

        PieChart pie = new PieChart();
        pie.setTitle("Jumlah Pengajuan per Jenis Surat");
        pie.setPrefHeight(350);
        pie.setId("statistik-jenis");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Status Pengajuan");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Jumlah");
        BarChart<String, Number> bar = new BarChart<>(xAxis, yAxis);
        bar.setTitle("Jumlah Pengajuan per Status");
        bar.setPrefHeight(350);
        bar.setId("statistik-status");

        VBox kartu = new VBox(12, judul, pie, bar);
        kartu.getStyleClass().add("content-card");
        kartu.setUserData(new Object[]{pie, bar});
        return new VBox(kartu);
    }

    /** Halaman 5: panduan pengisian dan persyaratan sesuai form yang tersedia. */
    private VBox buatHalamanPanduan() {
        Label judul = new Label("Panduan & Persyaratan Pengajuan");
        judul.getStyleClass().add("section-title");
        Label pengantar = new Label(
                "Gunakan panduan ini untuk menyiapkan informasi sebelum mengirim pengajuan surat. "
                + "Isian di bawah mengikuti kolom dan validasi yang tersedia pada aplikasi."
        );
        pengantar.setWrapText(true);
        pengantar.getStyleClass().add("guide-intro");

        VBox aktif = buatKartuPanduan("Surat Keterangan Aktif Kuliah",
                "Data yang perlu disiapkan:",
                "• Nama mahasiswa sesuai identitas akademik\n"
                + "• NPM berupa angka\n"
                + "• Semester aktif (rentang 1–14)\n"
                + "• Keperluan pengajuan surat");
        VBox magang = buatKartuPanduan("Surat Pengantar Magang",
                "Data yang perlu disiapkan:",
                "• Nama mahasiswa sesuai identitas akademik\n"
                + "• NPM berupa angka\n"
                + "• Nama instansi tujuan magang\n"
                + "• Keperluan pengajuan surat");
        HBox pilihanSurat = new HBox(14, aktif, magang);
        HBox.setHgrow(aktif, Priority.ALWAYS);
        HBox.setHgrow(magang, Priority.ALWAYS);

        VBox langkah = buatKartuPanduan("Tahapan Pengajuan",
                "Ikuti tahapan berikut:",
                "1. Buka halaman Form Pengajuan.\n"
                + "2. Pilih jenis surat yang dibutuhkan.\n"
                + "3. Lengkapi seluruh kolom, lalu tekan Kirim Pengajuan.\n"
                + "4. Simpan nomor pengajuan yang ditampilkan aplikasi.\n"
                + "5. Buka halaman Pelacakan untuk melihat dan memperbarui status pengajuan.");

        VBox status = buatKartuPanduan("Arti Status Pengajuan",
                "Status yang digunakan pada aplikasi:",
                "• Menunggu Verifikasi — pengajuan baru tercatat dan menunggu pemeriksaan.\n"
                + "• Diproses — pengajuan sedang ditindaklanjuti.\n"
                + "• Disetujui — pengajuan telah disetujui dan masuk arsip selesai.\n"
                + "• Ditolak — pengajuan tidak disetujui dan masuk arsip selesai.");

        Label catatan = new Label(
                "Catatan: Panduan ini menjelaskan data yang diminta oleh aplikasi. "
                + "Ketentuan dokumen pendukung atau prosedur resmi tambahan tetap mengikuti "
                + "kebijakan program studi atau fakultas masing-masing."
        );
        catatan.setWrapText(true);
        catatan.getStyleClass().add("guide-note");

        VBox isi = new VBox(14, judul, pengantar, pilihanSurat, langkah, status, catatan);
        isi.setPadding(new Insets(2));
        ScrollPane scroll = new ScrollPane(isi);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("guide-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return new VBox(scroll);
    }

    private VBox buatKartuPanduan(String judulTeks, String subjudulTeks, String isiTeks) {
        Label judul = new Label(judulTeks);
        judul.getStyleClass().add("guide-card-title");
        Label subjudul = new Label(subjudulTeks);
        subjudul.getStyleClass().add("guide-card-subtitle");
        Label isi = new Label(isiTeks);
        isi.setWrapText(true);
        isi.getStyleClass().add("guide-card-body");
        VBox kartu = new VBox(8, judul, subjudul, isi);
        kartu.getStyleClass().add("content-card");
        return kartu;
    }

    /** Halaman 6: arsip pengajuan selesai dan catatan perubahan status. */
    private VBox buatHalamanArsip() {
        Label judul = new Label("Riwayat & Arsip Pengajuan");
        judul.getStyleClass().add("section-title");
        Label keterangan = new Label(
                "Arsip menampilkan pengajuan berstatus Disetujui atau Ditolak. "
                + "Riwayat aktivitas mencatat pembuatan, perubahan data, dan perubahan status."
        );
        keterangan.setWrapText(true);

        tabelArsip.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelArsip.setPlaceholder(new Label("Belum ada pengajuan yang selesai."));
        tabelArsip.setPrefHeight(235);
        tabelArsip.setMinHeight(150);
        aturKolomArsip();

        tabelRiwayat.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelRiwayat.setPlaceholder(new Label("Belum ada aktivitas pengajuan."));
        tabelRiwayat.setPrefHeight(220);
        tabelRiwayat.setMinHeight(140);
        aturKolomRiwayat();

        HBox filter = new HBox(8, new Label("Filter status:"), filterArsipCombo,
                pencarianArsipField);
        filter.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(pencarianArsipField, Priority.ALWAYS);

        Label judulArsip = new Label("Arsip Pengajuan Selesai");
        judulArsip.getStyleClass().add("subsection-title");
        Label judulRiwayat = new Label("Riwayat Aktivitas");
        judulRiwayat.getStyleClass().add("subsection-title");

        VBox kartu = new VBox(9, judul, keterangan, filter, judulArsip,
                tabelArsip, judulRiwayat, tabelRiwayat);
        kartu.getStyleClass().add("content-card");
        VBox.setVgrow(tabelArsip, Priority.ALWAYS);
        VBox.setVgrow(tabelRiwayat, Priority.ALWAYS);
        return new VBox(kartu);
    }

    private void aturKolomArsip() {
        TableColumn<PengajuanSurat, String> nomor = new TableColumn<>("Nomor");
        nomor.setCellValueFactory(new PropertyValueFactory<>("nomorPengajuan"));
        TableColumn<PengajuanSurat, String> nama = new TableColumn<>("Nama Mahasiswa");
        nama.setCellValueFactory(new PropertyValueFactory<>("namaMahasiswa"));
        TableColumn<PengajuanSurat, String> jenis = new TableColumn<>("Jenis Surat");
        jenis.setCellValueFactory(new PropertyValueFactory<>("jenisSurat"));
        TableColumn<PengajuanSurat, String> tanggal = new TableColumn<>("Tanggal Pengajuan");
        tanggal.setCellValueFactory(new PropertyValueFactory<>("tanggalPengajuanText"));
        TableColumn<PengajuanSurat, String> status = new TableColumn<>("Status Akhir");
        status.setCellValueFactory(new PropertyValueFactory<>("status"));
        tabelArsip.getColumns().setAll(nomor, nama, jenis, tanggal, status);
    }

    private void aturKolomRiwayat() {
        TableColumn<RiwayatStatus, String> waktu = new TableColumn<>("Waktu");
        waktu.setCellValueFactory(new PropertyValueFactory<>("waktuText"));
        TableColumn<RiwayatStatus, String> nomor = new TableColumn<>("Nomor");
        nomor.setCellValueFactory(new PropertyValueFactory<>("nomorPengajuan"));
        TableColumn<RiwayatStatus, String> nama = new TableColumn<>("Nama");
        nama.setCellValueFactory(new PropertyValueFactory<>("namaMahasiswa"));
        TableColumn<RiwayatStatus, String> sebelumnya = new TableColumn<>("Status Sebelumnya");
        sebelumnya.setCellValueFactory(new PropertyValueFactory<>("statusSebelumnya"));
        TableColumn<RiwayatStatus, String> terbaru = new TableColumn<>("Status Baru");
        terbaru.setCellValueFactory(new PropertyValueFactory<>("statusBaru"));
        TableColumn<RiwayatStatus, String> keterangan = new TableColumn<>("Aktivitas");
        keterangan.setCellValueFactory(new PropertyValueFactory<>("keterangan"));
        tabelRiwayat.getColumns().setAll(waktu, nomor, nama, sebelumnya, terbaru, keterangan);
    }

    /** Memperbarui grafik statistik berdasarkan data terbaru. */
    public void perbaruiStatistik(java.util.List<PengajuanSurat> data) {
        VBox kartu = (VBox) halamanStatistik.getChildren().get(0);
        Object[] grafik = (Object[]) kartu.getUserData();
        PieChart pie = (PieChart) grafik[0];
        @SuppressWarnings("unchecked")
        BarChart<String, Number> bar = (BarChart<String, Number>) grafik[1];
        long aktif = data.stream().filter(d -> PengajuanSurat.JENIS_AKTIF_KULIAH.equals(d.getJenisSurat())).count();
        long magang = data.stream().filter(d -> PengajuanSurat.JENIS_PENGANTAR_MAGANG.equals(d.getJenisSurat())).count();
        pie.setData(FXCollections.observableArrayList(
                new PieChart.Data("Aktif Kuliah", aktif),
                new PieChart.Data("Pengantar Magang", magang)
        ));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Pengajuan");
        for (String status : java.util.List.of(PengajuanSurat.STATUS_MENUNGGU,
                PengajuanSurat.STATUS_DIPROSES, PengajuanSurat.STATUS_DISETUJUI,
                PengajuanSurat.STATUS_DITOLAK)) {
            long jumlah = data.stream().filter(d -> status.equals(d.getStatus())).count();
            series.getData().add(new XYChart.Data<>(status, jumlah));
        }
        bar.getData().setAll(series);
    }

    /** Menampilkan hasil template surat dan mengaktifkan ekspor. */
    public void tampilkanPreview(String isiSurat) {
        previewArea.setText(isiSurat == null ? "" : isiSurat);
        simpanSuratButton.setDisable(isiSurat == null || isiSurat.isBlank());
    }

    /** Membuka dialog penyimpanan isi surat sebagai berkas teks. */
    public void simpanPreview() {
        if (previewArea.getText().isBlank()) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Surat");
        chooser.setInitialFileName("surat-pengajuan.txt");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text File (*.txt)", "*.txt"));
        File file = chooser.showSaveDialog(root.getScene() == null
                ? null : root.getScene().getWindow());
        if (file == null) return;
        try {
            Files.writeString(file.toPath(), previewArea.getText());
            tampilkanPesan(Alert.AlertType.INFORMATION, "Berhasil",
                    "Surat berhasil disimpan.", file.getAbsolutePath());
        } catch (IOException ex) {
            tampilkanPesan(Alert.AlertType.ERROR, "Gagal Menyimpan",
                    "Surat tidak dapat disimpan.", ex.getMessage());
        }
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

    private VBox buatKartuForm() {
        judulFormLabel.getStyleClass().add("section-title");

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

        VBox kartu = new VBox(12, judulFormLabel, form, tombol);
        kartu.getStyleClass().add("content-card");
        kartu.setPrefWidth(520);
        kartu.setMaxWidth(560);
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
        judulFormLabel.setText(sedangEdit
                ? "Edit Pengajuan Surat" : "Form Pengajuan Surat");
        ajukanButton.setText(sedangEdit ? "Simpan Perubahan" : "Kirim Pengajuan");
        resetButton.setText(sedangEdit ? "Batal Edit" : "Reset");
    }

    /**
     * Menampilkan halaman 1 (form pengajuan).
     */
    public void tampilkanHalamanForm() { aturHalamanAktif(0); }
    public void tampilkanHalamanTabel() { aturHalamanAktif(1); }
    public void tampilkanHalamanPreview() { aturHalamanAktif(2); }
    public void tampilkanHalamanStatistik() { aturHalamanAktif(3); }
    public void tampilkanHalamanPanduan() { aturHalamanAktif(4); }
    public void tampilkanHalamanArsip() { aturHalamanAktif(5); }

    private void aturHalamanAktif(boolean form) { aturHalamanAktif(form ? 0 : 1); }

    private void aturHalamanAktif(int halaman) {
        VBox[] semua = {halamanForm, halamanTabel, halamanPreview,
                halamanStatistik, halamanPanduan, halamanArsip};
        for (int i = 0; i < semua.length; i++) {
            semua[i].setVisible(i == halaman);
            semua[i].setManaged(i == halaman);
        }
        tandaiNavigasi(navFormButton, halaman == 0);
        tandaiNavigasi(navTabelButton, halaman == 1);
        tandaiNavigasi(navPreviewButton, halaman == 2);
        tandaiNavigasi(navStatistikButton, halaman == 3);
        tandaiNavigasi(navPanduanButton, halaman == 4);
        tandaiNavigasi(navArsipButton, halaman == 5);
    }

    private void tandaiNavigasi(Button tombol, boolean aktif) {
        tombol.getStyleClass().remove("nav-active");
        if (aktif) {
            tombol.getStyleClass().add("nav-active");
        }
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

    public Button getNavPreviewButton() { return navPreviewButton; }
    public Button getNavStatistikButton() { return navStatistikButton; }
    public Button getNavPanduanButton() { return navPanduanButton; }
    public Button getNavArsipButton() { return navArsipButton; }
    public Button getSimpanSuratButton() { return simpanSuratButton; }
    public TextField getPencarianArsipField() { return pencarianArsipField; }
    public ComboBox<String> getFilterArsipCombo() { return filterArsipCombo; }
    public TableView<PengajuanSurat> getTabelArsip() { return tabelArsip; }
    public TableView<RiwayatStatus> getTabelRiwayat() { return tabelRiwayat; }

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
    /** Mengambil tombol navigasi ke halaman form.
     * @return tombol navigasi form
     */
    public Button getNavFormButton() { return navFormButton; }
    /** Mengambil tombol navigasi ke halaman pelacakan.
     * @return tombol navigasi tabel
     */
    public Button getNavTabelButton() { return navTabelButton; }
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
