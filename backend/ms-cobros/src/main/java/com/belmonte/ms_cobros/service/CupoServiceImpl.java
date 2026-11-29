package com.belmonte.ms_cobros.service;

import com.belmonte.ms_cobros.dto.*;
import com.belmonte.ms_cobros.exception.RecursoNoEncontradoException;
import com.belmonte.ms_cobros.exception.ReglaNegocioException;
import com.belmonte.ms_cobros.model.AsignacionCupo;
import com.belmonte.ms_cobros.model.Cobro;
import com.belmonte.ms_cobros.model.CobroCupo;
import com.belmonte.ms_cobros.repository.AsignacionCupoRepository;
import com.belmonte.ms_cobros.repository.CobroCupoRepository;
import com.belmonte.ms_cobros.repository.CobroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class CupoServiceImpl implements CupoService {

    private final CobroRepository cobroRepository;
    private final CobroCupoRepository cobroCupoRepository;
    private final AsignacionCupoRepository asignacionRepository;

    public CupoServiceImpl(CobroRepository cobroRepository,
                           CobroCupoRepository cobroCupoRepository,
                           AsignacionCupoRepository asignacionRepository) {
        this.cobroRepository = cobroRepository;
        this.cobroCupoRepository = cobroCupoRepository;
        this.asignacionRepository = asignacionRepository;
    }

    // Todas las líneas de todos los paquetes (la app las copia a Room)
    @Override
    public List<CobroCupoDTO> listarLineas() {
        return cobroCupoRepository.findAll().stream()
                .map(c -> new CobroCupoDTO(c.getIdCobroCupo(), c.getIdCobro(), c.getIdTipoVehiculo(), c.getCantidadViajes()))
                .toList();
    }

    // Pantalla del admin de empresa: por tipo, contratados / repartidos / por repartir
    @Override
    public List<CupoResumenDTO> resumenEmpresa(Long idEmpresa, String periodo) {
        List<CupoResumenDTO> resumen = new ArrayList<>();
        for (Cobro cobro : paquetesPagados(idEmpresa, periodo)) {
            for (CobroCupo linea : cobroCupoRepository.findByIdCobro(cobro.getIdCobro())) {
                int repartidos = asignacionRepository.sumarRepartidos(linea.getIdCobroCupo());
                resumen.add(new CupoResumenDTO(linea.getIdCobroCupo(), linea.getIdTipoVehiculo(),
                        linea.getCantidadViajes(), repartidos, linea.getCantidadViajes() - repartidos));
            }
        }
        return resumen;
    }

    // Cuántos cupos de cada tipo tiene un trabajador en el mes (solo de paquetes pagados)
    @Override
    public List<CupoUsuarioDTO> cuposUsuario(Long idUsuario, String periodo) {
        List<Long> idsCobro = cobroRepository.findByPeriodoAndTipoCobroAndEstadoPago(periodo, "PAQUETE", "PAGADO")
                .stream().map(Cobro::getIdCobro).toList();
        Map<Long, Integer> tipoPorLinea = new HashMap<>();
        for (CobroCupo linea : cobroCupoRepository.findByIdCobroIn(idsCobro)) {
            tipoPorLinea.put(linea.getIdCobroCupo(), linea.getIdTipoVehiculo());
        }

        Map<Integer, Integer> totalPorTipo = new TreeMap<>();
        for (AsignacionCupo a : asignacionRepository.findByIdUsuario(idUsuario)) {
            Integer tipo = tipoPorLinea.get(a.getIdCobroCupo());
            if (tipo != null) {
                totalPorTipo.merge(tipo, a.getCantidadViajes(), Integer::sum);
            }
        }
        return totalPorTipo.entrySet().stream()
                .map(e -> new CupoUsuarioDTO(e.getKey(), e.getValue()))
                .toList();
    }

    // Todas las asignaciones, o las de un trabajador (?idUsuario=3)
    @Override
    public List<AsignacionResponseDTO> listarAsignaciones(Long idUsuario) {
        List<AsignacionCupo> lista = (idUsuario != null)
                ? asignacionRepository.findByIdUsuario(idUsuario)
                : asignacionRepository.findAll();
        return lista.stream().map(this::toResponseDTO).toList();
    }

    // El admin de empresa reparte cupos. Si el trabajador ya tenía de esa línea, se suman.
    @Override
    public AsignacionResponseDTO asignar(AsignacionRequestDTO r) {
        CobroCupo linea = cobroCupoRepository.findById(r.getIdCobroCupo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Línea de paquete " + r.getIdCobroCupo() + " no encontrada"));
        Cobro cobro = cobroRepository.findById(linea.getIdCobro())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cobro " + linea.getIdCobro() + " no encontrado"));
        if (!"PAGADO".equals(cobro.getEstadoPago())) {
            throw new ReglaNegocioException("El paquete no está pagado: sus cupos no se pueden repartir");
        }

        int disponibles = linea.getCantidadViajes() - asignacionRepository.sumarRepartidos(linea.getIdCobroCupo());
        if (r.getCantidadViajes() > disponibles) {
            throw new ReglaNegocioException("Solo quedan " + disponibles + " cupos por repartir");
        }

        AsignacionCupo asignacion = asignacionRepository
                .findByIdCobroCupoAndIdUsuario(r.getIdCobroCupo(), r.getIdUsuario())
                .orElseGet(() -> {
                    AsignacionCupo nueva = new AsignacionCupo();
                    nueva.setIdCobroCupo(r.getIdCobroCupo());
                    nueva.setIdUsuario(r.getIdUsuario());
                    nueva.setCantidadViajes(0);
                    return nueva;
                });
        asignacion.setCantidadViajes(asignacion.getCantidadViajes() + r.getCantidadViajes());
        asignacion.setFechaAsignacion(LocalDateTime.now());
        return toResponseDTO(asignacionRepository.save(asignacion));
    }

    private List<Cobro> paquetesPagados(Long idEmpresa, String periodo) {
        return cobroRepository.findByIdEmpresaAndPeriodo(idEmpresa, periodo).stream()
                .filter(c -> "PAQUETE".equals(c.getTipoCobro()) && "PAGADO".equals(c.getEstadoPago()))
                .toList();
    }

    private AsignacionResponseDTO toResponseDTO(AsignacionCupo a) {
        return new AsignacionResponseDTO(a.getIdAsignacion(), a.getIdCobroCupo(), a.getIdUsuario(),
                a.getCantidadViajes(), a.getFechaAsignacion());
    }
}
