package com.klinikpro.repository;

import com.klinikpro.model.Pembayaran;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** MODEL (akses data): tagihan dan riwayat pembayaran. */
public interface PembayaranRepository extends JpaRepository<Pembayaran, Integer> {

    List<Pembayaran> findByPenggunaIdOrderByTanggalDescIdDesc(Integer penggunaId);

    Optional<Pembayaran> findByJanjiId(Integer janjiId);

    boolean existsByJanjiId(Integer janjiId);
}
