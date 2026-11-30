package com.example.belmonte.data.repository

import com.example.belmonte.dao.CobroDao
import com.example.belmonte.data.model.AsignacionRequest
import com.example.belmonte.data.model.aEntidad
import com.example.belmonte.data.remote.CobroApi
import com.example.belmonte.data.remote.RetrofitClient
import com.example.belmonte.model.AsignacionCupo
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CupoResumen
import com.example.belmonte.model.Rol
import com.example.belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

class CobroRepository(
    private val cobroDao: CobroDao,
    private val api: CobroApi = RetrofitClient.cobroApi
) {

    // ---------- API -> ROOM ----------

    // Paquetes, líneas y reparto de cupos de la empresa del usuario.
    // Con esto, las consultas de cupos de CobroDao funcionan igual que antes, pero con datos del backend.
    suspend fun sincronizar(usuario: Usuario) {
        val idEmpresa = usuario.idEmpresa ?: return     // admin Belmonte y conductores no tienen cupos

        val cobros = api.listarCobros(idEmpresa).map { it.aEntidad() }
        val idsCobro = cobros.map { it.idCobro }.toSet()

        val lineas = api.listarLineas().map { it.aEntidad() }.filter { it.idCobro in idsCobro }
        val idsLinea = lineas.map { it.idCobroCupo }.toSet()

        val asignaciones = (if (usuario.rol == Rol.SOLICITANTE) api.listarAsignaciones(usuario.idUsuario)
                            else api.listarAsignaciones())
            .map { it.aEntidad() }
            .filter { it.idCobroCupo in idsLinea }

        cobroDao.cobroAlmacenarTodos(cobros)
        cobroDao.cobroBorrarExcepto(cobros.map { it.idCobro })
        cobroDao.cobroCupoAlmacenarTodos(lineas)
        cobroDao.cobroCupoBorrarExcepto(lineas.map { it.idCobroCupo })
        cobroDao.asignacionAlmacenarTodos(asignaciones)
        cobroDao.asignacionBorrarExcepto(asignaciones.map { it.idAsignacion })
    }

    // El admin de empresa reparte cupos: el backend valida que el paquete esté PAGADO y que alcancen
    suspend fun asignarCupos(idCobroCupo: Long, idUsuario: Long, cantidad: Int) {
        val asignacion = api.asignarCupos(AsignacionRequest(idCobroCupo, idUsuario, cantidad))
        cobroDao.asignacionAlmacenar(asignacion.aEntidad())
    }

    // ---------- ROOM ----------

    fun listarCobros(idEmpresa: Long): Flow<List<Cobro>> =
        cobroDao.cobroListarPorEmpresa(idEmpresa)

    fun resumenCupos(idEmpresa: Long, periodo: String): Flow<List<CupoResumen>> =
        cobroDao.cupoResumenEmpresa(idEmpresa, periodo)

    suspend fun cuposAsignados(idUsuario: Long, idTipo: Int, periodo: String): Int =
        cobroDao.cupoAsignadoUsuario(idUsuario, idTipo, periodo)

    fun listarAsignaciones(idCobroCupo: Long): Flow<List<AsignacionCupo>> =
        cobroDao.asignacionListarPorCupo(idCobroCupo)
}
