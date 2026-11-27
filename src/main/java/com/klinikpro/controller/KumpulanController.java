package com.klinikpro.controller;

import org.springframework.stereotype.Component;

/**
 * Kumpulan semua controller yang dibuat Spring, supaya View cukup menerima
 * satu objek ini dan tidak perlu diubah setiap kali ada controller baru.
 */
@Component
public class KumpulanController {

    private final AuthController auth;
    private final DokterController dokter;
    private final JanjiController janji;
    private final PembayaranController pembayaran;
    private final AdminController admin;
    private final ObatController obat;
    private final ArtikelController artikel;

    public KumpulanController(AuthController auth, DokterController dokter, JanjiController janji,
            PembayaranController pembayaran, AdminController admin, ObatController obat,
            ArtikelController artikel) {
        this.auth = auth;
        this.dokter = dokter;
        this.janji = janji;
        this.pembayaran = pembayaran;
        this.admin = admin;
        this.obat = obat;
        this.artikel = artikel;
    }

    public AuthController auth() { return auth; }
    public DokterController dokter() { return dokter; }
    public JanjiController janji() { return janji; }
    public PembayaranController pembayaran() { return pembayaran; }
    public AdminController admin() { return admin; }
    public ObatController obat() { return obat; }
    public ArtikelController artikel() { return artikel; }
}
