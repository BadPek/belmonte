package com.belmonte.ms_vehiculos.service;

import com.belmonte.ms_vehiculos.dto.TipoVehiculoResponseDTO;
import com.belmonte.ms_vehiculos.exception.RecursoNoEncontradoException;
import com.belmonte.ms_vehiculos.model.TipoVehiculo;
import com.belmonte.ms_vehiculos.repository.TipoVehiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TipoVehiculoServiceImpl implements TipoVehiculoService {

    private final TipoVehiculoRepository tipoVehiculoRepository;

    public TipoVehiculoServiceImpl(TipoVehiculoRepository tipoVehiculoRepository) {
        this.tipoVehiculoRepository = tipoVehiculoRepository;
    }

    @Override
    public List<TipoVehiculoResponseDTO> listarTodos() {
        return tipoVehiculoRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    // ms-viajes llama a este endpoint para saber los km incluidos y el valor del km extra
    @Override
    public TipoVehiculoResponseDTO buscarPorId(Integer id) {
        TipoVehiculo tipo = tipoVehiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de vehículo " + id + " no encontrado"));
        return toResponseDTO(tipo);
    }

    private TipoVehiculoResponseDTO toResponseDTO(TipoVehiculo t) {
        return new TipoVehiculoResponseDTO(t.getIdTipoVehiculo(), t.getCodigo(), t.getNombre(),
                t.getDescripcion(), t.getKmIncluidos(), t.getValorKmExtra(), t.getActivo());
    }
}
