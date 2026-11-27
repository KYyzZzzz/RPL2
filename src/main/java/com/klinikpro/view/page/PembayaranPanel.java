package com.klinikpro.view.page;

import com.klinikpro.controller.ObatController;
import com.klinikpro.controller.PembayaranController;
import com.klinikpro.model.PesananObat;
import com.klinikpro.controller.Sesi;
import com.klinikpro.controller.ValidasiException;
import com.klinikpro.model.Janji;
import com.klinikpro.model.Pembayaran;
import com.klinikpro.view.kit.PanelBulat;
import com.klinikpro.view.kit.PanelHalaman;
import com.klinikpro.view.kit.Tema;
import com.klinikpro.view.kit.TombolBulat;
import com.klinikpro.view.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** VIEW: halaman Pembayaran: ringkasan, riwayat tagihan, dan form bayar. */
public class PembayaranPanel extends PanelHalaman {

    private static final DateTimeFormatter FORMAT_PENDEK = DateTimeFormatter.ofPattern("d MMM yyyy", Ui.INDONESIA);
    private static final DateTimeFormatter FORMAT_JANJI = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Ui.INDONESIA);
    private static final String[] TAB = {"Semua", "Belum Dibayar", "Lunas"};
    private static final double[] LEBAR_KOLOM = {1.0, 2.6, 1.1, 1.0, 1.0};

    private final PembayaranController pembayaranController;
    private final ObatController obatController;
    private final JPanel wadahRingkasan = Ui.transparan(new BorderLayout());
    private final JPanel wadahTab = Ui.transparan(new BorderLayout());
    private final JPanel wadahTabel = Ui.transparan(new BorderLayout());
    private final JPanel wadahRincian = Ui.transparan(new BorderLayout());

    private List<Pembayaran> semua = new ArrayList<>();
    private int tabAktif = 0;
    private Pembayaran dipilih;
    private String metodeDipilih;
    private String penyediaDipilih;

    public PembayaranPanel(PembayaranController pembayaranController, ObatController obatController) {
        this.pembayaranController = pembayaranController;
        this.obatController = obatController;
        add(Ui.kepalaHalaman("Pembayaran & Riwayat Transaksi", "Bayar tagihan dan pantau pengeluaran berobat Anda"),
                BorderLayout.NORTH);

        JPanel kiri = Ui.kolom(16, wadahRingkasan, wadahTab, wadahTabel);
        PanelBulat kanan = PanelBulat.kartu(22);
        kanan.add(wadahRincian);
        JPanel bungkusKanan = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {   // lebar tetap 340, tinggi mengikuti isi
                return new Dimension(340, super.getPreferredSize().height);
            }
        };
        bungkusKanan.setOpaque(false);
        bungkusKanan.add(kanan, BorderLayout.NORTH);
        add(Ui.kiriKanan(kiri, bungkusKanan, 20), BorderLayout.CENTER);
    }

    /** Muat ulang tagihan dari database setiap kali halaman dibuka. */
    public void segarkan() {
        Integer idDipilih = dipilih == null ? null : dipilih.getId();
        semua = pembayaranController.tagihanSaya();
        dipilih = null;
        for (Pembayaran p : semua) {
            if (p.getId().equals(idDipilih)) dipilih = p;
        }
        if (dipilih == null) {
            dipilih = semua.stream().filter(p -> !p.isLunas()).findFirst().orElse(semua.isEmpty() ? null : semua.get(0));
        }
        isiRingkasan();
        isiTab();
        isiTabel();
        isiRincian();
    }

    // ---------- Ringkasan ----------
    private void isiRingkasan() {
        BigDecimal belum = BigDecimal.ZERO, sudah = BigDecimal.ZERO;
        int jumlahBelum = 0, jumlahLunas = 0;
        for (Pembayaran p : semua) {
            if (p.isLunas()) { sudah = sudah.add(p.getTotal()); jumlahLunas++; }
            else { belum = belum.add(p.getTotal()); jumlahBelum++; }
        }
        ganti(wadahRingkasan, Ui.grid(3, 14,
                kartuRingkas("Belum dibayar", Ui.rupiah(belum), jumlahBelum + " tagihan", true),
                kartuRingkas("Sudah dibayar", Ui.rupiah(sudah), jumlahLunas + " transaksi", false),
                kartuRingkas("Total pengeluaran", Ui.rupiah(belum.add(sudah)), semua.size() + " tagihan", false)));
    }

    private static JComponent kartuRingkas(String judul, String nilai, String ket, boolean sorot) {
        PanelBulat k = sorot ? new PanelBulat(Tema.AKSEN_MUDA, null, 14, 16) : new PanelBulat(Tema.PERMUKAAN, Tema.GARIS, 14, 16);
        Color warna = sorot ? Tema.AKSEN_TEKS : Tema.TEKS_PUDAR;
        k.add(Ui.kolom(4,
                Ui.teks(judul, 13, Font.BOLD, warna),
                Ui.teks(nilai, 22, Font.BOLD, sorot ? Tema.AKSEN_TEKS : Tema.TEKS),
                Ui.teks(ket, 13, Font.PLAIN, warna)));
        return k;
    }

    // ---------- Tab dan tabel ----------
    private boolean cocokTab(Pembayaran p) {
        return tabAktif == 0 || (tabAktif == 1 && !p.isLunas()) || (tabAktif == 2 && p.isLunas());
    }

    private void isiTab() {
        int[] jumlah = {semua.size(), 0, 0};
        for (Pembayaran p : semua) jumlah[p.isLunas() ? 2 : 1]++;
        JComponent[] tombol = new JComponent[3];
        for (int i = 0; i < 3; i++) {
            int indeks = i;
            TombolBulat t = new TombolBulat(TAB[i] + " (" + jumlah[i] + ")",
                    i == tabAktif ? TombolBulat.Gaya.CHIP_AKTIF : TombolBulat.Gaya.CHIP);
            t.addActionListener(e -> { tabAktif = indeks; isiTab(); isiTabel(); });
            tombol[i] = t;
        }
        ganti(wadahTab, Ui.baris(8, tombol));
    }

    private void isiTabel() {
        List<Pembayaran> tampil = new ArrayList<>();
        for (Pembayaran p : semua) if (cocokTab(p)) tampil.add(p);
        if (tampil.isEmpty()) {
            ganti(wadahTabel, Ui.kosong("Belum ada tagihan",
                    "Tagihan konsultasi muncul otomatis setelah Anda membuat janji temu.", null));
            return;
        }
        PanelBulat tabel = new PanelBulat(new BorderLayout(), Tema.PERMUKAAN, Tema.GARIS, 14, 0);
        JPanel isi = Ui.transparan(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        isi.add(baris(true, null, Ui.teks("Tanggal", 13, Font.BOLD, Tema.TEKS_SEDANG),
                Ui.teks("Keterangan", 13, Font.BOLD, Tema.TEKS_SEDANG), Ui.teks("Metode", 13, Font.BOLD, Tema.TEKS_SEDANG),
                Ui.teks("Total", 13, Font.BOLD, Tema.TEKS_SEDANG), Ui.teks("Status", 13, Font.BOLD, Tema.TEKS_SEDANG)), c);
        for (Pembayaran p : tampil) {
            isi.add(baris(false, p,
                    Ui.teks(p.getTanggal().format(FORMAT_PENDEK), 14, Font.PLAIN, Tema.TEKS),
                    Ui.kolom(2, Ui.teks("<html><div style='width:165px'>" + p.getKeterangan() + "</div></html>",
                            14, Font.BOLD, Tema.TEKS),
                            Ui.pudar(p.getKodeInvoice(), 13)),
                    Ui.teks(p.getMetodeTampil(), 14, Font.PLAIN, Tema.TEKS),
                    Ui.teks(Ui.rupiah(p.getTotal()), 14, Font.BOLD, Tema.TEKS),
                    lencanaStatus(p)), c);
        }
        tabel.add(isi, BorderLayout.NORTH);
        ganti(wadahTabel, tabel);
    }

    /** Satu baris tabel. Baris data bisa diklik untuk melihat rincian tagihan. */
    private JPanel baris(boolean kepala, Pembayaran p, JComponent... sel) {
        JPanel b = new JPanel(new GridBagLayout());
        boolean aktif = p != null && dipilih != null && p.getId().equals(dipilih.getId());
        b.setBackground(kepala ? Tema.LATAR : aktif ? Tema.UTAMA_MUDA : Tema.PERMUKAAN);
        b.setBorder(new CompoundBorder(new MatteBorder(kepala ? 0 : 1, 0, 0, 0, Tema.GARIS),
                new EmptyBorder(kepala ? 12 : 14, 18, kepala ? 12 : 14, 18)));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < sel.length; i++) {
            c.gridx = i;
            c.weightx = LEBAR_KOLOM[i];
            JPanel kotak = Ui.transparan(new BorderLayout());
            kotak.add(sel[i], BorderLayout.WEST);
            kotak.setBorder(new EmptyBorder(0, 0, 0, 10));
            kotak.setPreferredSize(new Dimension(10, kotak.getPreferredSize().height));
            b.add(kotak, c);
        }
        if (p != null) {
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    dipilih = p;
                    metodeDipilih = null;
                    penyediaDipilih = null;
                    isiTabel();
                    isiRincian();
                }
            });
        }
        return b;
    }

    private static JComponent lencanaStatus(Pembayaran p) {
        return p.isLunas()
                ? Ui.lencana("Lunas", Tema.UTAMA_MUDA, Tema.UTAMA_GELAP)
                : Ui.lencana("Belum bayar", Tema.AKSEN_MUDA, Tema.AKSEN_TEKS);
    }

    // ---------- Rincian dan form bayar ----------
    private void isiRincian() {
        if (dipilih == null) {
            ganti(wadahRincian, Ui.kolom(8, Ui.judul("Rincian tagihan", 18),
                    Ui.paragraf("Belum ada tagihan. Tagihan konsultasi dibuat otomatis saat Anda membuat janji temu.",
                            270, 14, Tema.TEKS_PUDAR)));
            return;
        }
        Pembayaran p = dipilih;
        List<Component> isi = new ArrayList<>();
        isi.add(Ui.kiriKanan(Ui.kolom(2, Ui.pudar("Rincian tagihan", 13), Ui.judul(p.getKodeInvoice(), 18)),
                Ui.baris(0, lencanaStatus(p)), 8));

        Janji j = p.getJanji();
        JPanel item;
        if (j != null) {
            item = Ui.kolom(6,
                    baris2(Ui.teks("<html><div style='width:190px'>Konsultasi " + j.getDokter().getNama() + "</div></html>",
                            14, Font.PLAIN, Tema.TEKS), Ui.teks(Ui.rupiah(p.getTotal()), 14, Font.PLAIN, Tema.TEKS)),
                    Ui.pudar(j.getTanggal().format(FORMAT_JANJI), 13),
                    Ui.pudar("Pukul " + j.getJam().format(DateTimeFormatter.ofPattern("HH:mm"))
                            + " · Antrean " + j.getKodeAntrean(), 13));
        } else {
            List<Component> obat = new ArrayList<>();
            for (PesananObat po : obatController.isiPesanan(p)) {
                obat.add(baris2(Ui.teks(po.getObat().getNama() + " × " + po.getJumlah(), 14, Font.PLAIN, Tema.TEKS),
                        Ui.teks(Ui.rupiah(po.getObat().getHarga().multiply(BigDecimal.valueOf(po.getJumlah()))),
                                14, Font.PLAIN, Tema.TEKS)));
            }
            if (obat.isEmpty()) obat.add(baris2(Ui.teks(p.getKeterangan(), 14, Font.PLAIN, Tema.TEKS),
                    Ui.teks(Ui.rupiah(p.getTotal()), 14, Font.PLAIN, Tema.TEKS)));
            obat.add(Ui.pudar("Diambil di apotek klinik", 13));
            item = Ui.kolom(6, obat.toArray(new Component[0]));
        }
        item.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.GARIS), new EmptyBorder(0, 0, 12, 0)));
        isi.add(item);
        isi.add(baris2(Ui.teks("Total", 18, Font.BOLD, Tema.TEKS), Ui.teks(Ui.rupiah(p.getTotal()), 18, Font.BOLD, Tema.TEKS)));

        if (p.isLunas()) {
            PanelBulat info = new PanelBulat(Tema.UTAMA_MUDA, null, 12, 14);
            info.add(Ui.kolom(4,
                    Ui.teks("Pembayaran diterima", 15, Font.BOLD, Tema.UTAMA_GELAP),
                    Ui.teks("Metode: " + p.getMetodeTampil(), 14, Font.PLAIN, Tema.UTAMA_GELAP),
                    Ui.paragraf("Terima kasih. Tunjukkan nomor " + p.getKodeInvoice()
                            + " ke petugas klinik bila diperlukan.", 250, 13, Tema.UTAMA_GELAP)));
            isi.add(info);
        } else {
            isi.add(Ui.teks("Metode pembayaran", 14, Font.BOLD, Tema.TEKS));
            isi.add(Ui.kolom(8,
                    tombolMetode("Transfer bank (Virtual Account)", Pembayaran.TRANSFER),
                    tombolMetode("E-wallet", Pembayaran.E_WALLET),
                    tombolMetode("Tunai di kasir klinik", Pembayaran.TUNAI)));
            if (Pembayaran.TRANSFER.equals(metodeDipilih) || Pembayaran.E_WALLET.equals(metodeDipilih)) {
                boolean bank = Pembayaran.TRANSFER.equals(metodeDipilih);
                isi.add(Ui.teks(bank ? "Pilih bank" : "Pilih e-wallet", 14, Font.BOLD, Tema.TEKS));
                List<String> pilihan = bank ? pembayaranController.daftarBank() : pembayaranController.daftarEWallet();
                JPanel grid = Ui.grid(3, 8);
                for (String nama : pilihan) {
                    TombolBulat t = new TombolBulat(nama,
                            nama.equals(penyediaDipilih) ? TombolBulat.Gaya.CHIP_AKTIF : TombolBulat.Gaya.CHIP);
                    t.setBorder(new EmptyBorder(0, 4, 0, 4));
                    t.addActionListener(e -> { penyediaDipilih = nama; isiRincian(); });
                    grid.add(t);
                }
                isi.add(grid);
            }
            String instruksi = instruksi(p);
            if (instruksi != null) {
                PanelBulat kotak = new PanelBulat(Tema.LATAR, null, 12, 14);
                kotak.add(Ui.teks("<html><div style='width:250px'>" + instruksi + "</div></html>",
                        13, Font.PLAIN, Tema.TEKS_SEDANG));
                isi.add(kotak);
            }
            TombolBulat bayar = new TombolBulat("Bayar " + Ui.rupiah(p.getTotal()), TombolBulat.Gaya.UTAMA);
            bayar.setPreferredSize(new Dimension(280, 48));
            bayar.addActionListener(e -> prosesBayar());
            isi.add(bayar);
        }
        ganti(wadahRincian, Ui.kolom(14, isi.toArray(new Component[0])));
    }

    private TombolBulat tombolMetode(String label, String metode) {
        TombolBulat t = new TombolBulat(label,
                metode.equals(metodeDipilih) ? TombolBulat.Gaya.CHIP_AKTIF : TombolBulat.Gaya.CHIP);
        t.addActionListener(e -> {
            if (!metode.equals(metodeDipilih)) penyediaDipilih = null;
            metodeDipilih = metode;
            isiRincian();
        });
        return t;
    }

    /** Petunjuk pembayaran sesuai metode yang dipilih (simulasi). */
    private String instruksi(Pembayaran p) {
        if (Pembayaran.TUNAI.equals(metodeDipilih)) {
            return "Tunjukkan kode <b>" + p.getKodeInvoice() + "</b> ke kasir KlinikPro, lalu bayar sebesar <b>"
                    + Ui.rupiah(p.getTotal()) + "</b>.";
        }
        if (penyediaDipilih == null) return null;
        if (Pembayaran.TRANSFER.equals(metodeDipilih)) {
            return "Transfer ke Virtual Account <b>" + penyediaDipilih + "</b>:<br><b style='font-size:15px'>"
                    + pembayaranController.nomorVirtualAccount() + "</b><br>a.n. KlinikPro · "
                    + Ui.rupiah(p.getTotal());
        }
        String hp = Sesi.pengguna() == null ? "" : Sesi.pengguna().getNoTelp();
        return "Tagihan akan dikirim ke akun <b>" + penyediaDipilih + "</b> dengan nomor <b>" + hp
                + "</b>. Buka aplikasi " + penyediaDipilih + " untuk menyelesaikan pembayaran.";
    }

    private void prosesBayar() {
        Pembayaran p = dipilih;
        String metodeTeks = metodeDipilih == null ? "" : Pembayaran.TUNAI.equals(metodeDipilih) ? "Tunai"
                : Pembayaran.TRANSFER.equals(metodeDipilih) ? "Transfer " + (penyediaDipilih == null ? "" : penyediaDipilih)
                : (penyediaDipilih == null ? "E-wallet" : penyediaDipilih);
        if (metodeDipilih != null && (Pembayaran.TUNAI.equals(metodeDipilih) || penyediaDipilih != null)) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Bayar " + p.getKodeInvoice() + " sebesar " + Ui.rupiah(p.getTotal()) + "\ndengan " + metodeTeks + "?",
                    "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
        }
        try {
            pembayaranController.bayar(p, metodeDipilih, penyediaDipilih);
            JOptionPane.showMessageDialog(this,
                    "Pembayaran berhasil.\n" + p.getKodeInvoice() + " · " + Ui.rupiah(p.getTotal()) + " · " + metodeTeks
                    + "\nStatus: Lunas",
                    "Pembayaran", JOptionPane.INFORMATION_MESSAGE);
            metodeDipilih = null;
            penyediaDipilih = null;
            segarkan();
        } catch (ValidasiException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pembayaran", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------- Bantuan tampilan ----------
    private static JComponent baris2(JComponent kiri, JComponent kanan) {
        return Ui.kiriKanan(kiri, kanan, 8);
    }

    private static void ganti(JPanel wadah, JComponent isi) {
        wadah.removeAll();
        wadah.add(isi, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }
}
