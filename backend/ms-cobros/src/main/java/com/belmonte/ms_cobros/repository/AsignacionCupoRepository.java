package com.belmonte.ms_cobros.repository;

import com.belmonte.ms_cobros.model.AsignacionCupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AsignacionCupoRepository extends JpaRepository<AsignacionCupo, Long> {

    Optional<AsignacionCupo> findByIdCobroCupoAndIdUsuario(Long idCobroCupo, Long idUsuario);

    List<AsignacionCupo> findByIdUsuario(Long idUsuario);

    List<AsignacionCupo> findByIdCobroCupoIn(List<Long> idsCobroCupo);

    // Cuántos cupos de una línea del paquete ya se repartieron (JPQL)
    @Query("SELECT COALESCE(SUM(a.cantidadViajes), 0) FROM AsignacionCupo a WHERE a.idCobroCupo = :idCobroCupo")
    Integer sumarRepartidos(@Param("idCobroCupo") Long idCobroCupo);
}
