package com.belmonte.ms_viajes.service;

import com.belmonte.ms_viajes.client.VehiculoClient;
import com.belmonte.ms_viajes.dto.*;
import com.belmonte.ms_viajes.exception.RecursoNoEncontradoException;
import com.belmonte.ms_viajes.exception.ReglaNegocioException;
import com.belmonte.ms_viajes.model.EstadoViaje;
import com.belmonte.ms_viajes.model.HistorialEstado;
import com.belmonte.ms_viajes.model.HistorialReasignacion;
import com.belmonte.ms_viajes.model.Incidencia;
import com.belmonte.ms_viajes.model.Viaje;
import com.belmonte.ms_viajes.repository.HistorialEstadoRepository;
import com.belmonte.ms_viajes.repository.HistorialReasignacionRepository;
import com.belmonte.ms_viajes.repository.IncidenciaRepository;
import com.belmonte.ms_viajes.repository.ViajeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ViajeServiceImpl implements ViajeService {

    private final ViajeRepository viajeRepository;
    private final HistorialEstadoRepository historialRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final HistorialReasignacionRepository reasignacionRepository;
    private final VehiculoClient vehiculoClient;

    public ViajeServiceImpl(ViajeRepository viajeRepository,
                            HistorialEstadoRepository historialRepository,
                            IncidenciaRepository incidenciaRepository,
                            HistorialReasignacionRepository reasignacionRepository,
                            VehiculoClient vehiculoClient) {
        this.viajeRepository = viajeRepository;
        this.historialRepository = historialRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.reasignacionRepository = reasignacionRepository;
        this.vehiculoClient = vehiculoClient;
    }

    // ---------- CREAR SOLICITUD ----------
    @Override
    @Transactional
    public ViajeResponseDTO crear(ViajeRequestDTO r) {
        validarPasajeros(r.getIdTipoVehiculo(), r.getCantidadPasajeros());
        if (r.getIdTipoVehiculo() == 3 && (r.getDescripcionCarga() == null || r.getDescripcionCarga().isBlank())) {
            throw new ReglaNegocioException("Un viaje en camión necesita la descripción de la carga");
        }
        if (r.getFechaServicio().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha del servicio no puede ser pasada");
        }

        // Integración con ms-vehiculos: km incluidos y valor del km extra del tipo pedido
        TipoVehiculoDTO tipo = vehiculoClient.obtenerTipo(r.getIdTipoVehiculo());

        double distancia = redondear(calcularDistanciaKm(
                r.getLatitudOrigen(), r.getLongitudOrigen(), r.getLatitudDestino(), r.getLongitudDestino()));
        double kmExtra = redondear(Math.max(0, distancia - tipo.getKmIncluidos()));
        int cargoExtra = (int) Math.round(kmExtra * tipo.getValorKmExtra());

        Viaje viaje = new Viaje();
        viaje.setIdSolicitante(r.getIdSolicitante());
        viaje.setIdEmpresa(r.getIdEmpresa());
        viaje.setIdTipoVehiculo(r.getIdTipoVehiculo());
        viaje.setIdEstado(EstadoViaje.PENDIENTE);
        viaje.setNombrePasajero(r.getNombrePasajero());
        viaje.setTelefonoPasajero(r.getTelefonoPasajero());
        viaje.setCantidadPasajeros(r.getCantidadPasajeros());
        viaje.setDescripcionCarga(r.getIdTipoVehiculo() == 3 ? r.getDescripcionCarga() : null);
        viaje.setFechaServicio(r.getFechaServicio());
        viaje.setHoraServicio(r.getHoraServicio());
        viaje.setDireccionOrigen(r.getDireccionOrigen());
        viaje.setLatitudOrigen(r.getLatitudOrigen());
        viaje.setLongitudOrigen(r.getLongitudOrigen());
        viaje.setDireccionDestino(r.getDireccionDestino());
        viaje.setLatitudDestino(r.getLatitudDestino());
        viaje.setLongitudDestino(r.getLongitudDestino());
        viaje.setNumeroVuelo(r.getNumeroVuelo());
        viaje.setObservaciones(r.getObservaciones());
        viaje.setDistanciaKm(distancia);
        viaje.setKmExtra(kmExtra);
        viaje.setCargoExtra(cargoExtra);

        Viaje guardado = viajeRepository.save(viaje);
        registrarHistorial(guardado.getIdViaje(), EstadoViaje.PENDIENTE, r.getIdSolicitante(), "Solicitud creada");
        return toResponseDTO(guardado);
    }

    @Override
    public ViajeResponseDTO buscarPorId(Long id) {
        return toResponseDTO(obtener(id));
    }

    // Un filtro a la vez: ?idSolicitante=3, ?idConductor=6, ?idEmpresa=1 o ?idEstado=1. Sin filtro: todos
    @Override
    public List<ViajeResponseDTO> listar(Long idSolicitante, Long idConductor, Long idEmpresa, Integer idEstado) {
        List<Viaje> viajes;
        if (idSolicitante != null) {
            viajes = viajeRepository.findByIdSolicitanteOrderByFechaServicioDescHoraServicioDesc(idSolicitante);
        } else if (idConductor != null) {
            viajes = viajeRepository.findByIdConductorOrderByFechaServicioAscHoraServicioAsc(idConductor);
        } else if (idEmpresa != null) {
            viajes = viajeRepository.findByIdEmpresaOrderByFechaServicioDescHoraServicioDesc(idEmpresa);
        } else if (idEstado != null) {
            viajes = viajeRepository.findByIdEstadoOrderByFechaServicioAscHoraServicioAsc(idEstado);
        } else {
            viajes = viajeRepository.findAll();
        }
        return viajes.stream().map(this::toResponseDTO).toList();
    }

    // ---------- ASIGNAR / REASIGNAR (admin de Belmonte) ----------
    @Override
    @Transactional
    public ViajeResponseDTO asignar(Long id, AsignarRequestDTO r) {
        Viaje viaje = obtener(id);
        // RN-05: solo se asignan viajes PENDIENTE (para cambiar el conductor se usa /reasignar)
        if (viaje.getIdEstado() != EstadoViaje.PENDIENTE) {
            throw new ReglaNegocioException("El viaje ya no está PENDIENTE (está "
                    + EstadoViaje.codigo(viaje.getIdEstado()) + "). Para cambiar el conductor usa reasignar");
        }

        VehiculoDTO vehiculo = validarVehiculo(viaje, r.getIdVehiculo());

        viaje.setIdConductor(r.getIdConductor());
        viaje.setIdVehiculo(r.getIdVehiculo());
        viaje.setIdEstado(EstadoViaje.ASIGNADO);
        Viaje guardado = viajeRepository.save(viaje);

        String obs = (r.getObservacion() != null && !r.getObservacion().isBlank())
                ? r.getObservacion()
                : "Asignado al vehículo " + vehiculo.getPatente();
        registrarHistorial(id, EstadoViaje.ASIGNADO, r.getIdUsuario(), obs);
        return toResponseDTO(guardado);
    }

    // ---------- REASIGNAR CONDUCTOR (CU-10) ----------
    @Override
    @Transactional
    public ViajeResponseDTO reasignar(Long id, ReasignarRequestDTO r) {
        Viaje viaje = obtener(id);
        if (viaje.getIdEstado() != EstadoViaje.ASIGNADO) {
            throw new ReglaNegocioException("Solo se reasignan viajes ASIGNADO");
        }
        if (r.getIdConductorNuevo().equals(viaje.getIdConductor())) {
            throw new ReglaNegocioException("El conductor nuevo es el mismo que ya tiene el viaje");
        }

        VehiculoDTO vehiculo = validarVehiculo(viaje, r.getIdVehiculo());

        // RN-12: se guarda quién reasignó, a quién y por qué
        HistorialReasignacion h = new HistorialReasignacion();
        h.setIdViaje(id);
        h.setIdConductorAnterior(viaje.getIdConductor());
        h.setIdConductorNuevo(r.getIdConductorNuevo());
        h.setIdAdmin(r.getIdAdmin());
        h.setMotivo(r.getMotivo());
        h.setFechaReasignacion(LocalDateTime.now());
        reasignacionRepository.save(h);

        viaje.setIdConductor(r.getIdConductorNuevo());
        viaje.setIdVehiculo(r.getIdVehiculo());
        Viaje guardado = viajeRepository.save(viaje);

        registrarHistorial(id, EstadoViaje.ASIGNADO, r.getIdAdmin(),
                "Reasignado (vehículo " + vehiculo.getPatente() + "): " + r.getMotivo());
        return toResponseDTO(guardado);
    }

    // ---------- DEVOLVER A PENDIENTE (CU-10 A1: no hay choferes de reemplazo) ----------
    @Override
    @Transactional
    public ViajeResponseDTO liberar(Long id, LiberarRequestDTO r) {
        Viaje viaje = obtener(id);
        if (viaje.getIdEstado() != EstadoViaje.ASIGNADO) {
            throw new ReglaNegocioException("Solo se pueden devolver a pendientes los viajes ASIGNADO");
        }
        viaje.setIdConductor(null);
        viaje.setIdVehiculo(null);
        viaje.setIdEstado(EstadoViaje.PENDIENTE);
        Viaje guardado = viajeRepository.save(viaje);

        // RN-12: queda registrado qué admin lo devolvió y por qué
        registrarHistorial(id, EstadoViaje.PENDIENTE, r.getIdAdmin(), "Devuelto a pendientes: " + r.getMotivo());
        return toResponseDTO(guardado);
    }

    @Override
    public List<ReasignacionResponseDTO> reasignaciones(Long idViaje) {
        obtener(idViaje);
        return reasignacionRepository.findByIdViajeOrderByFechaReasignacionAsc(idViaje).stream()
                .map(h -> new ReasignacionResponseDTO(h.getIdReasignacion(), h.getIdViaje(),
                        h.getIdConductorAnterior(), h.getIdConductorNuevo(), h.getIdAdmin(),
                        h.getMotivo(), h.getFechaReasignacion()))
                .toList();
    }

    // Integración con ms-vehiculos: el vehículo debe ser del tipo pedido y tener capacidad
    private VehiculoDTO validarVehiculo(Viaje viaje, Long idVehiculo) {
        VehiculoDTO vehiculo = vehiculoClient.obtenerVehiculo(idVehiculo);
        if (!vehiculo.getIdTipoVehiculo().equals(viaje.getIdTipoVehiculo())) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.getPatente() + " no es del tipo pedido");
        }
        if (vehiculo.getCapacidadPasajeros() < viaje.getCantidadPasajeros()) {
            throw new ReglaNegocioException("El vehículo " + vehiculo.getPatente() + " no tiene capacidad suficiente");
        }
        return vehiculo;
    }

    // ---------- INICIAR / FINALIZAR / CANCELAR ----------
    @Override
    @Transactional
    public ViajeResponseDTO cambiarEstado(Long id, CambioEstadoRequestDTO r) {
        Viaje viaje = obtener(id);
        int actual = viaje.getIdEstado();
        int nuevo = r.getIdEstado();

        // Flujo permitido: ASIGNADO -> EN_CURSO -> FINALIZADO; CANCELADO solo desde PENDIENTE o ASIGNADO
        boolean valido = switch (nuevo) {
            case EstadoViaje.EN_CURSO -> actual == EstadoViaje.ASIGNADO;
            case EstadoViaje.FINALIZADO -> actual == EstadoViaje.EN_CURSO;
            case EstadoViaje.CANCELADO -> actual == EstadoViaje.PENDIENTE || actual == EstadoViaje.ASIGNADO;
            default -> false;
        };
        if (!valido) {
            throw new ReglaNegocioException("No se puede pasar de " + EstadoViaje.codigo(actual)
                    + " a " + EstadoViaje.codigo(nuevo));
        }

        viaje.setIdEstado(nuevo);
        Viaje guardado = viajeRepository.save(viaje);

        String obs = (r.getObservacion() != null && !r.getObservacion().isBlank())
                ? r.getObservacion()
                : switch (nuevo) {
                    case EstadoViaje.EN_CURSO -> "Conductor inició el viaje";
                    case EstadoViaje.FINALIZADO -> "Viaje finalizado";
                    default -> "Viaje cancelado";
                };
        registrarHistorial(id, nuevo, r.getIdUsuario(), obs);
        return toResponseDTO(guardado);
    }

    @Override
    public List<HistorialResponseDTO> historial(Long idViaje) {
        obtener(idViaje);
        return historialRepository.findByIdViajeOrderByFechaCambioAsc(idViaje).stream()
                .map(h -> new HistorialResponseDTO(h.getIdHistorial(), h.getIdViaje(), h.getIdEstado(),
                        EstadoViaje.codigo(h.getIdEstado()), h.getIdUsuario(), h.getFechaCambio(), h.getObservacion()))
                .toList();
    }

    // ---------- INCIDENCIAS (conductor) ----------
    @Override
    public IncidenciaResponseDTO registrarIncidencia(Long idViaje, IncidenciaRequestDTO r) {
        Viaje viaje = obtener(idViaje);
        if (viaje.getIdEstado() != EstadoViaje.ASIGNADO && viaje.getIdEstado() != EstadoViaje.EN_CURSO) {
            throw new ReglaNegocioException("Solo se reportan incidencias de viajes ASIGNADO o EN_CURSO");
        }
        if (!r.getIdConductor().equals(viaje.getIdConductor())) {
            throw new ReglaNegocioException("Solo el conductor asignado puede reportar incidencias de este viaje");
        }
        Incidencia inc = new Incidencia();
        inc.setIdViaje(idViaje);
        inc.setIdConductor(r.getIdConductor());
        inc.setTipoIncidencia(r.getTipoIncidencia());
        inc.setDescripcion(r.getDescripcion());
        inc.setLatitud(r.getLatitud());
        inc.setLongitud(r.getLongitud());
        inc.setFechaRegistro(LocalDateTime.now());
        return toIncidenciaDTO(incidenciaRepository.save(inc));
    }

    @Override
    public List<IncidenciaResponseDTO> incidencias(Long idViaje) {
        obtener(idViaje);
        return incidenciaRepository.findByIdViajeOrderByFechaRegistroAsc(idViaje).stream()
                .map(this::toIncidenciaDTO).toList();
    }

    // ---------- AUXILIARES ----------

    // Capacidad según el tipo: auto 1-4, van 1-8, camión 0-2 acompañantes
    private void validarPasajeros(Integer idTipo, Integer pasajeros) {
        boolean ok = switch (idTipo) {
            case 1 -> pasajeros >= 1 && pasajeros <= 4;
            case 2 -> pasajeros >= 1 && pasajeros <= 8;
            case 3 -> pasajeros >= 0 && pasajeros <= 2;
            default -> throw new ReglaNegocioException("Tipo de vehículo inválido");
        };
        if (!ok) {
            throw new ReglaNegocioException("Cantidad de pasajeros no válida para el tipo de vehículo");
        }
    }

    private void registrarHistorial(Long idViaje, Integer idEstado, Long idUsuario, String observacion) {
        HistorialEstado h = new HistorialEstado();
        h.setIdViaje(idViaje);
        h.setIdEstado(idEstado);
        h.setIdUsuario(idUsuario);
        h.setFechaCambio(LocalDateTime.now());
        h.setObservacion(observacion);
        historialRepository.save(h);
    }

    // Fórmula de Haversine: distancia en línea recta entre dos coordenadas
    private double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        double radioTierra = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return radioTierra * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    private Viaje obtener(Long id) {
        return viajeRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Viaje con ID " + id + " no encontrado"));
    }

    private IncidenciaResponseDTO toIncidenciaDTO(Incidencia i) {
        return new IncidenciaResponseDTO(i.getIdIncidencia(), i.getIdViaje(), i.getIdConductor(),
                i.getTipoIncidencia(), i.getDescripcion(), i.getLatitud(), i.getLongitud(), i.getFechaRegistro());
    }

    private ViajeResponseDTO toResponseDTO(Viaje v) {
        return new ViajeResponseDTO(
                v.getIdViaje(), v.getIdSolicitante(), v.getIdEmpresa(), v.getIdTipoVehiculo(),
                v.getIdConductor(), v.getIdVehiculo(), v.getIdEstado(), EstadoViaje.codigo(v.getIdEstado()),
                v.getNombrePasajero(), v.getTelefonoPasajero(), v.getCantidadPasajeros(), v.getDescripcionCarga(),
                v.getFechaServicio(), v.getHoraServicio(),
                v.getDireccionOrigen(), v.getLatitudOrigen(), v.getLongitudOrigen(),
                v.getDireccionDestino(), v.getLatitudDestino(), v.getLongitudDestino(),
                v.getNumeroVuelo(), v.getObservaciones(), v.getDistanciaKm(), v.getKmExtra(), v.getCargoExtra()
        );
    }
}
