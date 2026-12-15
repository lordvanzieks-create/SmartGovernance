package com.smartgovernance.service;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.model.RiwayatStatus;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class DataStoreTest {

    @TempDir
    Path folderSementara;

    @Test
    void dataPengajuanDanRiwayatTetapAdaSetelahDimuatUlang() throws Exception {
        PengajuanService service = new PengajuanService();
        PengajuanSurat surat = service.buatPengajuan(
                "Mahasiswa Uji", "123456", PengajuanSurat.JENIS_AKTIF_KULIAH,
                "Keperluan administrasi", "5");
        service.perbaruiStatus(surat, PengajuanSurat.STATUS_DISETUJUI);
        LocalDateTime waktuAktivitas = LocalDateTime.of(2026, 12, 14, 10, 30);
        RiwayatStatus aktivitas = new RiwayatStatus(surat.getNomorPengajuan(),
                surat.getNamaMahasiswa(), waktuAktivitas,
                PengajuanSurat.STATUS_MENUNGGU, PengajuanSurat.STATUS_DISETUJUI,
                "Status pengajuan diperbarui");

        DataStore store = new DataStore(folderSementara);
        store.simpan(List.of(surat), List.of(aktivitas));
        DataStore.DataSnapshot hasil = store.muat();

        assertEquals(1, hasil.pengajuan().size());
        assertEquals(1, hasil.riwayat().size());
        assertEquals(surat.getNomorPengajuan(), hasil.pengajuan().get(0).getNomorPengajuan());
        assertEquals(PengajuanSurat.STATUS_DISETUJUI, hasil.pengajuan().get(0).getStatus());
        assertEquals("5", hasil.pengajuan().get(0).getNilaiDetail());
        assertEquals(surat.getTanggalPengajuan(), hasil.pengajuan().get(0).getTanggalPengajuan());
        assertEquals(waktuAktivitas, hasil.riwayat().get(0).getWaktu());
    }

    @Test
    void nomorBerikutnyaTidakBertabrakanDenganDataYangDimuat() {
        PengajuanService service = new PengajuanService();
        PengajuanSurat dataLama = service.pulihkanPengajuan("SURAT-009", "Nama",
                "123456", PengajuanSurat.JENIS_PENGANTAR_MAGANG,
                "Magang", "PT Contoh", PengajuanSurat.STATUS_MENUNGGU,
                LocalDateTime.now());
        service.sinkronkanNomorBerikutnya(List.of(dataLama));

        PengajuanSurat berikutnya = service.buatPengajuan("Nama Baru", "654321",
                PengajuanSurat.JENIS_AKTIF_KULIAH, "Administrasi", "4");

        assertEquals("SURAT-010", berikutnya.getNomorPengajuan());
    }
}
