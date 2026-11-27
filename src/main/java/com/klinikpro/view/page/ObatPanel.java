package com.klinikpro.view.page;

import com.klinikpro.controller.ObatController;
import com.klinikpro.controller.ValidasiException;
import com.klinikpro.model.Obat;
import com.klinikpro.model.Pembayaran;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.service.ObatService.ItemKeranjang;
import com.klinikpro.view.Halaman;
import com.klinikpro.view.Navigasi;
import com.klinikpro.view.kit.Ikon;
import com.klinikpro.view.kit.KolomIsian;
import com.klinikpro.view.kit.PanelBulat;
import com.klinikpro.view.kit.PanelHalaman;
import com.klinikpro.view.kit.Tema;
import com.klinikpro.view.kit.TombolBulat;
import com.klinikpro.view.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** VIEW: halaman Obat & Resep: resep aktif, katalog obat, dan keranjang. */
public class ObatPanel extends PanelHalaman {

    private static final DateTimeFormatter FORMAT_PENDEK = DateTimeFormatter.ofPattern("d MMM yyyy", Ui.INDONESIA);
    private static final Color[][] WARNA = {
        {Tema.AKSEN_MUDA, Tema.AKSEN}, {Tema.UNGU_MUDA, Tema.UNGU}, {Tema.BIRU_MUDA, Tema.BIRU}, {Tema.UTAMA_MUDA, Tema.UTAMA}};

    private final Navigasi navigasi;
    private final ObatController obatController;
    private final JPanel wadahResep = Ui.transparan(new BorderLayout());
    private final JPanel wadahKatalog = Ui.transparan(new BorderLayout());
    private final JPanel wadahKeranjang = Ui.transparan(new BorderLayout());
    private final JTextField cari = KolomIsian.teks("Cari nama obat");
    private final List<ItemKeranjang> keranjang = new ArrayList<>();
    private List<Obat> katalog = new ArrayList<>();

    public ObatPanel(Navigasi navigasi, ObatController obatController) {
        this.navigasi = navigasi;
        this.obatController = obatController;
        add(Ui.kepalaHalaman("Obat & Resep", "Tebus resep dari dokter atau beli obat bebas di apotek klinik"),
                BorderLayout.NORTH);

        cari.setPreferredSize(new Dimension(260, 42));
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { isiKatalog(); }
            public void removeUpdate(DocumentEvent e) { isiKatalog(); }
            public void changedUpdate(DocumentEvent e) { isiKatalog(); }
        });
        JPanel kiri = Ui.kolom(16, wadahResep,
                Ui.kiriKanan(Ui.judul("Katalog obat", 17), cari, 12), wadahKatalog);
        PanelBulat kartuKeranjang = PanelBulat.kartu(22);
        kartuKeranjang.add(wadahKeranjang);
        JPanel kanan = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(330, super.getPreferredSize().height);
            }
        };
        kanan.setOpaque(false);
        kanan.add(kartuKeranjang, BorderLayout.NORTH);
        add(Ui.kiriKanan(kiri, kanan, 20), BorderLayout.CENTER);
    }

    public void segarkan() {
        katalog = obatController.katalog();
        isiResep();
        isiKatalog();
        isiKeranjang();
    }

    /** Dipanggil dari Rekam Medis: masukkan semua obat dari resep ke keranjang. */
    public void tebusResep(RekamMedis rm) {
        for (Resep r : obatController.resep(rm)) {
            keranjang.removeIf(i -> i.obat().getId().equals(r.getObat().getId()));
            keranjang.add(new ItemKeranjang(r.getObat(), r.getJumlah(), true));
        }
    }

    // ---------- Resep aktif ----------
    private void isiResep() {
        RekamMedis rm = obatController.resepTerbaru();
        if (rm == null) {
            wadahResep.removeAll();
            wadahResep.revalidate();
            return;
        }
        List<String> nama = new ArrayList<>();
        for (Resep r : obatController.resep(rm)) nama.add(r.getObat().getNama());
        PanelBulat k = new PanelBulat(new BorderLayout(18, 0), Tema.PERMUKAAN, Tema.GARIS, 16, 18);
        PanelBulat ikon = new PanelBulat(new GridBagLayout(), Tema.UTAMA_MUDA, null, 36, 0);
        ikon.setPreferredSize(new Dimension(64, 64));
        ikon.add(new JLabel(new Ikon("dokumen", 30, Tema.UTAMA)));
        TombolBulat tebus = new TombolBulat("Tebus Resep", TombolBulat.Gaya.UTAMA);
        tebus.addActionListener(e -> { tebusResep(rm); isiKeranjang(); });
        k.add(Ui.baris(0, ikon), BorderLayout.WEST);
        k.add(Ui.kolom(4,
                Ui.teks("RESEP TERBARU · " + rm.getJanji().getTanggal().format(FORMAT_PENDEK).toUpperCase(), 13, Font.BOLD, Tema.TEKS_PUDAR),
                Ui.teks("Resep dari " + rm.getJanji().getDokter().getNama(), 17, Font.BOLD, Tema.TEKS),
                Ui.paragraf(String.join(", ", nama), 330, 14, Tema.TEKS_SEDANG)), BorderLayout.CENTER);
        k.add(Ui.baris(0, tebus), BorderLayout.EAST);
        ganti(wadahResep, k);
    }

    // ---------- Katalog ----------
    private void isiKatalog() {
        String kata = cari.getText().trim().toLowerCase();
        List<JComponent> kartu = new ArrayList<>();
        int i = 0;
        for (Obat o : katalog) {
            if (!kata.isEmpty() && !o.getNama().toLowerCase().contains(kata)) continue;
            kartu.add(kartuObat(o, WARNA[i++ % WARNA.length]));
        }
        if (kartu.isEmpty()) {
            ganti(wadahKatalog, Ui.kosong("Obat tidak ditemukan", "Coba kata kunci lain.", null));
            return;
        }
        ganti(wadahKatalog, Ui.kolom(12, kartu.toArray(new JComponent[0])));
    }

    private JComponent kartuObat(Obat o, Color[] warna) {
        PanelBulat k = new PanelBulat(new BorderLayout(14, 0), Tema.PERMUKAAN, Tema.GARIS, 14, 16);
        PanelBulat ikon = new PanelBulat(new GridBagLayout(), warna[0], null, 12, 0);
        ikon.setPreferredSize(new Dimension(52, 52));
        ikon.add(new JLabel(new Ikon("obat", 26, warna[1])));
        boolean sedikit = o.getStok() <= 10;
        JComponent stok = Ui.teks(o.getStok() <= 0 ? "Stok habis" : sedikit ? "Stok tinggal " + o.getStok() : "Stok " + o.getStok(),
                12, Font.BOLD, sedikit ? Tema.AKSEN_TEKS : Tema.UTAMA_GELAP);
        k.add(Ui.baris(0, ikon), BorderLayout.WEST);
        k.add(Ui.kolom(3,
                Ui.teks(o.getNama(), 15, Font.BOLD, Tema.TEKS),
                Ui.pudar(o.getDeskripsi() + (o.isPerluResep() ? " · perlu resep" : ""), 13),
                Ui.baris(10, Ui.teks(Ui.rupiah(o.getHarga()), 14, Font.BOLD, Tema.TEKS), stok)), BorderLayout.CENTER);
        TombolBulat tambah = new TombolBulat(o.isPerluResep() ? "Lewat resep" : "Tambah", TombolBulat.Gaya.GARIS);
        tambah.setEnabled(!o.isPerluResep() && o.getStok() > 0);
        tambah.addActionListener(e -> ubahJumlah(o, +1));
        k.add(Ui.baris(0, tambah), BorderLayout.EAST);
        return k;
    }

    // ---------- Keranjang ----------
    private void ubahJumlah(Obat o, int delta) {
        for (int i = 0; i < keranjang.size(); i++) {
            ItemKeranjang it = keranjang.get(i);
            if (it.obat().getId().equals(o.getId())) {
                int baru = it.jumlah() + delta;
                if (baru <= 0) keranjang.remove(i);
                else if (baru <= o.getStok()) keranjang.set(i, new ItemKeranjang(it.obat(), baru, it.dariResep()));
                isiKeranjang();
                return;
            }
        }
        if (delta > 0) keranjang.add(new ItemKeranjang(o, 1, false));
        isiKeranjang();
    }

    private void isiKeranjang() {
        List<Component> isi = new ArrayList<>();
        isi.add(Ui.judul("Keranjang obat", 18));
        if (keranjang.isEmpty()) {
            isi.add(Ui.paragraf("Keranjang masih kosong. Klik Tambah pada obat, atau Tebus Resep dari dokter.",
                    270, 14, Tema.TEKS_PUDAR));
            ganti(wadahKeranjang, Ui.kolom(12, isi.toArray(new Component[0])));
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        int jumlahObat = 0;
        for (ItemKeranjang it : keranjang) {
            total = total.add(it.subtotal());
            jumlahObat += it.jumlah();
            TombolBulat kurang = tombolKecil("−");
            kurang.addActionListener(e -> ubahJumlah(it.obat(), -1));
            TombolBulat tambah = tombolKecil("+");
            tambah.addActionListener(e -> ubahJumlah(it.obat(), +1));
            JPanel b = Ui.kiriKanan(
                    Ui.kolom(2, Ui.teks(it.obat().getNama(), 14, Font.BOLD, Tema.TEKS),
                            Ui.pudar((it.dariResep() ? "Dari resep · " : "Beli bebas · ") + Ui.rupiah(it.subtotal()), 13)),
                    Ui.baris(6, kurang, Ui.teks(String.valueOf(it.jumlah()), 14, Font.BOLD, Tema.TEKS), tambah), 8);
            b.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.GARIS), new EmptyBorder(0, 0, 10, 0)));
            isi.add(b);
        }
        PanelBulat ringkas = new PanelBulat(Tema.LATAR, null, 12, 14);
        ringkas.add(Ui.kolom(6,
                Ui.kiriKanan(Ui.pudar("Subtotal (" + jumlahObat + " obat)", 14), Ui.teks(Ui.rupiah(total), 14, Font.PLAIN, Tema.TEKS), 8),
                Ui.kiriKanan(Ui.pudar("Pengambilan", 14), Ui.teks("Di apotek klinik", 14, Font.PLAIN, Tema.TEKS), 8),
                Ui.kiriKanan(Ui.teks("Total", 17, Font.BOLD, Tema.TEKS), Ui.teks(Ui.rupiah(total), 17, Font.BOLD, Tema.TEKS), 8)));
        isi.add(ringkas);
        TombolBulat pesan = new TombolBulat("Pesan & Lanjut Bayar", TombolBulat.Gaya.UTAMA);
        pesan.setPreferredSize(new Dimension(286, 48));
        pesan.addActionListener(e -> prosesPesan());
        isi.add(pesan);
        ganti(wadahKeranjang, Ui.kolom(12, isi.toArray(new Component[0])));
    }

    private static TombolBulat tombolKecil(String teks) {
        TombolBulat t = new TombolBulat(teks, TombolBulat.Gaya.CHIP);
        t.setBorder(new EmptyBorder(0, 0, 0, 0));
        t.setPreferredSize(new Dimension(32, 32));
        return t;
    }

    private void prosesPesan() {
        try {
            Pembayaran tagihan = obatController.pesan(new ArrayList<>(keranjang));
            keranjang.clear();
            JOptionPane.showMessageDialog(this, "Pesanan obat berhasil dibuat.\nTagihan " + tagihan.getKodeInvoice()
                    + " sebesar " + Ui.rupiah(tagihan.getTotal()) + ".\nSilakan bayar, lalu ambil obat di apotek klinik.",
                    "Obat & Resep", JOptionPane.INFORMATION_MESSAGE);
            segarkan();
            navigasi.buka(Halaman.PEMBAYARAN);
        } catch (ValidasiException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Obat & Resep", JOptionPane.WARNING_MESSAGE);
            segarkan();
        }
    }

    private static void ganti(JPanel wadah, JComponent isi) {
        wadah.removeAll();
        wadah.add(isi, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }
}
