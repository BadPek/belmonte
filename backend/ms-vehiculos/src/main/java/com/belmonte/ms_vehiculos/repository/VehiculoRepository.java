package com.belmonte.ms_vehiculos.repository;

import com.belmonte.ms_vehiculos.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    boolean existsByPatente(String patente);
    Optional<Vehiculo> findByPatente(String patente);
    List<Vehiculo> findByIdTipoVehiculo(Integer idTipoVehiculo);
}
