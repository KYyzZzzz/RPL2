package com.klinikpro.controller;

import com.klinikpro.model.Janji;
import com.klinikpro.model.Obat;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.service.PemeriksaanService;
import com.klinikpro.service.PemeriksaanService.ItemResep;
import java.util.List;
import org.springframework.stereotype.Controller;

/** CONTROLLER: halaman klinik (admin) untuk memeriksa pasien. */
@Controller
public class AdminController {

    private final PemeriksaanService pemeriksaanService;

    public AdminController(PemeriksaanService pemeriksaanService) {
        this.pemeriksaanService = pemeriksaanService;
    }

    public List<Janji> antreanMenunggu() {
        return pemeriksaanService.antrean(Janji.DIJADWALKAN);
    }

    public List<Janji> sudahDiperiksa() {
        List<Janji> hasil = new java.util.ArrayList<>(pemeriksaanService.antrean(Janji.SELESAI));
        java.util.Collections.reverse(hasil);   // pemeriksaan terbaru di atas
        return hasil;
    }

    public List<Obat> daftarObat() {
        return pemeriksaanService.daftarObat();
    }

    public RekamMedis rekamMedis(Janji janji) {
        return pemeriksaanService.rekamMedis(janji).orElse(null);
    }

    public List<Resep> resep(RekamMedis rm) {
        return rm == null ? List.of() : pemeriksaanService.resep(rm);
    }

    public void simpanPemeriksaan(Janji janji, String keluhan, String diagnosis, String tindakan, String catatan,
            List<ItemResep> resep) throws ValidasiException {
        if (janji == null) throw new ValidasiException("Pilih pasien dari daftar antrean.");
        if (diagnosis == null || diagnosis.isBlank()) throw new ValidasiException("Diagnosis wajib diisi.");
        try {
            pemeriksaanService.simpanPemeriksaan(janji, kosongJadiNull(keluhan), diagnosis.trim(),
                    kosongJadiNull(tindakan), kosongJadiNull(catatan), resep);
        } catch (IllegalArgumentException ex) {
            throw new ValidasiException(ex.getMessage());
        }
    }

    private static String kosongJadiNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
