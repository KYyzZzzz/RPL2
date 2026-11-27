package com.klinikpro.view.page;

import com.klinikpro.controller.ObatController;
import com.klinikpro.model.Janji;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.view.Navigasi;
import com.klinikpro.view.kit.Ikon;
import com.klinikpro.view.kit.PanelBulat;
import com.klinikpro.view.kit.PanelHalaman;
import com.klinikpro.view.kit.Tema;
import com.klinikpro.view.kit.TombolBulat;
import com.klinikpro.view.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** VIEW: halaman Rekam Medis: riwayat pemeriksaan pasien dan resepnya. */
public class RekamMedisPanel extends PanelHalaman {

    private static final DateTimeFormatter FORMAT_PENDEK = DateTimeFormatter.ofPattern("d MMM yyyy", Ui.INDONESIA);
    private static final DateTimeFormatter FORMAT_PANJANG = DateTimeFormatter.ofPattern("d MMMM yyyy", Ui.INDONESIA);

    private final Navigasi navigasi;
    private final ObatController obatController;
    private final JPanel wadahStatistik = Ui.transparan(new BorderLayout());
    private final JPanel wadahDaftar = Ui.transparan(new BorderLayout());
    private final JPanel wadahDetail = Ui.transparan(new BorderLayout());
    private List<RekamMedis> semua = new ArrayList<>();
    private RekamMedis dipilih;

    public RekamMedisPanel(Navigasi navigasi, ObatController obatController) {
        this.navigasi = navigasi;
        this.obatController = obatController;
        add(Ui.kiriKanan(Ui.kepalaHalaman("Rekam Medis", "Riwayat pemeriksaan Anda di KlinikPro"), wadahStatistik, 16),
                BorderLayout.NORTH);

        PanelBulat info = new PanelBulat(new BorderLayout(12, 0), Tema.UTAMA_MUDA, null, 14, 16);
        info.add(new JLabel(new Ikon("perisai", 34, Tema.UTAMA)), BorderLayout.WEST);
        info.add(Ui.paragraf("Data rekam medis diisi oleh dokter, hanya dapat dilihat oleh Anda dan tidak bisa diubah.",
                230, 13, Tema.UTAMA_GELAP), BorderLayout.CENTER);
        JPanel kiri = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(330, super.getPreferredSize().height);
            }
        };
        kiri.setOpaque(false);
        kiri.add(Ui.kolom(12, wadahDaftar, info), BorderLayout.NORTH);
        PanelBulat kartuDetail = PanelBulat.kartu(24);
        kartuDetail.add(wadahDetail);
        JPanel kanan = Ui.transparan(new BorderLayout());
        kanan.add(kartuDetail, BorderLayout.NORTH);
        add(Ui.kiriKanan(kiri, kanan, 20), BorderLayout.CENTER);
    }

    public void segarkan() {
        semua = obatController.rekamMedisSaya();
        if (dipilih == null || semua.stream().noneMatch(r -> r.getId().equals(dipilih.getId()))) {
            dipilih = semua.isEmpty() ? null : semua.get(0);
        }
        wadahStatistik.removeAll();
        wadahStatistik.add(Ui.baris(12,
                statistik("Total kunjungan", String.valueOf(semua.size())),
                statistik("Kunjungan terakhir", semua.isEmpty() ? "-" : semua.get(0).getJanji().getTanggal().format(FORMAT_PENDEK))));
        isiDaftar();
        isiDetail();
        revalidate();
        repaint();
    }

    private static JComponent statistik(String label, String nilai) {
        PanelBulat k = new PanelBulat(Tema.PERMUKAAN, Tema.GARIS, 12, 10);
        k.add(Ui.kolom(2, Ui.pudar(label, 12), Ui.teks(nilai, 18, Font.BOLD, Tema.TEKS)));
        return k;
    }

    private void isiDaftar() {
        if (semua.isEmpty()) {
            ganti(wadahDaftar, Ui.kosong("Belum ada rekam medis",
                    "Hasil pemeriksaan akan muncul di sini setelah Anda diperiksa dokter di klinik.", null));
            return;
        }
        List<JComponent> kartu = new ArrayList<>();
        for (RekamMedis rm : semua) {
            Janji j = rm.getJanji();
            boolean aktif = dipilih != null && dipilih.getId().equals(rm.getId());
            PanelBulat k = new PanelBulat(aktif ? Tema.PERMUKAAN : Tema.PERMUKAAN, aktif ? Tema.UTAMA : Tema.GARIS, 14, 16);
            k.add(Ui.kolom(6,
                    Ui.kiriKanan(Ui.teks(j.getTanggal().format(FORMAT_PENDEK), 15, Font.BOLD, Tema.TEKS),
                            Ui.baris(0, Ui.lencana(j.getDokter().getSpesialis(), Tema.UTAMA_MUDA, Tema.UTAMA_GELAP)), 8),
                    Ui.paragraf(rm.getDiagnosis(), 260, 14, Tema.TEKS),
                    Ui.pudar(j.getDokter().getNama(), 13)));
            k.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            k.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    dipilih = rm;
                    isiDaftar();
                    isiDetail();
                }
            });
            kartu.add(k);
        }
        ganti(wadahDaftar, Ui.kolom(12, kartu.toArray(new JComponent[0])));
    }

    private void isiDetail() {
        if (dipilih == null) {
            ganti(wadahDetail, Ui.kolom(8, Ui.judul("Detail pemeriksaan", 20),
                    Ui.paragraf("Belum ada pemeriksaan. Buat janji temu, lalu datang ke klinik sesuai jadwal.",
                            420, 14, Tema.TEKS_PUDAR)));
            return;
        }
        RekamMedis rm = dipilih;
        Janji j = rm.getJanji();
        List<Component> isi = new ArrayList<>();
        isi.add(Ui.kolom(4,
                Ui.pudar("Pemeriksaan · " + j.getTanggal().format(FORMAT_PANJANG) + ", "
                        + j.getJam().format(DateTimeFormatter.ofPattern("HH:mm")), 13),
                Ui.paragraf(rm.getDiagnosis(), 440, 21, Tema.TEKS),
                Ui.teks(j.getDokter().getNama() + " · " + j.getDokter().getSpesialis(), 14, Font.PLAIN, Tema.TEKS_SEDANG)));
        isi.add(Ui.grid(2, 18, bagian("KELUHAN", rm.getKeluhan()), bagian("TINDAKAN", rm.getTindakan())));
        isi.add(bagian("CATATAN DOKTER", rm.getCatatan()));

        List<Resep> resep = obatController.resep(rm);
        TombolBulat tebus = new TombolBulat("Tebus resep", TombolBulat.Gaya.TAUTAN);
        tebus.addActionListener(e -> navigasi.tebusResep(rm));
        tebus.setVisible(!resep.isEmpty());
        JPanel judulResep = Ui.kiriKanan(Ui.teks("RESEP", 13, Font.BOLD, Tema.TEKS_PUDAR), tebus, 8);
        List<JComponent> obat = new ArrayList<>();
        for (Resep r : resep) {
            PanelBulat k = new PanelBulat(new BorderLayout(12, 0), Tema.PERMUKAAN, Tema.GARIS, 12, 12);
            PanelBulat ikon = new PanelBulat(new java.awt.GridBagLayout(), Tema.UNGU_MUDA, null, 10, 0);
            ikon.setPreferredSize(new Dimension(38, 38));
            ikon.add(new JLabel(new Ikon("obat", 20, Tema.UNGU)));
            k.add(Ui.baris(0, ikon), BorderLayout.WEST);
            k.add(Ui.kolom(2, Ui.teks(r.getObat().getNama(), 14, Font.BOLD, Tema.TEKS),
                    Ui.pudar((r.getAturanPakai().isEmpty() ? "" : r.getAturanPakai() + " · ") + r.getJumlah() + " buah", 13)),
                    BorderLayout.CENTER);
            obat.add(k);
        }
        JComponent daftarResep = resep.isEmpty() ? Ui.pudar("Tidak ada resep obat pada pemeriksaan ini.", 14)
                : Ui.grid(2, 12, obat.toArray(new JComponent[0]));
        JPanel bagianResep = Ui.kolom(10, judulResep, daftarResep);
        bagianResep.setBorder(new javax.swing.border.CompoundBorder(
                new javax.swing.border.MatteBorder(1, 0, 0, 0, Tema.GARIS), new javax.swing.border.EmptyBorder(16, 0, 0, 0)));
        isi.add(bagianResep);
        ganti(wadahDetail, Ui.kolom(18, isi.toArray(new Component[0])));
    }

    private static JComponent bagian(String judul, String isi) {
        return Ui.kolom(6, Ui.teks(judul, 13, Font.BOLD, Tema.TEKS_PUDAR),
                Ui.paragraf(isi.isEmpty() ? "-" : isi, 200, 15, Tema.TEKS));
    }

    private static void ganti(JPanel wadah, JComponent isi) {
        wadah.removeAll();
        wadah.add(isi, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }
}
