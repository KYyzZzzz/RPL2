package com.klinikpro.controller;

import com.klinikpro.model.Obat;
import com.klinikpro.model.Pembayaran;
import com.klinikpro.model.Pengguna;
import com.klinikpro.model.PesananObat;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.service.ObatService;
import com.klinikpro.service.ObatService.ItemKeranjang;
import java.util.List;
import org.springframework.stereotype.Controller;

/** CONTROLLER: halaman Rekam Medis serta Obat & Resep milik pasien. */
@Controller
public class ObatController {

    private final ObatService obatService;

    public ObatController(ObatService obatService) {
        this.obatService = obatService;
    }

    public List<Obat> katalog() {
        return obatService.katalog();
    }

    /** Rekam medis pasien yang sedang login, terbaru di atas. */
    public List<RekamMedis> rekamMedisSaya() {
        Pengguna p = Sesi.pengguna();
        return p == null ? List.of() : obatService.rekamMedisPasien(p);
    }

    public List<Resep> resep(RekamMedis rm) {
        return rm == null ? List.of() : obatService.resep(rm);
    }

    /** Pemeriksaan terbaru yang punya resep (untuk banner resep aktif dan pengingat obat). */
    public RekamMedis resepTerbaru() {
        for (RekamMedis rm : rekamMedisSaya()) {
            if (!obatService.resep(rm).isEmpty()) return rm;
        }
        return null;
    }

    public List<PesananObat> isiPesanan(Pembayaran tagihan) {
        return obatService.isiPesanan(tagihan);
    }

    public Pembayaran pesan(List<ItemKeranjang> keranjang) throws ValidasiException {
        Pengguna p = Sesi.pengguna();
        if (p == null) throw new ValidasiException("Silakan login terlebih dahulu.");
        try {
            return obatService.pesan(p, keranjang);
        } catch (IllegalArgumentException ex) {
            throw new ValidasiException(ex.getMessage());
        }
    }
}
