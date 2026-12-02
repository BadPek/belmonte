package com.belmonte.ms_viajes.service;

import com.belmonte.ms_viajes.client.VehiculoClient;
import com.belmonte.ms_viajes.dto.CambioEstadoRequestDTO;
import com.belmonte.ms_viajes.dto.IncidenciaRequestDTO;
import com.belmonte.ms_viajes.dto.LiberarRequestDTO;
import com.belmonte.ms_viajes.dto.ReasignarRequestDTO;
import com.belmonte.ms_viajes.dto.TipoVehiculoDTO;
import com.belmonte.ms_viajes.dto.ViajeRequestDTO;
import com.belmonte.ms_viajes.dto.ViajeResponseDTO;
import com.belmonte.ms_viajes.exception.ReglaNegocioException;
import com.belmonte.ms_viajes.model.EstadoViaje;
import com.belmonte.ms_viajes.model.HistorialEstado;
import com.belmonte.ms_viajes.model.Viaje;
import com.belmonte.ms_viajes.repository.HistorialEstadoRepository;
import com.belmonte.ms_viajes.repository.HistorialReasignacionRepository;
import com.belmonte.ms_viajes.repository.IncidenciaRepository;
import com.belmonte.ms_viajes.repository.ViajeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Pruebas unitarias de las reglas de negocio de ms-viajes con Mockito.
// Los repositories y el cliente a ms-vehiculos son falsos (@Mock): no se necesita MySQL
// ni tener levantado ms-vehiculos.
@ExtendWith(MockitoExtension.class)
class ViajeServiceImplTest {

    @Mock private ViajeRepository viajeRepository;
    @Mock private HistorialEstadoRepository historialRepository;
    @Mock private IncidenciaRepository incidenciaRepository;
    @Mock private HistorialReasignacionRepository reasignacionRepository;
    @Mock private VehiculoClient vehiculoClient;

    @InjectMocks
    private ViajeServiceImpl viajeService;

    // Solicitud base: Maipú -> Rancagua (como el viaje 107 del script)
    private ViajeRequestDTO solicitud(int idTipo, int pasajeros, String carga) {
        ViajeRequestDTO r = new ViajeRequestDTO();
        r.setIdSolicitante(3L);
        r.setIdEmpresa(1L);
        r.setIdTipoVehiculo(idTipo);
        r.setNombrePasajero("Marcos Díaz");
        r.setCantidadPasajeros(pasajeros);
        r.setDescripcionCarga(carga);
        r.setFechaServicio(LocalDate.now().plusDays(1));
        r.setHoraServicio(LocalTime.of(8, 0));
        r.setDireccionOrigen("Av. Pajaritos 4500, Maipú");
        r.setLatitudOrigen(-33.485);
        r.setLongitudOrigen(-70.755);
        r.setDireccionDestino("Av. Libertador B. O'Higgins 500, Rancagua");
        r.setLatitudDestino(-34.17);
        r.setLongitudDestino(-70.74);
        return r;
    }

    private Viaje viajeEnEstado(int idEstado, Long idConductor) {
        Viaje v = new Viaje();
        v.setIdViaje(102L);
        v.setIdTipoVehiculo(1);
        v.setCantidadPasajeros(1);
        v.setIdEstado(idEstado);
        v.setIdConductor(idConductor);
        return v;
    }

    // ---------- CU-02 ----------

    @Test
    void crear_camionSobreElTope_calculaKmExtraYCargo() {
        TipoVehiculoDTO camion = new TipoVehiculoDTO();
        camion.setIdTipoVehiculo(3);
        camion.setKmIncluidos(60);
        camion.setValorKmExtra(2500);
        when(vehiculoClient.obtenerTipo(3)).thenReturn(camion);
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(inv -> {
            Viaje v = inv.getArgument(0);
            v.setIdViaje(200L);
            return v;
        });

        ViajeResponseDTO creado = viajeService.crear(solicitud(3, 0, "Repuestos (800 kg)"));

        assertEquals("PENDIENTE", creado.getEstado());
        assertTrue(creado.getDistanciaKm() > 60, "Maipú-Rancagua supera los 60 km incluidos");
        assertEquals(creado.getDistanciaKm() - 60, creado.getKmExtra().doubleValue(), 0.01);
        assertEquals(Math.round(creado.getKmExtra() * 2500), creado.getCargoExtra().longValue());
        // Se guarda la primera fila del historial ("Solicitud creada")
        verify(historialRepository).save(any(HistorialEstado.class));
    }

    @Test
    void crear_vanConNuevePasajeros_esRechazado() {
        assertThrows(ReglaNegocioException.class, () -> viajeService.crear(solicitud(2, 9, null)));
        // Ni siquiera llama a ms-vehiculos ni guarda nada
        verifyNoInteractions(vehiculoClient, viajeRepository);
    }

    @Test
    void crear_camionSinDescripcionDeCarga_esRechazado() {
        assertThrows(ReglaNegocioException.class, () -> viajeService.crear(solicitud(3, 1, " ")));
    }

    // ---------- CU-05 / CU-07 ----------

    @Test
    void finalizar_unViajePendiente_noEstaPermitido() {
        when(viajeRepository.findById(102L)).thenReturn(Optional.of(viajeEnEstado(EstadoViaje.PENDIENTE, null)));

        assertThrows(ReglaNegocioException.class, () ->
                viajeService.cambiarEstado(102L, new CambioEstadoRequestDTO(EstadoViaje.FINALIZADO, 6L, null)));
        verify(viajeRepository, never()).save(any());
    }

    @Test
    void iniciar_unViajeAsignado_pasaAEnCurso() {
        when(viajeRepository.findById(102L)).thenReturn(Optional.of(viajeEnEstado(EstadoViaje.ASIGNADO, 6L)));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(inv -> inv.getArgument(0));

        ViajeResponseDTO r = viajeService.cambiarEstado(102L, new CambioEstadoRequestDTO(EstadoViaje.EN_CURSO, 6L, null));

        assertEquals("EN_CURSO", r.getEstado());
        verify(historialRepository).save(any(HistorialEstado.class));
    }

    // ---------- CU-08 ----------

    @Test
    void incidencia_deUnConductorQueNoEsElAsignado_esRechazada() {
        when(viajeRepository.findById(102L)).thenReturn(Optional.of(viajeEnEstado(EstadoViaje.EN_CURSO, 6L)));

        IncidenciaRequestDTO r = new IncidenciaRequestDTO(7L, "COLISION", "Choque leve", null, null);
        assertThrows(ReglaNegocioException.class, () -> viajeService.registrarIncidencia(102L, r));
        verifyNoInteractions(incidenciaRepository);
    }

    // ---------- CU-10 ----------

    @Test
    void reasignar_unViajePendiente_noEstaPermitido() {
        when(viajeRepository.findById(102L)).thenReturn(Optional.of(viajeEnEstado(EstadoViaje.PENDIENTE, null)));

        assertThrows(ReglaNegocioException.class, () ->
                viajeService.reasignar(102L, new ReasignarRequestDTO(7L, 2L, 1L, "Panne mecánica")));
        verifyNoInteractions(reasignacionRepository);
    }

    // CU-10 A1: devolver a PENDIENTE deja el viaje sin conductor y queda en el historial
    @Test
    void liberar_viajeAsignado_vuelveAPendienteSinConductor() {
        Viaje viaje = viajeEnEstado(EstadoViaje.ASIGNADO, 7L);
        when(viajeRepository.findById(102L)).thenReturn(Optional.of(viaje));
        when(viajeRepository.save(any(Viaje.class))).thenAnswer(inv -> inv.getArgument(0));

        viajeService.liberar(102L, new LiberarRequestDTO(1L, "Sin choferes disponibles"));

        assertEquals(EstadoViaje.PENDIENTE, viaje.getIdEstado());
        assertEquals(null, viaje.getIdConductor());
        verify(historialRepository).save(any(HistorialEstado.class));
    }

    @Test
    void liberar_viajeEnCurso_noSePuede() {
        when(viajeRepository.findById(102L)).thenReturn(Optional.of(viajeEnEstado(EstadoViaje.EN_CURSO, 7L)));

        assertThrows(ReglaNegocioException.class, () ->
                viajeService.liberar(102L, new LiberarRequestDTO(1L, "motivo")));
    }
}
