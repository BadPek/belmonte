package com.belmonte.ms_viajes.repository;

import com.belmonte.ms_viajes.model.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {
    List<HistorialEstado> findByIdViajeOrderByFechaCambioAsc(Long idViaje);
}
