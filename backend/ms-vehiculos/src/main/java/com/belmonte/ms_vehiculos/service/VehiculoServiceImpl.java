package com.belmonte.ms_vehiculos.service;

import com.belmonte.ms_vehiculos.dto.VehiculoRequestDTO;
import com.belmonte.ms_vehiculos.dto.VehiculoResponseDTO;
import com.belmonte.ms_vehiculos.exception.RecursoNoEncontradoException;
import com.belmonte.ms_vehiculos.exception.ReglaNegocioException;
import com.belmonte.ms_vehiculos.model.Vehiculo;
import com.belmonte.ms_vehiculos.repository.TipoVehiculoRepository;
import com.belmonte.ms_vehiculos.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehiculoServiceImpl implements VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final TipoVehiculoRepository tipoVehiculoRepository;

    public VehiculoServiceImpl(VehiculoRepository vehiculoRepository, TipoVehiculoRepository tipoVehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
        this.tipoVehiculoRepository = tipoVehiculoRepository;
    }

    @Override
    public VehiculoResponseDTO crear(VehiculoRequestDTO request) {
        if (vehiculoRepository.existsByPatente(request.getPatente())) {
            throw new ReglaNegocioException("La patente " + request.getPatente() + " ya está registrada");
        }
        validarTipo(request.getIdTipoVehiculo());
        Vehiculo vehiculo = new Vehiculo();
        copiarDatos(vehiculo, request);
        vehiculo.setActivo(request.getActivo() != null ? request.getActivo() : true);
        return toResponseDTO(vehiculoRepository.save(vehiculo));
    }

    @Override
    public VehiculoResponseDTO actualizar(Long id, VehiculoRequestDTO request) {
        Vehiculo vehiculo = obtener(id);
        validarTipo(request.getIdTipoVehiculo());
        copiarDatos(vehiculo, request);
        vehiculo.setActivo(request.getActivo() != null ? request.getActivo() : vehiculo.getActivo());
        return toResponseDTO(vehiculoRepository.save(vehiculo));
    }

    @Override
    public void eliminar(Long id) {
        if (!vehiculoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Vehículo con ID " + id + " no encontrado");
        }
        vehiculoRepository.deleteById(id);
    }

    @Override
    public VehiculoResponseDTO buscarPorId(Long id) {
        return toResponseDTO(obtener(id));
    }

    // La usa el QR: el código del auto trae la patente
    @Override
    public VehiculoResponseDTO buscarPorPatente(String patente) {
        Vehiculo vehiculo = vehiculoRepository.findByPatente(patente)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un vehículo con patente " + patente));
        return toResponseDTO(vehiculo);
    }

    // Todos, o solo los de un tipo (?idTipoVehiculo=3 -> camiones), para asignar el tipo pedido
    @Override
    public List<VehiculoResponseDTO> listar(Integer idTipoVehiculo) {
        List<Vehiculo> vehiculos = (idTipoVehiculo != null)
                ? vehiculoRepository.findByIdTipoVehiculo(idTipoVehiculo)
                : vehiculoRepository.findAll();
        return vehiculos.stream().map(this::toResponseDTO).toList();
    }

    private void validarTipo(Integer idTipo) {
        if (!tipoVehiculoRepository.existsById(idTipo)) {
            throw new ReglaNegocioException("El tipo de vehículo " + idTipo + " no existe");
        }
    }

    private void copiarDatos(Vehiculo vehiculo, VehiculoRequestDTO request) {
        vehiculo.setIdTipoVehiculo(request.getIdTipoVehiculo());
        vehiculo.setPatente(request.getPatente());
        vehiculo.setMarca(request.getMarca());
        vehiculo.setModelo(request.getModelo());
        vehiculo.setAnio(request.getAnio());
        vehiculo.setColor(request.getColor());
        vehiculo.setCapacidadPasajeros(request.getCapacidadPasajeros());
    }

    private Vehiculo obtener(Long id) {
        return vehiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo con ID " + id + " no encontrado"));
    }

    private VehiculoResponseDTO toResponseDTO(Vehiculo vehiculo) {
        return new VehiculoResponseDTO(
                vehiculo.getIdVehiculo(),
                vehiculo.getIdTipoVehiculo(),
                vehiculo.getPatente(),
                vehiculo.getMarca(),
                vehiculo.getModelo(),
                vehiculo.getAnio(),
                vehiculo.getColor(),
                vehiculo.getCapacidadPasajeros(),
                vehiculo.getActivo()
        );
    }
}
