package com.klinikpro.model;

import jakarta.persistence.*;

/** MODEL: satu obat yang diresepkan dokter, dipetakan ke tabel "resep". */
@Entity
@Table(name = "resep")
public class Resep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "rekam_medis_id")
    private RekamMedis rekamMedis;

    @ManyToOne
    @JoinColumn(name = "obat_id")
    private Obat obat;

    private Integer jumlah;

    @Column(name = "aturan_pakai")
    private String aturanPakai;

    protected Resep() {
    }

    public Resep(RekamMedis rekamMedis, Obat obat, int jumlah, String aturanPakai) {
        this.rekamMedis = rekamMedis;
        this.obat = obat;
        this.jumlah = jumlah;
        this.aturanPakai = aturanPakai;
    }

    public Integer getId() { return id; }
    public RekamMedis getRekamMedis() { return rekamMedis; }
    public Obat getObat() { return obat; }
    public Integer getJumlah() { return jumlah; }
    public String getAturanPakai() { return aturanPakai == null ? "" : aturanPakai; }
}
