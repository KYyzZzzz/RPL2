package com.klinikpro.view;

import com.klinikpro.model.Dokter;
import com.klinikpro.model.RekamMedis;

/** Cara halaman berpindah ke halaman lain tanpa harus saling mengenal. */
public interface Navigasi {

    void buka(Halaman halaman);

    /** Buka Cari Dokter dan langsung cari kata kunci tertentu. */
    void cariDokter(String kataKunci);

    /** Buka Janji Temu dengan dokter tertentu sudah terpilih di form. */
    void buatJanji(Dokter dokter);

    /** Buka Obat & Resep dengan obat dari resep sudah masuk keranjang. */
    void tebusResep(RekamMedis rekamMedis);

    void keluar();
}
