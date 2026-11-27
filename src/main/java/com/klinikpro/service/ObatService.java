package com.klinikpro.service;

import com.klinikpro.model.Obat;
import com.klinikpro.model.Pembayaran;
import com.klinikpro.model.Pengguna;
import com.klinikpro.model.PesananObat;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.repository.ObatRepository;
import com.klinikpro.repository.PesananObatRepository;
import com.klinikpro.repository.RekamMedisRepository;
import com.klinikpro.repository.ResepRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** SERVICE: rekam medis pasien, resep, katalog obat, dan pembelian obat. */
@Service
public class ObatService {

    /** Satu baris keranjang obat. */
    public record ItemKeranjang(Obat obat, int jumlah, boolean dariResep) {
        public BigDecimal subtotal() {
            return obat.getHarga().multiply(BigDecimal.valueOf(jumlah));
        }
    }

    private final ObatRepository obatRepository;
    private final PesananObatRepository pesananRepository;
    private final RekamMedisRepository rekamMedisRepository;
    private final ResepRepository resepRepository;
    private final PembayaranService pembayaranService;

    public ObatService(ObatRepository obatRepository, PesananObatRepository pesananRepository,
            RekamMedisRepository rekamMedisRepository, ResepRepository resepRepository,
            PembayaranService pembayaranService) {
        this.obatRepository = obatRepository;
        this.pesananRepository = pesananRepository;
        this.rekamMedisRepository = rekamMedisRepository;
        this.resepRepository = resepRepository;
        this.pembayaranService = pembayaranService;
    }

    @Transactional(readOnly = true)
    public List<Obat> katalog() {
        return obatRepository.findAllByOrderByNamaAsc();
    }

    @Transactional(readOnly = true)
    public List<RekamMedis> rekamMedisPasien(Pengguna pasien) {
        return rekamMedisRepository.findByJanjiPenggunaIdOrderByJanjiTanggalDescJanjiJamDesc(pasien.getId());
    }

    @Transactional(readOnly = true)
    public List<Resep> resep(RekamMedis rm) {
        return resepRepository.findByRekamMedisId(rm.getId());
    }

    @Transactional(readOnly = true)
    public List<PesananObat> isiPesanan(Pembayaran tagihan) {
        if (tagihan.getPesananId() == null) return List.of();
        return pesananRepository.findById(tagihan.getPesananId())
                .map(p -> pesananRepository.findByPenggunaIdAndTanggal(p.getPengguna().getId(), p.getTanggal()))
                .orElse(List.of());
    }

    /**
     * Pesan obat dalam SATU transaksi: cek stok, kurangi stok, simpan pesanan, dan buat tagihan.
     * Jika satu obat stoknya kurang, seluruh pesanan dibatalkan (rollback).
     */
    @Transactional
    public Pembayaran pesan(Pengguna pasien, List<ItemKeranjang> keranjang) {
        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang obat masih kosong.");
        }
        LocalDateTime waktu = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        BigDecimal total = BigDecimal.ZERO;
        Integer pesananPertama = null;
        for (ItemKeranjang item : keranjang) {
            Obat obat = obatRepository.findById(item.obat().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Obat tidak ditemukan."));
            if (obat.isPerluResep() && !item.dariResep()) {
                throw new IllegalArgumentException(obat.getNama() + " hanya bisa dibeli dengan resep dokter.");
            }
            if (item.jumlah() > obat.getStok()) {
                throw new IllegalArgumentException("Stok " + obat.getNama() + " tidak cukup (tersisa " + obat.getStok() + ").");
            }
            obat.kurangiStok(item.jumlah());
            obatRepository.save(obat);                                   // UPDATE stok
            PesananObat p = pesananRepository.save(new PesananObat(pasien, obat, item.jumlah(), waktu)); // INSERT pesanan
            if (pesananPertama == null) pesananPertama = p.getId();
            total = total.add(obat.getHarga().multiply(BigDecimal.valueOf(item.jumlah())));
        }
        return pembayaranService.buatTagihanObat(pasien, pesananPertama, total); // INSERT tagihan
    }
}
