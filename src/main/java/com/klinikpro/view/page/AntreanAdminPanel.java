package com.klinikpro.view.page;

import com.klinikpro.controller.AdminController;
import com.klinikpro.controller.ValidasiException;
import com.klinikpro.model.Janji;
import com.klinikpro.model.Obat;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.service.PemeriksaanService.ItemResep;
import com.klinikpro.view.kit.KolomIsian;
import com.klinikpro.view.kit.PanelBulat;
import com.klinikpro.view.kit.PanelHalaman;
import com.klinikpro.view.kit.Tema;
import com.klinikpro.view.kit.TombolBulat;
import com.klinikpro.view.kit.Ui;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** VIEW: halaman klinik: antrean pasien dan form pemeriksaan (rekam medis + resep). */
public class AntreanAdminPanel extends PanelHalaman {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Ui.INDONESIA);
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm");

    private final AdminController adminController;
    private final JPanel wadahTab = Ui.transparan(new BorderLayout());
    private final JPanel wadahDaftar = Ui.transparan(new BorderLayout());
    private final JPanel wadahForm = Ui.transparan(new BorderLayout());

    private List<Janji> menunggu = new ArrayList<>();
    private List<Janji> selesai = new ArrayList<>();
    private int tabAktif = 0;
    private Janji dipilih;

    // isian form pemeriksaan
    private final JTextArea kolomKeluhan = areaTeks(2);
    private final JTextArea kolomDiagnosis = areaTeks(2);
    private final JTextArea kolomTindakan = areaTeks(2);
    private final JTextArea kolomCatatan = areaTeks(2);
    private final JComboBox<Obat> pilihanObat = new JComboBox<>();
    private final JTextField kolomJumlah = KolomIsian.teks("Jumlah");
    private final JTextField kolomAturan = KolomIsian.teks("Aturan pakai, mis. 3x1 sesudah makan");
    private final List<ItemResep> daftarResep = new ArrayList<>();
    private final JPanel wadahResep = Ui.transparan(new BorderLayout());
    private final JLabel pesanSalah = Ui.teks(" ", 13, Font.BOLD, Tema.BAHAYA);

    public AntreanAdminPanel(AdminController adminController) {
        this.adminController = adminController;
        add(Ui.kepalaHalaman("Antrean Pasien", "Periksa pasien, lalu tulis rekam medis dan resep obat"),
                BorderLayout.NORTH);

        for (Obat o : adminController.daftarObat()) pilihanObat.addItem(o);
        pilihanObat.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                Object teks = v instanceof Obat o ? o.getNama() + " (stok " + o.getStok() + ")" : v;
                return super.getListCellRendererComponent(l, teks, i, s, f);
            }
        });
        pilihanObat.setFont(Tema.huruf(Font.PLAIN, 14));
        pilihanObat.setPreferredSize(new Dimension(200, 40));
        pilihanObat.setMinimumSize(new Dimension(120, 40));

        JPanel kiri = Ui.kolom(14, wadahTab, wadahDaftar);
        PanelBulat kartuForm = PanelBulat.kartu(22);
        kartuForm.add(wadahForm);
        JPanel kanan = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {   // lebar tetap, tinggi mengikuti isi
                return new Dimension(420, super.getPreferredSize().height);
            }
        };
        kanan.setOpaque(false);
        kanan.add(kartuForm, BorderLayout.NORTH);
        add(Ui.kiriKanan(kiri, kanan, 20), BorderLayout.CENTER);
        segarkan();
    }

    public void segarkan() {
        menunggu = adminController.antreanMenunggu();
        selesai = adminController.sudahDiperiksa();
        if (dipilih == null && !menunggu.isEmpty() && tabAktif == 0) pilih(menunggu.get(0));
        isiTab();
        isiDaftar();
        isiForm();
    }

    // ---------- Daftar antrean ----------
    private void isiTab() {
        String[] label = {"Menunggu (" + menunggu.size() + ")", "Sudah Diperiksa (" + selesai.size() + ")"};
        JComponent[] tombol = new JComponent[2];
        for (int i = 0; i < 2; i++) {
            int indeks = i;
            TombolBulat t = new TombolBulat(label[i], i == tabAktif ? TombolBulat.Gaya.CHIP_AKTIF : TombolBulat.Gaya.CHIP);
            t.addActionListener(e -> { tabAktif = indeks; dipilih = null; isiTab(); isiDaftar(); isiForm(); });
            tombol[i] = t;
        }
        ganti(wadahTab, Ui.baris(8, tombol));
    }

    private void isiDaftar() {
        List<Janji> data = tabAktif == 0 ? menunggu : selesai;
        if (data.isEmpty()) {
            ganti(wadahDaftar, Ui.kosong(tabAktif == 0 ? "Tidak ada pasien menunggu" : "Belum ada pemeriksaan",
                    tabAktif == 0 ? "Janji temu yang dibuat pasien akan muncul di sini." : "Pasien yang sudah diperiksa akan muncul di sini.",
                    null));
            return;
        }
        List<JComponent> kartu = new ArrayList<>();
        for (Janji j : data) kartu.add(kartuJanji(j));
        ganti(wadahDaftar, Ui.kolom(10, kartu.toArray(new JComponent[0])));
    }

    private JComponent kartuJanji(Janji j) {
        boolean aktif = dipilih != null && dipilih.getId().equals(j.getId());
        PanelBulat k = new PanelBulat(new BorderLayout(14, 0), aktif ? Tema.UTAMA_MUDA : Tema.PERMUKAAN,
                aktif ? Tema.UTAMA : Tema.GARIS, 14, 14);
        boolean hariIni = j.getTanggal().equals(LocalDate.now());
        k.add(Ui.baris(0, Ui.lencana(j.getKodeAntrean(), Tema.UTAMA, java.awt.Color.WHITE)), BorderLayout.WEST);
        k.add(Ui.kolom(2,
                Ui.teks(j.getPengguna().getNama(), 15, Font.BOLD, Tema.TEKS),
                Ui.pudar((hariIni ? "Hari ini" : j.getTanggal().format(FORMAT_TANGGAL)) + " · "
                        + j.getJam().format(FORMAT_JAM) + " · " + j.getDokter().getNama(), 13),
                Ui.teks(j.getKeluhan().isEmpty() ? "Keluhan: -" : "Keluhan: " + j.getKeluhan(), 13, Font.PLAIN, Tema.TEKS_SEDANG)),
                BorderLayout.CENTER);
        TombolBulat aksi = new TombolBulat(tabAktif == 0 ? "Periksa" : "Lihat",
                tabAktif == 0 ? TombolBulat.Gaya.UTAMA : TombolBulat.Gaya.GARIS);
        aksi.addActionListener(e -> { pilih(j); isiDaftar(); isiForm(); });
        k.add(Ui.baris(0, aksi), BorderLayout.EAST);
        return k;
    }

    private void pilih(Janji j) {
        dipilih = j;
        kolomKeluhan.setText(j.getKeluhan());
        kolomDiagnosis.setText("");
        kolomTindakan.setText("");
        kolomCatatan.setText("");
        kolomJumlah.setText("");
        kolomAturan.setText("");
        daftarResep.clear();
        pesanSalah.setText(" ");
    }

    // ---------- Form pemeriksaan / detail ----------
    private void isiForm() {
        if (dipilih == null) {
            ganti(wadahForm, Ui.kolom(8, Ui.judul(tabAktif == 0 ? "Pemeriksaan" : "Rekam medis", 18),
                    Ui.paragraf("Pilih pasien dari daftar di sebelah kiri.", 340, 14, Tema.TEKS_PUDAR)));
            return;
        }
        Janji j = dipilih;
        JComponent infoPasien = Ui.kolom(2,
                Ui.pudar(tabAktif == 0 ? "Pemeriksaan" : "Rekam medis", 13),
                Ui.judul(j.getPengguna().getNama(), 18),
                Ui.pudar(j.getTanggal().format(FORMAT_TANGGAL) + " · " + j.getJam().format(FORMAT_JAM)
                        + " · Antrean " + j.getKodeAntrean(), 13),
                Ui.pudar(j.getDokter().getNama() + " (" + j.getDokter().getSpesialis() + ")", 13));

        if (tabAktif == 1) {
            RekamMedis rm = adminController.rekamMedis(j);
            List<Component> isi = new ArrayList<>();
            isi.add(infoPasien);
            if (rm == null) {
                isi.add(Ui.pudar("Rekam medis tidak ditemukan.", 14));
            } else {
                isi.add(bacaan("Keluhan", rm.getKeluhan()));
                isi.add(bacaan("Diagnosis", rm.getDiagnosis()));
                isi.add(bacaan("Tindakan", rm.getTindakan()));
                isi.add(bacaan("Catatan dokter", rm.getCatatan()));
                List<Resep> resep = adminController.resep(rm);
                isi.add(Ui.teks("Resep obat", 14, Font.BOLD, Tema.TEKS));
                if (resep.isEmpty()) isi.add(Ui.pudar("Tidak ada resep.", 14));
                for (Resep r : resep) {
                    isi.add(Ui.teks("• " + r.getObat().getNama() + " × " + r.getJumlah()
                            + (r.getAturanPakai().isEmpty() ? "" : " — " + r.getAturanPakai()), 14, Font.PLAIN, Tema.TEKS));
                }
            }
            ganti(wadahForm, Ui.kolom(12, isi.toArray(new Component[0])));
            return;
        }

        TombolBulat tambah = new TombolBulat("Tambah", TombolBulat.Gaya.GARIS);
        tambah.addActionListener(e -> tambahResep());
        kolomJumlah.setPreferredSize(new Dimension(70, 40));
        JPanel barisObat = Ui.transparan(new BorderLayout(8, 0));
        barisObat.add(pilihanObat, BorderLayout.CENTER);
        barisObat.add(kolomJumlah, BorderLayout.EAST);
        JPanel barisAturan = Ui.transparan(new BorderLayout(8, 0));
        barisAturan.add(kolomAturan, BorderLayout.CENTER);
        barisAturan.add(tambah, BorderLayout.EAST);
        isiResep();

        TombolBulat simpan = new TombolBulat("Simpan Pemeriksaan", TombolBulat.Gaya.UTAMA);
        simpan.setPreferredSize(new Dimension(370, 48));
        simpan.addActionListener(e -> prosesSimpan());

        ganti(wadahForm, Ui.kolom(12,
                infoPasien,
                isian("Keluhan", bingkai(kolomKeluhan)),
                isian("Diagnosis *", bingkai(kolomDiagnosis)),
                isian("Tindakan", bingkai(kolomTindakan)),
                isian("Catatan dokter", bingkai(kolomCatatan)),
                isian("Resep obat", Ui.kolom(8, barisObat, barisAturan, wadahResep)),
                pesanSalah,
                simpan));
    }

    private void tambahResep() {
        Obat obat = (Obat) pilihanObat.getSelectedItem();
        int jumlah;
        try {
            jumlah = Integer.parseInt(kolomJumlah.getText().trim());
        } catch (NumberFormatException ex) {
            pesanSalah.setText("Jumlah obat harus berupa angka.");
            return;
        }
        if (obat == null || jumlah <= 0) {
            pesanSalah.setText("Pilih obat dan isi jumlah lebih dari 0.");
            return;
        }
        daftarResep.add(new ItemResep(obat, jumlah, kolomAturan.getText().trim()));
        kolomJumlah.setText("");
        kolomAturan.setText("");
        pesanSalah.setText(" ");
        isiResep();
    }

    private void isiResep() {
        if (daftarResep.isEmpty()) {
            ganti(wadahResep, Ui.pudar("Belum ada obat. Kosongkan jika tidak perlu resep.", 13));
            return;
        }
        List<JComponent> baris = new ArrayList<>();
        for (ItemResep r : new ArrayList<>(daftarResep)) {
            TombolBulat hapus = new TombolBulat("Hapus", TombolBulat.Gaya.TAUTAN);
            hapus.setForeground(Tema.BAHAYA);
            hapus.addActionListener(e -> { daftarResep.remove(r); isiResep(); });
            baris.add(Ui.kiriKanan(Ui.teks("<html><div style='width:280px'><b>" + r.obat().getNama() + "</b> × " + r.jumlah()
                    + (r.aturanPakai().isEmpty() ? "" : "<br>" + r.aturanPakai()) + "</div></html>", 14, Font.PLAIN, Tema.TEKS),
                    hapus, 8));
        }
        PanelBulat kotak = new PanelBulat(Tema.LATAR, null, 12, 12);
        kotak.add(Ui.kolom(8, baris.toArray(new JComponent[0])));
        ganti(wadahResep, kotak);
    }

    private void prosesSimpan() {
        try {
            adminController.simpanPemeriksaan(dipilih, kolomKeluhan.getText(), kolomDiagnosis.getText(),
                    kolomTindakan.getText(), kolomCatatan.getText(), new ArrayList<>(daftarResep));
            JOptionPane.showMessageDialog(this, "Pemeriksaan " + dipilih.getPengguna().getNama()
                    + " tersimpan.\nRekam medis dan resep sudah bisa dilihat pasien.", "Pemeriksaan",
                    JOptionPane.INFORMATION_MESSAGE);
            dipilih = null;
            segarkan();
        } catch (ValidasiException ex) {
            pesanSalah.setText(ex.getMessage());
        }
    }

    // ---------- Bantuan tampilan ----------
    private static JTextArea areaTeks(int baris) {
        JTextArea a = new JTextArea(baris, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(Tema.huruf(Font.PLAIN, 14));
        a.setOpaque(false);
        a.setBorder(new EmptyBorder(8, 10, 8, 10));
        return a;
    }

    private static JComponent bingkai(JTextArea a) {
        PanelBulat p = new PanelBulat(Tema.PERMUKAAN, Tema.GARIS_INPUT, 10, 0);
        p.add(a);
        return p;
    }

    private static JComponent isian(String label, JComponent komponen) {
        return Ui.kolom(6, Ui.teks(label, 14, Font.BOLD, Tema.TEKS), komponen);
    }

    private static JComponent bacaan(String label, String isi) {
        return Ui.kolom(4, Ui.teks(label, 13, Font.BOLD, Tema.TEKS_PUDAR),
                Ui.teks("<html><div style='width:340px'>" + (isi.isEmpty() ? "-" : isi.replace("<", "&lt;")) + "</div></html>",
                        14, Font.PLAIN, Tema.TEKS));
    }

    private static void ganti(JPanel wadah, JComponent isi) {
        wadah.removeAll();
        wadah.add(isi, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }
}
