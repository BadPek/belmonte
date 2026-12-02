package com.belmonte.ms_viajes.service;

import com.belmonte.ms_viajes.dto.*;

import java.util.List;

public interface ViajeService {
    ViajeResponseDTO crear(ViajeRequestDTO request);
    ViajeResponseDTO buscarPorId(Long id);
    List<ViajeResponseDTO> listar(Long idSolicitante, Long idConductor, Long idEmpresa, Integer idEstado);
    ViajeResponseDTO asignar(Long id, AsignarRequestDTO request);
    ViajeResponseDTO reasignar(Long id, ReasignarRequestDTO request);
    ViajeResponseDTO liberar(Long id, LiberarRequestDTO request);
    List<ReasignacionResponseDTO> reasignaciones(Long idViaje);
    ViajeResponseDTO cambiarEstado(Long id, CambioEstadoRequestDTO request);
    List<HistorialResponseDTO> historial(Long idViaje);
    IncidenciaResponseDTO registrarIncidencia(Long idViaje, IncidenciaRequestDTO request);
    List<IncidenciaResponseDTO> incidencias(Long idViaje);
}
