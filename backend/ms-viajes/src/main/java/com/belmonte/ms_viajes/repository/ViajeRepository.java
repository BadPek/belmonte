package com.belmonte.ms_viajes.repository;

import com.belmonte.ms_viajes.model.Viaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ViajeRepository extends JpaRepository<Viaje, Long> {
    // "Mis viajes" del solicitante, los más nuevos primero
    List<Viaje> findByIdSolicitanteOrderByFechaServicioDescHoraServicioDesc(Long idSolicitante);
    // Viajes de un conductor, en orden de realización
    List<Viaje> findByIdConductorOrderByFechaServicioAscHoraServicioAsc(Long idConductor);
    // Todos los viajes de una empresa (admin de empresa)
    List<Viaje> findByIdEmpresaOrderByFechaServicioDescHoraServicioDesc(Long idEmpresa);
    // Por estado (ej. PENDIENTE para el admin de Belmonte)
    List<Viaje> findByIdEstadoOrderByFechaServicioAscHoraServicioAsc(Integer idEstado);
}
