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

    public KumpulanController(AuthController auth, DokterController dokter, JanjiController janji,
            PembayaranController pembayaran) {
        this.auth = auth;
        this.dokter = dokter;
        this.janji = janji;
        this.pembayaran = pembayaran;
    }

    public AuthController auth() { return auth; }
    public DokterController dokter() { return dokter; }
    public JanjiController janji() { return janji; }
    public PembayaranController pembayaran() { return pembayaran; }
}
