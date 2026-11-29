package com.belmonte.ms_cobros.service;

import com.belmonte.ms_cobros.dto.CobroCupoDTO;
import com.belmonte.ms_cobros.dto.CobroRequestDTO;
import com.belmonte.ms_cobros.dto.CobroResponseDTO;
import com.belmonte.ms_cobros.exception.RecursoNoEncontradoException;
import com.belmonte.ms_cobros.exception.ReglaNegocioException;
import com.belmonte.ms_cobros.model.Cobro;
import com.belmonte.ms_cobros.model.CobroCupo;
import com.belmonte.ms_cobros.repository.CobroCupoRepository;
import com.belmonte.ms_cobros.repository.CobroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CobroServiceImpl implements CobroService {

    private final CobroRepository cobroRepository;
    private final CobroCupoRepository cobroCupoRepository;

    public CobroServiceImpl(CobroRepository cobroRepository, CobroCupoRepository cobroCupoRepository) {
        this.cobroRepository = cobroRepository;
        this.cobroCupoRepository = cobroCupoRepository;
    }

    // Belmonte registra un cobro (queda PENDIENTE hasta que la empresa paga)
    @Override
    public CobroResponseDTO crear(CobroRequestDTO r) {
        Cobro cobro = new Cobro();
        cobro.setIdEmpresa(r.getIdEmpresa());
        cobro.setPeriodo(r.getPeriodo());
        cobro.setTipoCobro(r.getTipoCobro());
        cobro.setMonto(r.getMonto());
        cobro.setEstadoPago("PENDIENTE");
        cobro.setFechaEmision(LocalDate.now());
        return toResponseDTO(cobroRepository.save(cobro));
    }

    // Todos, o los de una empresa (?idEmpresa=1), opcionalmente de un mes (?periodo=2026-12)
    @Override
    public List<CobroResponseDTO> listar(Long idEmpresa, String periodo) {
        List<Cobro> cobros;
        if (idEmpresa != null && periodo != null) {
            cobros = cobroRepository.findByIdEmpresaAndPeriodo(idEmpresa, periodo);
        } else if (idEmpresa != null) {
            cobros = cobroRepository.findByIdEmpresaOrderByPeriodoDesc(idEmpresa);
        } else {
            cobros = cobroRepository.findAll();
        }
        return cobros.stream().map(this::toResponseDTO).toList();
    }

    @Override
    public CobroResponseDTO buscarPorId(Long id) {
        return toResponseDTO(obtener(id));
    }

    // Regla: solo un paquete PAGADO habilita los cupos
    @Override
    public CobroResponseDTO pagar(Long id) {
        Cobro cobro = obtener(id);
        if (!"PENDIENTE".equals(cobro.getEstadoPago())) {
            throw new ReglaNegocioException("Solo se puede pagar un cobro PENDIENTE");
        }
        cobro.setEstadoPago("PAGADO");
        cobro.setFechaPago(LocalDate.now());
        return toResponseDTO(cobroRepository.save(cobro));
    }

    @Override
    public List<CobroCupoDTO> listarCupos(Long idCobro) {
        obtener(idCobro);
        return cobroCupoRepository.findByIdCobro(idCobro).stream().map(this::toCupoDTO).toList();
    }

    // Agrega una línea al paquete (ej. 30 viajes en auto). Una línea por tipo de vehículo.
    @Override
    public CobroCupoDTO agregarCupo(Long idCobro, CobroCupoDTO r) {
        Cobro cobro = obtener(idCobro);
        if (!"PAQUETE".equals(cobro.getTipoCobro())) {
            throw new ReglaNegocioException("Solo los cobros de tipo PAQUETE tienen cupos");
        }
        if (cobroCupoRepository.existsByIdCobroAndIdTipoVehiculo(idCobro, r.getIdTipoVehiculo())) {
            throw new ReglaNegocioException("El paquete ya tiene cupos de ese tipo de vehículo");
        }
        CobroCupo cupo = new CobroCupo();
        cupo.setIdCobro(idCobro);
        cupo.setIdTipoVehiculo(r.getIdTipoVehiculo());
        cupo.setCantidadViajes(r.getCantidadViajes());
        return toCupoDTO(cobroCupoRepository.save(cupo));
    }

    private Cobro obtener(Long id) {
        return cobroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cobro con ID " + id + " no encontrado"));
    }

    private CobroCupoDTO toCupoDTO(CobroCupo c) {
        return new CobroCupoDTO(c.getIdCobroCupo(), c.getIdCobro(), c.getIdTipoVehiculo(), c.getCantidadViajes());
    }

    private CobroResponseDTO toResponseDTO(Cobro c) {
        return new CobroResponseDTO(c.getIdCobro(), c.getIdEmpresa(), c.getPeriodo(), c.getTipoCobro(),
                c.getMonto(), c.getEstadoPago(), c.getFechaEmision(), c.getFechaPago());
    }
}
