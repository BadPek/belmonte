package com.belmonte.ms_viajes.repository;

import com.belmonte.ms_viajes.model.HistorialReasignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialReasignacionRepository extends JpaRepository<HistorialReasignacion, Long> {
    List<HistorialReasignacion> findByIdViajeOrderByFechaReasignacionAsc(Long idViaje);
}
