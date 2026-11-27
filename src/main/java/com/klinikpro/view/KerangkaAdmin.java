package com.klinikpro.view;

import com.klinikpro.controller.AdminController;
import com.klinikpro.controller.Sesi;
import com.klinikpro.view.kit.Ikon;
import com.klinikpro.view.kit.PanelBulat;
import com.klinikpro.view.kit.Tema;
import com.klinikpro.view.kit.TombolBulat;
import com.klinikpro.view.kit.Ui;
import com.klinikpro.view.page.AntreanAdminPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** VIEW: kerangka aplikasi untuk akun klinik (admin): menu samping dan halaman antrean. */
class KerangkaAdmin extends JPanel {

    private final JendelaUtama jendela;

    KerangkaAdmin(JendelaUtama jendela, AdminController adminController) {
        super(new BorderLayout());
        this.jendela = jendela;

        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(Tema.PERMUKAAN);
        samping.setPreferredSize(new Dimension(240, 0));
        samping.setBorder(new CompoundBorder(new MatteBorder(0, 0, 0, 1, Tema.GARIS), new EmptyBorder(24, 16, 20, 16)));

        PanelBulat logo = new PanelBulat(new GridBagLayout(), Tema.UTAMA, null, 10, 0);
        logo.setPreferredSize(new Dimension(36, 36));
        logo.add(new JLabel(new Ikon("plus", 20, Color.WHITE)));
        JPanel atas = Ui.kolom(14,
                Ui.baris(10, logo, Ui.teks("KlinikPro", 20, Font.BOLD, Tema.UTAMA)),
                Ui.baris(0, Ui.lencana("Mode Klinik", Tema.AKSEN_MUDA, Tema.AKSEN_TEKS)));
        atas.setBorder(new EmptyBorder(0, 10, 22, 0));

        TombolBulat antrean = new TombolBulat("Antrean Pasien", "kalender", TombolBulat.Gaya.MENU_AKTIF);
        JPanel menu = Ui.transparan(new GridLayout(0, 1, 0, 4));
        menu.add(antrean);
        JPanel tengah = Ui.transparan(new BorderLayout());
        tengah.add(menu, BorderLayout.NORTH);

        String nama = Sesi.pengguna() == null ? "Admin" : Sesi.pengguna().getNama();
        TombolBulat keluar = new TombolBulat("Logout", "keluar", TombolBulat.Gaya.MENU_BAHAYA);
        keluar.addActionListener(e -> keluar());
        JPanel bawah = Ui.kolom(8, Ui.pudar("Masuk sebagai " + nama, 13), keluar);
        bawah.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, Tema.GARIS), new EmptyBorder(14, 0, 0, 0)));

        samping.add(atas, BorderLayout.NORTH);
        samping.add(tengah, BorderLayout.CENTER);
        samping.add(bawah, BorderLayout.SOUTH);
        add(samping, BorderLayout.WEST);

        AntreanAdminPanel halaman = new AntreanAdminPanel(adminController);
        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.LATAR);
        isi.add(Ui.gulir(halaman), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
    }

    private void keluar() {
        int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari akun klinik?",
                "Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilih == JOptionPane.YES_OPTION) {
            jendela.keluar();
        }
    }
}
