package com.belmonte.ms_viajes.repository;

import com.belmonte.ms_viajes.model.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByIdViajeOrderByFechaRegistroAsc(Long idViaje);
}
