package com.example.belmonte.repository

import com.example.belmonte.dao.CobroDao
import com.example.belmonte.model.AsignacionCupo
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CupoResumen
import kotlinx.coroutines.flow.Flow

class CobroRepository(private val cobroDao: CobroDao) {

    fun listarCobros(idEmpresa: Long): Flow<List<Cobro>> =
        cobroDao.cobroListarPorEmpresa(idEmpresa)

    fun resumenCupos(idEmpresa: Long, periodo: String): Flow<List<CupoResumen>> =
        cobroDao.cupoResumenEmpresa(idEmpresa, periodo)

    suspend fun cuposAsignados(idUsuario: Long, idTipo: Int, periodo: String): Int =
        cobroDao.cupoAsignadoUsuario(idUsuario, idTipo, periodo)

    suspend fun obtenerAsignacion(idCobroCupo: Long, idUsuario: Long): AsignacionCupo? =
        cobroDao.asignacionObtener(idCobroCupo, idUsuario)

    suspend fun crearAsignacion(asignacion: AsignacionCupo) =
        cobroDao.asignacionAlmacenar(asignacion)

    suspend fun actualizarAsignacion(asignacion: AsignacionCupo) =
        cobroDao.asignacionActualizar(asignacion)

    fun listarAsignaciones(idCobroCupo: Long): Flow<List<AsignacionCupo>> =
        cobroDao.asignacionListarPorCupo(idCobroCupo)
}