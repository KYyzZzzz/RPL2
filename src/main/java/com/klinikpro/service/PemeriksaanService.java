package com.klinikpro.service;

import com.klinikpro.model.Janji;
import com.klinikpro.model.Obat;
import com.klinikpro.model.RekamMedis;
import com.klinikpro.model.Resep;
import com.klinikpro.repository.JanjiRepository;
import com.klinikpro.repository.ObatRepository;
import com.klinikpro.repository.RekamMedisRepository;
import com.klinikpro.repository.ResepRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** SERVICE: pemeriksaan pasien oleh klinik (rekam medis dan resep). */
@Service
public class PemeriksaanService {

    /** Satu baris resep yang diisi di form, sebelum disimpan. */
    public record ItemResep(Obat obat, int jumlah, String aturanPakai) {
    }

    private final JanjiRepository janjiRepository;
    private final RekamMedisRepository rekamMedisRepository;
    private final ResepRepository resepRepository;
    private final ObatRepository obatRepository;

    public PemeriksaanService(JanjiRepository janjiRepository, RekamMedisRepository rekamMedisRepository,
            ResepRepository resepRepository, ObatRepository obatRepository) {
        this.janjiRepository = janjiRepository;
        this.rekamMedisRepository = rekamMedisRepository;
        this.resepRepository = resepRepository;
        this.obatRepository = obatRepository;
    }

    @Transactional(readOnly = true)
    public List<Janji> antrean(String status) {
        return janjiRepository.findByStatusOrderByTanggalAscJamAsc(status);
    }

    @Transactional(readOnly = true)
    public List<Obat> daftarObat() {
        return obatRepository.findAllByOrderByNamaAsc();
    }

    @Transactional(readOnly = true)
    public Optional<RekamMedis> rekamMedis(Janji janji) {
        return rekamMedisRepository.findByJanjiId(janji.getId());
    }

    @Transactional(readOnly = true)
    public List<Resep> resep(RekamMedis rekamMedis) {
        return resepRepository.findByRekamMedisId(rekamMedis.getId());
    }

    /**
     * Simpan hasil pemeriksaan dalam SATU transaksi: rekam medis, semua resep,
     * dan status janji menjadi selesai. Jika satu langkah gagal, semuanya di-rollback.
     */
    @Transactional
    public RekamMedis simpanPemeriksaan(Janji janji, String keluhan, String diagnosis, String tindakan,
            String catatan, List<ItemResep> daftarResep) {
        if (!Janji.DIJADWALKAN.equals(janji.getStatus())) {
            throw new IllegalArgumentException("Janji ini sudah diperiksa atau dibatalkan.");
        }
        if (rekamMedisRepository.findByJanjiId(janji.getId()).isPresent()) {
            throw new IllegalArgumentException("Rekam medis untuk janji ini sudah ada.");
        }
        RekamMedis rm = rekamMedisRepository.save(new RekamMedis(janji, keluhan, diagnosis, tindakan, catatan));
        for (ItemResep item : daftarResep) {
            if (item.jumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah obat " + item.obat().getNama() + " harus lebih dari 0.");
            }
            resepRepository.save(new Resep(rm, item.obat(), item.jumlah(), item.aturanPakai()));
        }
        janji.selesai();
        janjiRepository.save(janji);
        return rm;
    }
}
