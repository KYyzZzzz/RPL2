package com.klinikpro.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** MODEL: artikel kesehatan dari dokter KlinikPro, dipetakan ke tabel "artikel". */
@Entity
@Table(name = "artikel")
public class Artikel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String judul;
    private String kategori;
    private String ringkasan;
    private String isi;

    /** Dokter penulis artikel. */
    @ManyToOne
    @JoinColumn(name = "dokter_id")
    private Dokter dokter;

    @Column(name = "menit_baca")
    private Integer menitBaca;

    private LocalDate tanggal;
    private Boolean unggulan;

    protected Artikel() {
    }

    public Integer getId() { return id; }
    public String getJudul() { return judul; }
    public String getKategori() { return kategori; }
    public String getRingkasan() { return ringkasan == null ? "" : ringkasan; }
    public String getIsi() { return isi == null ? "" : isi; }
    public Dokter getDokter() { return dokter; }
    public Integer getMenitBaca() { return menitBaca; }
    public LocalDate getTanggal() { return tanggal; }
    public boolean isUnggulan() { return Boolean.TRUE.equals(unggulan); }

    public String getPenulis() {
        return dokter == null ? "Tim KlinikPro" : dokter.getNama();
    }
}
