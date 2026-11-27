package com.klinikpro.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** MODEL: satu baris pembelian obat, dipetakan ke tabel "pesanan_obat". */
@Entity
@Table(name = "pesanan_obat")
public class PesananObat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "pengguna_id")
    private Pengguna pengguna;

    @ManyToOne
    @JoinColumn(name = "obat_id")
    private Obat obat;

    private Integer jumlah;

    /** Semua obat dalam satu kali pesan memakai waktu yang sama, jadi bisa dikelompokkan. */
    private LocalDateTime tanggal;

    protected PesananObat() {
    }

    public PesananObat(Pengguna pengguna, Obat obat, int jumlah, LocalDateTime tanggal) {
        this.pengguna = pengguna;
        this.obat = obat;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }

    public Integer getId() { return id; }
    public Pengguna getPengguna() { return pengguna; }
    public Obat getObat() { return obat; }
    public Integer getJumlah() { return jumlah; }
    public LocalDateTime getTanggal() { return tanggal; }
}
