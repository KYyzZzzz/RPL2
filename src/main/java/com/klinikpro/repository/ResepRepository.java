package com.klinikpro.repository;

import com.klinikpro.model.Resep;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** MODEL (akses data): resep obat dari dokter. */
public interface ResepRepository extends JpaRepository<Resep, Integer> {

    List<Resep> findByRekamMedisId(Integer rekamMedisId);
}
