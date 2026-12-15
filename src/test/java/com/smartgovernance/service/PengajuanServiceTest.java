package com.smartgovernance.service;

import com.smartgovernance.model.PengajuanSurat;
import com.smartgovernance.model.SuratAktifKuliah;
import com.smartgovernance.model.SuratPengantarMagang;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pengujian aturan bisnis pengajuan surat dengan pola Arrange-Act-Assert. */
class PengajuanServiceTest {

    private PengajuanService service;

    @BeforeEach
    void setUp() {
        service = new PengajuanService();
    }

    @Test
    void buatPengajuanAktifKuliahDenganDataValid() {
        // Arrange
        String nama = "Brilian Muhammad Haddid";

        // Act
        PengajuanSurat hasil = service.buatPengajuan(
                nama, "2517052051", PengajuanService.JENIS_AKTIF_KULIAH,
                "Keperluan administrasi", "5"
        );

        // Assert
        assertInstanceOf(SuratAktifKuliah.class, hasil);
        assertEquals("SURAT-001", hasil.getNomorPengajuan());
        assertEquals(nama, hasil.getNamaMahasiswa());
        assertEquals("Menunggu Verifikasi", hasil.getStatus());
        assertEquals(5, ((SuratAktifKuliah) hasil).getSemester());
    }

    @Test
    void buatPengajuanMagangDenganDataValid() {
        PengajuanSurat hasil = service.buatPengajuan(
                "Budi", "2517052001", PengajuanService.JENIS_PENGANTAR_MAGANG,
                "Pengajuan magang", "PT Contoh"
        );

        assertInstanceOf(SuratPengantarMagang.class, hasil);
        assertEquals("PT Contoh", ((SuratPengantarMagang) hasil).getNamaInstansi());
    }

    @Test
    void semesterBatasMinimumDanMaksimumDiterima() {
        PengajuanSurat semesterSatu = service.buatPengajuan(
                "Ani", "2517052002", PengajuanService.JENIS_AKTIF_KULIAH,
                "Administrasi", "1"
        );
        PengajuanSurat semesterEmpatBelas = service.buatPengajuan(
                "Citra", "2517052003", PengajuanService.JENIS_AKTIF_KULIAH,
                "Administrasi", "14"
        );

        assertEquals(1, ((SuratAktifKuliah) semesterSatu).getSemester());
        assertEquals(14, ((SuratAktifKuliah) semesterEmpatBelas).getSemester());
    }

    @Test
    void semesterDiLuarRentangDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.buatPengajuan(
                "Ani", "2517052002", PengajuanService.JENIS_AKTIF_KULIAH,
                "Administrasi", "15"
        ));
    }

    @Test
    void npmYangBukanAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.buatPengajuan(
                "Ani", "25A170", PengajuanService.JENIS_PENGANTAR_MAGANG,
                "Magang", "PT Contoh"
        ));
    }

    @Test
    void editMempertahankanNomorDanStatusPengajuan() {
        PengajuanSurat awal = service.buatPengajuan(
                "Ani", "2517052002", PengajuanService.JENIS_AKTIF_KULIAH,
                "Administrasi", "4"
        );
        service.perbaruiStatus(awal, PengajuanService.STATUS_DIPROSES);

        PengajuanSurat hasil = service.perbaruiPengajuan(
                awal, "Ani Putri", "2517052002",
                PengajuanService.JENIS_PENGANTAR_MAGANG,
                "Pengajuan magang", "PT Contoh"
        );

        assertEquals(awal.getNomorPengajuan(), hasil.getNomorPengajuan());
        assertEquals(PengajuanService.STATUS_DIPROSES, hasil.getStatus());
        assertEquals("Ani Putri", hasil.getNamaMahasiswa());
        assertInstanceOf(SuratPengantarMagang.class, hasil);
    }

    @Test
    void statusYangTidakTersediaDitolak() {
        PengajuanSurat data = service.buatPengajuan(
                "Ani", "2517052002", PengajuanService.JENIS_PENGANTAR_MAGANG,
                "Magang", "PT Contoh"
        );

        assertThrows(IllegalArgumentException.class,
                () -> service.perbaruiStatus(data, "Selesai"));
    }

    @Test
    void fieldWajibYangKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.buatPengajuan(
                "   ", "2517052002", PengajuanService.JENIS_PENGANTAR_MAGANG,
                "Magang", "PT Contoh"
        ));
    }
    @Test
    void templateSuratAktifKuliahMemuatIdentitasDanSemester() {
        PengajuanSurat surat = service.buatPengajuan(
                "Ani", "2517052002", PengajuanService.JENIS_AKTIF_KULIAH,
                "Beasiswa", "6"
        );
        String isi = surat.buatIsiSurat();
        assertTrue(isi.contains("SURAT KETERANGAN AKTIF KULIAH"));
        assertTrue(isi.contains("Ani"));
        assertTrue(isi.contains("Semester: 6"));
    }

    @Test
    void templateSuratMagangMemuatInstansiTujuan() {
        PengajuanSurat surat = service.buatPengajuan(
                "Budi", "2517052001", PengajuanService.JENIS_PENGANTAR_MAGANG,
                "Praktik kerja", "PT Contoh"
        );
        assertTrue(surat.buatIsiSurat().contains("PT Contoh"));
        assertEquals(surat.buatIsiSurat(),
                ((com.smartgovernance.model.DapatDicetak) surat).ekspor());
    }

}
