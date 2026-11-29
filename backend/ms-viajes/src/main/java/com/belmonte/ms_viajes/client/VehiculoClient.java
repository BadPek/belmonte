package com.belmonte.ms_viajes.client;

import com.belmonte.ms_viajes.dto.TipoVehiculoDTO;
import com.belmonte.ms_viajes.dto.VehiculoDTO;
import com.belmonte.ms_viajes.exception.ReglaNegocioException;
import com.belmonte.ms_viajes.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// Comunicación entre microservicios: ms-viajes le pregunta datos a ms-vehiculos por HTTP
@Component
public class VehiculoClient {

    private final RestClient restClient;

    public VehiculoClient(@Value("${servicios.vehiculos.url}") String vehiculosUrl) {
        this.restClient = RestClient.builder().baseUrl(vehiculosUrl).build();
    }

    // Km incluidos y valor del km extra del tipo pedido (para calcular el cargo extra)
    public TipoVehiculoDTO obtenerTipo(Integer idTipoVehiculo) {
        try {
            return restClient.get()
                    .uri("/api/v1/tipos-vehiculo/{id}", idTipoVehiculo)
                    .retrieve()
                    .body(TipoVehiculoDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ReglaNegocioException("El tipo de vehículo " + idTipoVehiculo + " no existe");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("No se pudo consultar ms-vehiculos");
        }
    }

    // Datos del vehículo (para validar tipo y capacidad al asignar)
    public VehiculoDTO obtenerVehiculo(Long idVehiculo) {
        try {
            return restClient.get()
                    .uri("/api/v1/vehiculos/{id}", idVehiculo)
                    .retrieve()
                    .body(VehiculoDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ReglaNegocioException("El vehículo " + idVehiculo + " no existe");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("No se pudo consultar ms-vehiculos");
        }
    }
}
