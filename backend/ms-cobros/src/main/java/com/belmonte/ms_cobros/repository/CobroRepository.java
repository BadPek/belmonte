package com.belmonte.ms_cobros.repository;

import com.belmonte.ms_cobros.model.Cobro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CobroRepository extends JpaRepository<Cobro, Long> {
    List<Cobro> findByIdEmpresaOrderByPeriodoDesc(Long idEmpresa);
    List<Cobro> findByIdEmpresaAndPeriodo(Long idEmpresa, String periodo);
    List<Cobro> findByPeriodoAndTipoCobroAndEstadoPago(String periodo, String tipoCobro, String estadoPago);
}
