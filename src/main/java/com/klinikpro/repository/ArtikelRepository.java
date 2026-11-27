package com.klinikpro.repository;

import com.klinikpro.model.Artikel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** MODEL (akses data): artikel kesehatan. */
public interface ArtikelRepository extends JpaRepository<Artikel, Integer> {

    /** Artikel unggulan di atas, lalu dari yang terbaru. */
    List<Artikel> findAllByOrderByUnggulanDescTanggalDesc();
}
