package com.example.belmonte.data.repository

import com.example.belmonte.dao.VehiculoDao
import com.example.belmonte.data.model.aEntidad
import com.example.belmonte.data.remote.RetrofitClient
import com.example.belmonte.data.remote.VehiculoApi
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Vehiculo
import kotlinx.coroutines.flow.Flow

class VehiculoRepository(
    private val vehiculoDao: VehiculoDao,
    private val api: VehiculoApi = RetrofitClient.vehiculoApi
) {

    // ---------- API -> ROOM ----------
    suspend fun sincronizar() {
        vehiculoDao.tipoAlmacenarTodos(api.listarTipos().map { it.aEntidad() })

        val vehiculos = api.listarVehiculos().map { it.aEntidad() }
        vehiculoDao.vehiculoAlmacenarTodos(vehiculos)
        vehiculoDao.vehiculoBorrarExcepto(vehiculos.map { it.idVehiculo })
    }

    // ---------- ROOM ----------
    fun listarTipos(): Flow<List<TipoVehiculo>> =
        vehiculoDao.tipoListar()

    suspend fun obtenerTipo(id: Int): TipoVehiculo? =
        vehiculoDao.tipoObtener(id)

    fun listarPorTipo(idTipo: Int): Flow<List<Vehiculo>> =
        vehiculoDao.vehiculoListarPorTipo(idTipo)

    suspend fun obtenerVehiculo(id: Long): Vehiculo? =
        vehiculoDao.vehiculoObtener(id)

    suspend fun buscarPorPatente(patente: String): Vehiculo? =
        vehiculoDao.vehiculoBuscarPorPatente(patente)
}
