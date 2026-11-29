package com.example.belmonte.repository

import com.example.belmonte.dao.ViajeDao
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Viaje
import kotlinx.coroutines.flow.Flow

class ViajeRepository(private val viajeDao: ViajeDao) {

    suspend fun crearViaje(viaje: Viaje): Long =
        viajeDao.viajeAlmacenar(viaje)

    suspend fun actualizarViaje(viaje: Viaje) =
        viajeDao.viajeActualizar(viaje)

    suspend fun obtenerViaje(id: Long): Viaje? =
        viajeDao.viajeObtener(id)

    fun listarPorSolicitante(idUsuario: Long): Flow<List<Viaje>> =
        viajeDao.viajeListarPorSolicitante(idUsuario)

    fun listarPorConductor(idConductor: Long): Flow<List<Viaje>> =
        viajeDao.viajeListarPorConductor(idConductor)

    fun listarPorEstado(estado: String): Flow<List<Viaje>> =
        viajeDao.viajeListarPorEstado(estado)

    fun listarPorEmpresa(idEmpresa: Long): Flow<List<Viaje>> =
        viajeDao.viajeListarPorEmpresa(idEmpresa)

    suspend fun contarUsados(idUsuario: Long, idTipo: Int, periodo: String): Int =
        viajeDao.viajeContarUsados(idUsuario, idTipo, periodo)

    suspend fun registrarEstado(historial: HistorialEstado) =
        viajeDao.historialAlmacenar(historial)

    fun listarHistorial(idViaje: Long): Flow<List<HistorialEstado>> =
        viajeDao.historialListar(idViaje)

    suspend fun registrarIncidencia(incidencia: Incidencia) =
        viajeDao.incidenciaAlmacenar(incidencia)

    fun listarIncidencias(idViaje: Long): Flow<List<Incidencia>> =
        viajeDao.incidenciaListar(idViaje)
}