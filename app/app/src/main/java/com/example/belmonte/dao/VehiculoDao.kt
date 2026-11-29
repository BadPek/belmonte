package com.example.belmonte.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Vehiculo
import kotlinx.coroutines.flow.Flow

@Dao
interface VehiculoDao {

    // ---------- TIPOS DE VEHÍCULO (Auto, Van, Camión) ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun tipoAlmacenarTodos(tipos: List<TipoVehiculo>)

    @Query("SELECT * FROM tipos_vehiculo")
    fun tipoListar(): Flow<List<TipoVehiculo>>

    @Query("SELECT * FROM tipos_vehiculo WHERE idTipoVehiculo = :id")
    suspend fun tipoObtener(id: Int): TipoVehiculo?

    // ---------- VEHÍCULOS (la flota de Belmonte) ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun vehiculoAlmacenarTodos(vehiculos: List<Vehiculo>)

    @Query("DELETE FROM vehiculos WHERE idVehiculo NOT IN (:ids)")
    suspend fun vehiculoBorrarExcepto(ids: List<Long>)

    // Para asignar: solo vehículos del tipo que pidió el cliente
    @Query("SELECT * FROM vehiculos WHERE idTipoVehiculo = :idTipo")
    fun vehiculoListarPorTipo(idTipo: Int): Flow<List<Vehiculo>>

    @Query("SELECT * FROM vehiculos WHERE idVehiculo = :id")
    suspend fun vehiculoObtener(id: Long): Vehiculo?

    // Para el QR: el código escaneado trae la patente
    @Query("SELECT * FROM vehiculos WHERE patente = :patente LIMIT 1")
    suspend fun vehiculoBuscarPorPatente(patente: String): Vehiculo?
}