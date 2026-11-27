package com.klinikpro.repository;

import com.klinikpro.model.PesananObat;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** MODEL (akses data): pembelian obat. */
public interface PesananObatRepository extends JpaRepository<PesananObat, Integer> {

    /** Semua obat dalam satu pesanan (waktu pesan yang sama). */
    List<PesananObat> findByPenggunaIdAndTanggal(Integer penggunaId, LocalDateTime tanggal);
}
