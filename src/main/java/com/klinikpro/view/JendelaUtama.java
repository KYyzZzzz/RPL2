package com.klinikpro.view;

import com.klinikpro.controller.KumpulanController;
import com.klinikpro.controller.Sesi;
import com.klinikpro.model.Pengguna;
import com.klinikpro.view.kit.Tema;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** VIEW: jendela utama. Berganti antara halaman Masuk, Daftar, dan isi aplikasi. */
public class JendelaUtama extends JFrame {

    private final KumpulanController controller;
    private final CardLayout tumpukan = new CardLayout();
    private final JPanel akar = new JPanel(tumpukan);
    private final PanelMasuk panelMasuk;
    private JPanel kerangka;

    public JendelaUtama(KumpulanController controller) {
        super("KlinikPro");
        this.controller = controller;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        panelMasuk = new PanelMasuk(controller.auth(), this);
        akar.setBackground(Tema.LATAR);
        akar.add(panelMasuk, "masuk");
        akar.add(new PanelDaftar(controller.auth(), this), "daftar");
        setContentPane(akar);
        tumpukan.show(akar, "masuk");
    }

    public void tampilkanMasuk(String emailTerisi) {
        panelMasuk.siapkan(emailTerisi);
        tumpukan.show(akar, "masuk");
    }

    public void tampilkanDaftar() {
        tumpukan.show(akar, "daftar");
    }

    /** Dipanggil setelah login berhasil. Isi aplikasi dibuat ulang untuk pengguna ini. */
    public void masukAplikasi(Pengguna pengguna) {
        Sesi.mulai(pengguna);
        if (kerangka != null) {
            akar.remove(kerangka);
        }
        // Akun klinik (admin) masuk ke tampilan klinik, akun pasien ke tampilan pasien
        if ("admin".equals(pengguna.getPeran())) {
            kerangka = new KerangkaAdmin(this, controller.admin());
        } else {
            kerangka = new KerangkaAplikasi(this, controller);
        }
        akar.add(kerangka, "aplikasi");
        tumpukan.show(akar, "aplikasi");
    }

    public void keluar() {
        Sesi.akhiri();
        tampilkanMasuk(null);
    }
}