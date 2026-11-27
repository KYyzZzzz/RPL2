package com.klinikpro.controller;

import com.klinikpro.model.Artikel;
import com.klinikpro.repository.ArtikelRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Controller;

/** CONTROLLER: halaman Artikel Kesehatan. */
@Controller
public class ArtikelController {

    private final ArtikelRepository artikelRepository;

    public ArtikelController(ArtikelRepository artikelRepository) {
        this.artikelRepository = artikelRepository;
    }

    public List<Artikel> semua() {
        return artikelRepository.findAllByOrderByUnggulanDescTanggalDesc();
    }

    /** Daftar kategori yang ada, sesuai urutan artikel. */
    public List<String> daftarKategori(List<Artikel> artikel) {
        Set<String> k = new LinkedHashSet<>();
        for (Artikel a : artikel) k.add(a.getKategori());
        return new ArrayList<>(k);
    }

    /** Saring artikel berdasarkan kata kunci (judul atau ringkasan) dan kategori. */
    public List<Artikel> saring(List<Artikel> artikel, String kataKunci, String kategori) {
        String kata = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<Artikel> hasil = new ArrayList<>();
        for (Artikel a : artikel) {
            boolean cocokKata = kata.isEmpty() || a.getJudul().toLowerCase().contains(kata)
                    || a.getRingkasan().toLowerCase().contains(kata);
            boolean cocokKategori = kategori == null || kategori.equals(a.getKategori());
            if (cocokKata && cocokKategori) hasil.add(a);
        }
        return hasil;
    }
}
