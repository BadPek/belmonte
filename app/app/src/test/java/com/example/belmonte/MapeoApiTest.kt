package com.example.belmonte

import com.example.belmonte.data.model.HistorialDto
import com.example.belmonte.data.model.UsuarioDto
import com.example.belmonte.data.model.ViajeDto
import com.example.belmonte.data.model.aEntidad
import com.example.belmonte.data.remote.ApiError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

// Pruebas unitarias de la capa de datos: lo que llega del backend (DTO) se convierte bien a Room
class MapeoApiTest {

    private fun viajeDto(hora: String?, estado: String?, idConductor: Long?) = ViajeDto(
        idViaje = 101, idSolicitante = 3, idEmpresa = 1, idTipoVehiculo = 1,
        idConductor = idConductor, idVehiculo = null, idEstado = 1, estado = estado,
        nombrePasajero = "Andrea Lagos", telefonoPasajero = null, cantidadPasajeros = 1,
        descripcionCarga = null, fechaServicio = "2026-12-05", horaServicio = hora,
        direccionOrigen = "Origen", latitudOrigen = -33.41, longitudOrigen = -70.59,
        direccionDestino = "Destino", latitudDestino = -33.39, longitudDestino = -70.79,
        numeroVuelo = "LA452", observaciones = null, distanciaKm = 18.34, kmExtra = 0.0, cargoExtra = 0
    )

    @Test
    fun viaje_horaDelBackendQuedaEnFormatoHHmm() {
        val viaje = viajeDto("07:30:00", "PENDIENTE", null).aEntidad()
        assertEquals("07:30", viaje.horaServicio)
        assertEquals("PENDIENTE", viaje.estado)
        assertNull(viaje.idConductor)          // RN-11: pendiente = sin conductor
    }

    @Test
    fun viaje_camposNullNoRompenLaApp() {
        val viaje = viajeDto(null, null, null).aEntidad()
        assertEquals("", viaje.horaServicio)
        assertEquals("", viaje.estado)
    }

    @Test
    fun historial_fechaIsoSeMuestraLegible() {
        val h = HistorialDto(1, 101, "ASIGNADO", 1, "2026-12-01T10:15:42", null).aEntidad()
        assertEquals("2026-12-01 10:15", h.fechaCambio)
    }

    @Test
    fun usuario_laContrasenaNuncaSeGuardaEnRoom() {
        val dto = UsuarioDto(3, 3, "ROLE_SOLICITANTE", 1, "16473920-1", "Daniela", "Muñoz Pino",
            "daniela.munoz@andessur.test", "+56900000003", true)
        val usuario = dto.aEntidad()
        assertEquals("", usuario.password)
        assertEquals("ROLE_SOLICITANTE", usuario.rol)
        assertEquals(1L, usuario.idEmpresa)
    }

    @Test
    fun error_sinConexionMuestraMensajeDelCasoDeUso() {
        val e = IOException("Failed to connect to /10.0.2.2:8080")
        assertTrue(ApiError.esSinConexion(e))
        assertEquals("Sin conexión al servidor central", ApiError.mensaje(e))
    }
}
