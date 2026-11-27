package com.klinikpro.service;

import com.klinikpro.model.Janji;
import com.klinikpro.model.Pembayaran;
import com.klinikpro.model.Pengguna;
import com.klinikpro.repository.JanjiRepository;
import com.klinikpro.repository.PembayaranRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** SERVICE: aturan tagihan dan pembayaran. */
@Service
public class PembayaranService {

    public static final List<String> BANK = List.of("BCA", "Mandiri", "BNI", "BRI", "BSI", "CIMB Niaga", "Permata");
    public static final List<String> E_WALLET = List.of("GoPay", "OVO", "DANA", "ShopeePay", "LinkAja");

    private final PembayaranRepository pembayaranRepository;
    private final JanjiRepository janjiRepository;

    public PembayaranService(PembayaranRepository pembayaranRepository, JanjiRepository janjiRepository) {
        this.pembayaranRepository = pembayaranRepository;
        this.janjiRepository = janjiRepository;
    }

    /** Buat tagihan konsultasi untuk janji temu (jika belum ada). */
    @Transactional
    public Pembayaran buatTagihanJanji(Janji janji) {
        Optional<Pembayaran> ada = pembayaranRepository.findByJanjiId(janji.getId());
        return ada.orElseGet(() -> pembayaranRepository.save(new Pembayaran(janji)));
    }

    /**
     * Semua tagihan pasien, terbaru di atas. Janji lama yang belum punya
     * tagihan (dibuat sebelum fitur ini ada) otomatis dibuatkan tagihannya.
     */
    @Transactional
    public List<Pembayaran> tagihanPasien(Pengguna pasien) {
        for (Janji j : janjiRepository.findByPenggunaIdOrderByTanggalAscJamAsc(pasien.getId())) {
            if (!Janji.DIBATALKAN.equals(j.getStatus()) && !pembayaranRepository.existsByJanjiId(j.getId())) {
                pembayaranRepository.save(new Pembayaran(j));
            }
        }
        return pembayaranRepository.findByPenggunaIdOrderByTanggalDescIdDesc(pasien.getId());
    }

    /** Buat tagihan untuk pembelian obat. */
    @Transactional
    public Pembayaran buatTagihanObat(Pengguna pengguna, Integer pesananId, java.math.BigDecimal total) {
        return pembayaranRepository.save(new Pembayaran(pengguna, pesananId, total));
    }

    /** Bayar tagihan: simpan metode dan penyedia, lalu ubah status menjadi lunas. */
    @Transactional
    public void bayar(Pembayaran tagihan, String metode, String penyedia) {
        if (tagihan.isLunas()) {
            throw new IllegalArgumentException("Tagihan " + tagihan.getKodeInvoice() + " sudah lunas.");
        }
        if (Pembayaran.TRANSFER.equals(metode) && !BANK.contains(penyedia)) {
            throw new IllegalArgumentException("Pilih bank tujuan transfer.");
        }
        if (Pembayaran.E_WALLET.equals(metode) && !E_WALLET.contains(penyedia)) {
            throw new IllegalArgumentException("Pilih e-wallet yang digunakan.");
        }
        if (Pembayaran.TUNAI.equals(metode)) {
            penyedia = "Kasir klinik";
        } else if (!Pembayaran.TRANSFER.equals(metode) && !Pembayaran.E_WALLET.equals(metode)) {
            throw new IllegalArgumentException("Pilih metode pembayaran.");
        }
        tagihan.lunasi(metode, penyedia);
        pembayaranRepository.save(tagihan);   // ORM: UPDATE status, metode, dan penyedia
    }

    /** Saat janji dibatalkan: tagihan yang belum dibayar ikut dihapus. */
    @Transactional
    public void hapusTagihanJanji(Janji janji) {
        Optional<Pembayaran> tagihan = pembayaranRepository.findByJanjiId(janji.getId());
        if (tagihan.isPresent()) {
            if (tagihan.get().isLunas()) {
                throw new IllegalArgumentException(
                        "Janji yang sudah dibayar tidak bisa dibatalkan dari aplikasi. Silakan hubungi klinik.");
            }
            pembayaranRepository.delete(tagihan.get());
        }
    }
}
