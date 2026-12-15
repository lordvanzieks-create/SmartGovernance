package com.smartgovernance.model;

/** Kontrak bagi model surat yang dapat diekspor menjadi dokumen teks. */
public interface DapatDicetak {
    /** Menghasilkan isi surat siap disimpan atau dicetak. */
    String ekspor();
}
