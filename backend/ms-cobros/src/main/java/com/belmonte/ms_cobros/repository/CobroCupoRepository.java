package com.belmonte.ms_cobros.repository;

import com.belmonte.ms_cobros.model.CobroCupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CobroCupoRepository extends JpaRepository<CobroCupo, Long> {
    List<CobroCupo> findByIdCobro(Long idCobro);
    List<CobroCupo> findByIdCobroIn(List<Long> idsCobro);
    boolean existsByIdCobroAndIdTipoVehiculo(Long idCobro, Integer idTipoVehiculo);
}
