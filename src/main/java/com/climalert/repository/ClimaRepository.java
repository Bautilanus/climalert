package com.climalert.repository;

import com.climalert.model.Clima;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClimaRepository extends JpaRepository<Clima, Long> {

    // Ultima medicion registrada (util para el analisis de alertas).
    Optional<Clima> findTopByOrderByFechaDesc();
}
