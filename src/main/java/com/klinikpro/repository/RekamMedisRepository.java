package com.klinikpro.repository;

import com.klinikpro.model.RekamMedis;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** MODEL (akses data): rekam medis pasien. */
public interface RekamMedisRepository extends JpaRepository<RekamMedis, Integer> {

    Optional<RekamMedis> findByJanjiId(Integer janjiId);

    /** Rekam medis milik satu pasien, pemeriksaan terbaru di atas. */
    List<RekamMedis> findByJanjiPenggunaIdOrderByJanjiTanggalDescJanjiJamDesc(Integer penggunaId);
}
