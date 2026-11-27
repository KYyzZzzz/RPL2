package com.klinikpro.repository;

import com.klinikpro.model.Obat;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** MODEL (akses data): katalog obat. */
public interface ObatRepository extends JpaRepository<Obat, Integer> {

    List<Obat> findAllByOrderByNamaAsc();
}
