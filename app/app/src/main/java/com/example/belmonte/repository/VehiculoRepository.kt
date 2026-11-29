package com.example.belmonte.repository

import com.example.belmonte.dao.VehiculoDao
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Vehiculo
import kotlinx.coroutines.flow.Flow

class VehiculoRepository(private val vehiculoDao: VehiculoDao) {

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