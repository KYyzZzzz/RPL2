package com.klinikpro.controller;

import com.klinikpro.model.Pembayaran;
import com.klinikpro.model.Pengguna;
import com.klinikpro.service.PembayaranService;
import java.util.List;
import org.springframework.stereotype.Controller;

/** CONTROLLER: penghubung halaman Pembayaran dengan PembayaranService. */
@Controller
public class PembayaranController {

    private final PembayaranService pembayaranService;

    public PembayaranController(PembayaranService pembayaranService) {
        this.pembayaranService = pembayaranService;
    }

    public List<String> daftarBank() {
        return PembayaranService.BANK;
    }

    public List<String> daftarEWallet() {
        return PembayaranService.E_WALLET;
    }

    /** Semua tagihan pasien yang sedang login. */
    public List<Pembayaran> tagihanSaya() {
        Pengguna p = Sesi.pengguna();
        return p == null ? List.of() : pembayaranService.tagihanPasien(p);
    }

    /** Nomor Virtual Account (simulasi): 8808 + nomor HP pasien tanpa angka 0 di depan. */
    public String nomorVirtualAccount() {
        Pengguna p = Sesi.pengguna();
        String hp = p == null || p.getNoTelp() == null ? "" : p.getNoTelp().replaceAll("\\D", "").replaceFirst("^(62|0)", "");
        String va = "8808" + hp;
        return va.replaceAll("(.{4})(?=.)", "$1 ");
    }

    public void bayar(Pembayaran tagihan, String metode, String penyedia) throws ValidasiException {
        if (tagihan == null) throw new ValidasiException("Pilih tagihan yang akan dibayar.");
        if (metode == null) throw new ValidasiException("Pilih metode pembayaran.");
        try {
            pembayaranService.bayar(tagihan, metode, penyedia);
        } catch (IllegalArgumentException ex) {
            throw new ValidasiException(ex.getMessage());
        }
    }
}
