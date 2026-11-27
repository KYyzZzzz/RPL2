package com.klinikpro.view.page;

import com.klinikpro.controller.ArtikelController;
import com.klinikpro.model.Artikel;
import com.klinikpro.view.kit.Ikon;
import com.klinikpro.view.kit.Ilustrasi;
import com.klinikpro.view.kit.KolomIsian;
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
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** VIEW: halaman Artikel Kesehatan: daftar artikel dan halaman baca artikel. */
public class ArtikelPanel extends PanelHalaman {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("d MMMM yyyy", Ui.INDONESIA);

    private final ArtikelController artikelController;
    private final JPanel wadah = Ui.transparan(new BorderLayout());
    private final JTextField cari = KolomIsian.teks("Cari artikel");
    private List<Artikel> semua = new ArrayList<>();
    private String kategoriAktif;

    public ArtikelPanel(ArtikelController artikelController) {
        this.artikelController = artikelController;
        cari.setPreferredSize(new Dimension(280, 44));
        cari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tampilkanDaftar(); }
            public void removeUpdate(DocumentEvent e) { tampilkanDaftar(); }
            public void changedUpdate(DocumentEvent e) { tampilkanDaftar(); }
        });
        add(wadah, BorderLayout.CENTER);
    }

    public void segarkan() {
        semua = artikelController.semua();
        tampilkanDaftar();
    }

    /** Warna latar dan warna utama untuk tiap kategori. */
    private static Color[] warna(String kategori) {
        switch (kategori) {
            case "Kesehatan Anak": return new Color[]{Tema.AKSEN_MUDA, Tema.AKSEN_TEKS};
            case "Lansia": return new Color[]{Tema.BIRU_MUDA, Tema.BIRU};
            case "Obat": return new Color[]{Tema.UNGU_MUDA, Tema.UNGU};
            default: return new Color[]{Tema.UTAMA_MUDA, Tema.UTAMA_GELAP};
        }
    }

    private static String ikon(String kategori) {
        switch (kategori) {
            case "Kesehatan Anak": return "profil";
            case "Lansia": return "perisai";
            case "Obat": return "obat";
            default: return "buku";
        }
    }

    // ---------- Daftar artikel ----------
    private void tampilkanDaftar() {
        List<Component> isi = new ArrayList<>();
        isi.add(Ui.kiriKanan(Ui.kepalaHalaman("Artikel Kesehatan", "Tips sehat dan informasi dari tim dokter KlinikPro"),
                Ui.baris(0, cari), 16));

        List<JComponent> chip = new ArrayList<>();
        chip.add(tombolKategori("Semua", null));
        for (String k : artikelController.daftarKategori(semua)) chip.add(tombolKategori(k, k));
        isi.add(Ui.baris(8, chip.toArray(new JComponent[0])));

        List<Artikel> hasil = artikelController.saring(semua, cari.getText(), kategoriAktif);
        if (hasil.isEmpty()) {
            isi.add(Ui.kosong(semua.isEmpty() ? "Belum ada artikel" : "Artikel tidak ditemukan",
                    semua.isEmpty() ? "Artikel kesehatan dari dokter klinik akan tampil di halaman ini."
                            : "Coba kata kunci atau kategori lain.", null));
        } else {
            isi.add(bannerUnggulan(hasil.get(0)));
            List<JComponent> kartu = new ArrayList<>();
            for (int i = 1; i < hasil.size(); i++) kartu.add(kartuArtikel(hasil.get(i)));
            if (!kartu.isEmpty()) {
                while (kartu.size() % 3 != 0) kartu.add(Ui.transparan(new BorderLayout()));
                isi.add(Ui.grid(3, 16, kartu.toArray(new JComponent[0])));
            }
        }
        ganti(Ui.kolom(18, isi.toArray(new Component[0])));
    }

    private TombolBulat tombolKategori(String label, String kategori) {
        boolean aktif = kategori == null ? kategoriAktif == null : kategori.equals(kategoriAktif);
        TombolBulat t = new TombolBulat(label, aktif ? TombolBulat.Gaya.CHIP_AKTIF : TombolBulat.Gaya.CHIP);
        t.addActionListener(e -> { kategoriAktif = kategori; tampilkanDaftar(); });
        return t;
    }

    private JComponent bannerUnggulan(Artikel a) {
        PanelBulat banner = new PanelBulat(new BorderLayout(28, 0), Tema.UTAMA, null, 18, 26);
        TombolBulat baca = new TombolBulat("Baca Artikel", TombolBulat.Gaya.PUTIH);
        baca.addActionListener(e -> tampilkanArtikel(a));
        banner.add(Ui.kolom(10,
                Ui.baris(0, Ui.lencana(a.getKategori(), Color.WHITE, Tema.UTAMA_GELAP)),
                Ui.teks("<html><div style='width:460px'>" + a.getJudul() + "</div></html>", 24, Font.BOLD, Color.WHITE),
                Ui.paragraf(a.getRingkasan(), 460, 15, Tema.TEKS_DI_UTAMA),
                Ui.baris(14, baca, Ui.teks(a.getPenulis() + " · " + a.getMenitBaca() + " menit baca", 13, Font.PLAIN, Tema.TEKS_DI_UTAMA))),
                BorderLayout.CENTER);
        banner.add(new Ilustrasi(Ilustrasi.Jenis.KLINIK, 220, 150, Tema.UTAMA_BANNER), BorderLayout.EAST);
        return banner;
    }

    private JComponent kartuArtikel(Artikel a) {
        Color[] w = warna(a.getKategori());
        PanelBulat kartu = new PanelBulat(new BorderLayout(), Tema.PERMUKAAN, Tema.GARIS, 16, 0);
        PanelBulat gambar = new PanelBulat(new GridBagLayout(), w[0], null, 16, 0);
        gambar.setPreferredSize(new Dimension(10, 110));
        gambar.add(new JLabel(new Ikon(ikon(a.getKategori()), 44, w[1])));
        JPanel teks = Ui.kolom(6,
                Ui.teks(a.getKategori(), 12, Font.BOLD, w[1]),
                Ui.teks("<html><div style='width:210px'>" + a.getJudul() + "</div></html>", 15, Font.BOLD, Tema.TEKS),
                Ui.pudar(a.getPenulis() + " · " + a.getMenitBaca() + " menit", 13));
        teks.setBorder(new EmptyBorder(16, 16, 16, 16));
        kartu.add(gambar, BorderLayout.NORTH);
        kartu.add(teks, BorderLayout.CENTER);
        kartu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kartu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilkanArtikel(a);
            }
        });
        return kartu;
    }

    // ---------- Baca artikel ----------
    private void tampilkanArtikel(Artikel a) {
        Color[] w = warna(a.getKategori());
        TombolBulat kembali = new TombolBulat("← Kembali ke daftar artikel", TombolBulat.Gaya.TAUTAN);
        kembali.addActionListener(e -> tampilkanDaftar());

        List<Component> isi = new ArrayList<>();
        isi.add(Ui.baris(0, Ui.lencana(a.getKategori(), w[0], w[1])));
        isi.add(Ui.teks("<html><div style='width:640px'>" + a.getJudul() + "</div></html>", 28, Font.BOLD, Tema.TEKS));
        isi.add(Ui.pudar("Ditulis oleh " + a.getPenulis()
                + (a.getDokter() == null ? "" : " (" + a.getDokter().getSpesialis() + ")")
                + " · " + a.getTanggal().format(FORMAT_TANGGAL) + " · " + a.getMenitBaca() + " menit baca", 14));
        PanelBulat ringkas = new PanelBulat(w[0], null, 12, 16);
        ringkas.add(Ui.paragraf(a.getRingkasan(), 620, 16, w[1]));
        isi.add(ringkas);
        for (String paragraf : a.getIsi().split("\\n\\s*\\n")) {
            isi.add(Ui.paragraf(paragraf.trim(), 640, 16, Tema.TEKS));
        }
        PanelBulat catatan = new PanelBulat(Tema.LATAR, null, 12, 14);
        catatan.add(Ui.paragraf("Artikel ini bersifat informasi umum dan tidak menggantikan pemeriksaan dokter. "
                + "Jika keluhan berlanjut, buat janji temu dengan dokter KlinikPro.", 620, 13, Tema.TEKS_PUDAR));
        isi.add(catatan);

        PanelBulat kartu = PanelBulat.kartu(32);
        kartu.add(Ui.kolom(16, isi.toArray(new Component[0])));
        ganti(Ui.kolom(14, Ui.baris(0, kembali), kartu));
    }

    private void ganti(JComponent isi) {
        wadah.removeAll();
        wadah.add(isi, BorderLayout.NORTH);
        wadah.revalidate();
        wadah.repaint();
    }
}
