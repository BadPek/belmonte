package com.example.belmonte.data.repository

import com.example.belmonte.dao.ViajeDao
import com.example.belmonte.data.model.AsignarRequest
import com.example.belmonte.data.model.CambioEstadoRequest
import com.example.belmonte.data.model.IncidenciaRequest
import com.example.belmonte.data.model.LiberarRequest
import com.example.belmonte.data.model.ReasignarRequest
import com.example.belmonte.data.model.ViajeRequest
import com.example.belmonte.data.model.aEntidad
import com.example.belmonte.data.remote.RetrofitClient
import com.example.belmonte.data.remote.ViajeApi
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Rol
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// Patrón: cada escritura va PRIMERO al backend; lo que responde se guarda en Room.
// Las pantallas observan Room (Flow), así se actualizan solas y funcionan sin conexión.
class ViajeRepository(
    private val viajeDao: ViajeDao,
    private val api: ViajeApi = RetrofitClient.viajeApi
) {

    // ---------- API -> ROOM ----------

    // Baja SOLO los viajes que este usuario puede ver (RN-06: el chofer solo ve los suyos)
    suspend fun sincronizar(usuario: Usuario) {
        val lista = when (usuario.rol) {
            Rol.CONDUCTOR -> api.listar(idConductor = usuario.idUsuario)        // CU-04
            Rol.SOLICITANTE -> api.listar(idSolicitante = usuario.idUsuario)
            Rol.ADMIN_EMPRESA -> api.listar(idEmpresa = usuario.idEmpresa)
            else -> api.listar()                                                // admin Belmonte: todos
        }.map { it.aEntidad() }

        viajeDao.viajeAlmacenarTodos(lista)
        viajeDao.viajeBorrarExcepto(lista.map { it.idViaje })
    }

    // CU-09: estado actualizado de un viaje
    suspend fun sincronizarViaje(id: Long): Viaje {
        val viaje = api.obtener(id).aEntidad()
        viajeDao.viajeAlmacenar(viaje)
        return viaje
    }

    suspend fun sincronizarHistorial(idViaje: Long) {
        val lista = api.historial(idViaje).map { it.aEntidad() }
        viajeDao.historialBorrarDeViaje(idViaje)
        viajeDao.historialAlmacenarTodos(lista)
    }

    suspend fun sincronizarIncidencias(idViaje: Long) {
        viajeDao.incidenciaAlmacenarTodos(api.incidencias(idViaje).map { it.aEntidad() })
    }

    // CU-02: POST /api/v1/viajes
    suspend fun crear(request: ViajeRequest): Viaje =
        guardar(api.crear(request).aEntidad())

    // CU-03
    suspend fun asignar(idViaje: Long, request: AsignarRequest): Viaje =
        guardar(api.asignar(idViaje, request).aEntidad())

    // CU-10
    suspend fun liberar(idViaje: Long, request: LiberarRequest): Viaje =
        guardar(api.liberar(idViaje, request).aEntidad())

    suspend fun reasignar(idViaje: Long, request: ReasignarRequest): Viaje =
        guardar(api.reasignar(idViaje, request).aEntidad())

    // CU-05 (3 = EN_CURSO), CU-07 (4 = FINALIZADO), cancelar (5)
    suspend fun cambiarEstado(idViaje: Long, idEstado: Int, idUsuario: Long, observacion: String?): Viaje =
        guardar(api.cambiarEstado(idViaje, CambioEstadoRequest(idEstado, idUsuario, observacion)).aEntidad())

    // CU-08
    suspend fun reportarIncidencia(idViaje: Long, request: IncidenciaRequest) {
        viajeDao.incidenciaAlmacenar(api.reportarIncidencia(idViaje, request).aEntidad())
    }

    private suspend fun guardar(viaje: Viaje): Viaje {
        viajeDao.viajeAlmacenar(viaje)
        return viaje
    }

    // ---------- ROOM ----------

    suspend fun obtenerViaje(id: Long): Viaje? =
        viajeDao.viajeObtener(id)

    fun listarPorSolicitante(idUsuario: Long): Flow<List<Viaje>> =
        viajeDao.viajeListarPorSolicitante(idUsuario)

    fun listarPorConductor(idConductor: Long): Flow<List<Viaje>> =
        viajeDao.viajeListarPorConductor(idConductor)

    // Lectura única (no Flow) de los viajes ASIGNADO del conductor, para la notificación
    suspend fun listarAsignadosDeConductor(idConductor: Long): List<Viaje> =
        viajeDao.viajeListarPorConductor(idConductor).first().filter { it.estado == EstadoViaje.ASIGNADO }

    fun listarPorEstado(estado: String): Flow<List<Viaje>> =
        viajeDao.viajeListarPorEstado(estado)

    fun listarPorEmpresa(idEmpresa: Long): Flow<List<Viaje>> =
        viajeDao.viajeListarPorEmpresa(idEmpresa)

    suspend fun contarUsados(idUsuario: Long, idTipo: Int, periodo: String): Int =
        viajeDao.viajeContarUsados(idUsuario, idTipo, periodo)

    fun listarHistorial(idViaje: Long): Flow<List<HistorialEstado>> =
        viajeDao.historialListar(idViaje)

    fun listarIncidencias(idViaje: Long): Flow<List<Incidencia>> =
        viajeDao.incidenciaListar(idViaje)
}
