package com.klinikpro.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** MODEL: data obat di apotek klinik, dipetakan ke tabel "obat". */
@Entity
@Table(name = "obat")
public class Obat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nama;
    private String deskripsi;
    private BigDecimal harga;
    private Integer stok;

    protected Obat() {
    }

    public Integer getId() { return id; }
    public String getNama() { return nama; }
    public String getDeskripsi() { return deskripsi == null ? "" : deskripsi; }
    public BigDecimal getHarga() { return harga; }
    public Integer getStok() { return stok; }

    /** Antibiotik hanya boleh dibeli lewat resep dokter. */
    public boolean isPerluResep() {
        return getDeskripsi().toLowerCase().contains("antibiotik");
    }

    public void kurangiStok(int jumlah) {
        this.stok = stok - jumlah;
    }
}
