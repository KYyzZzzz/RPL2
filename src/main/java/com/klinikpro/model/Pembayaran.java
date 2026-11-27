package com.klinikpro.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** MODEL: tagihan pasien, dipetakan ke tabel "pembayaran". */
@Entity
@Table(name = "pembayaran")
public class Pembayaran {

    public static final String BELUM_BAYAR = "belum_bayar";
    public static final String LUNAS = "lunas";

    public static final String TRANSFER = "transfer";
    public static final String E_WALLET = "e-wallet";
    public static final String TUNAI = "tunai";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "pengguna_id")
    private Pengguna pengguna;

    /** Janji temu yang ditagih (kosong jika tagihan pembelian obat). */
    @ManyToOne
    @JoinColumn(name = "janji_id")
    private Janji janji;

    @Column(name = "pesanan_id")
    private Integer pesananId;

    private BigDecimal total;
    private String metode;      // transfer, e-wallet, atau tunai
    private String penyedia;    // nama bank atau e-wallet, misalnya BCA atau GoPay
    private String status = BELUM_BAYAR;
    private LocalDateTime tanggal = LocalDateTime.now();

    protected Pembayaran() {
    }

    /** Tagihan pembelian obat. */
    public Pembayaran(Pengguna pengguna, Integer pesananId, BigDecimal total) {
        this.pengguna = pengguna;
        this.pesananId = pesananId;
        this.total = total;
    }

    /** Tagihan konsultasi untuk sebuah janji temu. */
    public Pembayaran(Janji janji) {
        this.pengguna = janji.getPengguna();
        this.janji = janji;
        this.total = janji.getDokter().getTarif();
    }

    public Integer getId() { return id; }
    public Pengguna getPengguna() { return pengguna; }
    public Janji getJanji() { return janji; }
    public Integer getPesananId() { return pesananId; }
    public BigDecimal getTotal() { return total; }
    public String getMetode() { return metode; }
    public String getPenyedia() { return penyedia; }
    public String getStatus() { return status; }
    public LocalDateTime getTanggal() { return tanggal; }

    public boolean isLunas() {
        return LUNAS.equals(status);
    }

    public void lunasi(String metode, String penyedia) {
        this.metode = metode;
        this.penyedia = penyedia;
        this.status = LUNAS;
    }

    /** Nomor tagihan, misalnya INV-0007. */
    public String getKodeInvoice() {
        return String.format("INV-%04d", id);
    }

    public String getKeterangan() {
        return janji != null ? "Konsultasi " + janji.getDokter().getNama() : "Pembelian obat";
    }

    /** Metode yang ditampilkan, misalnya "Transfer BCA", "GoPay", atau "Tunai". */
    public String getMetodeTampil() {
        if (metode == null) return "-";
        switch (metode) {
            case TRANSFER: return "Transfer " + penyedia;
            case E_WALLET: return penyedia;
            default: return "Tunai";
        }
    }
}
