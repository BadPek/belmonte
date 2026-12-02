package com.example.belmonte.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.OperacionPendiente
import com.example.belmonte.model.Viaje
import kotlinx.coroutines.flow.Flow

@Dao
interface ViajeDao {

    // ---------- VIAJES ----------
    // Copia local de lo que devuelve el backend. REPLACE = si el idViaje ya existe, lo actualiza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun viajeAlmacenar(viaje: Viaje)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun viajeAlmacenarTodos(viajes: List<Viaje>)

    // Borra los viajes que ya no vienen del backend (ej: se le reasignaron a otro conductor)
    @Query("DELETE FROM viajes WHERE idViaje NOT IN (:ids)")
    suspend fun viajeBorrarExcepto(ids: List<Long>)

    @Query("SELECT * FROM viajes WHERE idViaje = :id")
    suspend fun viajeObtener(id: Long): Viaje?

    // "Mis viajes" del solicitante, los más nuevos primero
    @Query("SELECT * FROM viajes WHERE idSolicitante = :idUsuario ORDER BY fechaServicio DESC, horaServicio DESC")
    fun viajeListarPorSolicitante(idUsuario: Long): Flow<List<Viaje>>

    // Viajes asignados a un conductor
    @Query("SELECT * FROM viajes WHERE idConductor = :idConductor ORDER BY fechaServicio, horaServicio")
    fun viajeListarPorConductor(idConductor: Long): Flow<List<Viaje>>

    // Para el admin Belmonte: ej. todos los PENDIENTE
    @Query("SELECT * FROM viajes WHERE estado = :estado ORDER BY fechaServicio, horaServicio")
    fun viajeListarPorEstado(estado: String): Flow<List<Viaje>>

    // Para el admin de empresa: viajes de su empresa
    @Query("SELECT * FROM viajes WHERE idEmpresa = :idEmpresa ORDER BY fechaServicio DESC")
    fun viajeListarPorEmpresa(idEmpresa: Long): Flow<List<Viaje>>

    // Cuántos cupos usó un trabajador de un tipo en el mes (los cancelados no cuentan)
    @Query("""
        SELECT COUNT(*) FROM viajes
        WHERE idSolicitante = :idUsuario
          AND idTipoVehiculo = :idTipo
          AND estado != 'CANCELADO'
          AND fechaServicio LIKE :periodo || '%'
    """)
    suspend fun viajeContarUsados(idUsuario: Long, idTipo: Int, periodo: String): Int

    // ---------- HISTORIAL DE ESTADOS ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun historialAlmacenarTodos(historial: List<HistorialEstado>)

    @Query("DELETE FROM historial_estados WHERE idViaje = :idViaje")
    suspend fun historialBorrarDeViaje(idViaje: Long)

    @Query("SELECT * FROM historial_estados WHERE idViaje = :idViaje ORDER BY fechaCambio")
    fun historialListar(idViaje: Long): Flow<List<HistorialEstado>>

    // ---------- INCIDENCIAS ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun incidenciaAlmacenar(incidencia: Incidencia)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun incidenciaAlmacenarTodos(incidencias: List<Incidencia>)

    @Query("SELECT * FROM incidencias WHERE idViaje = :idViaje")
    fun incidenciaListar(idViaje: Long): Flow<List<Incidencia>>

    @Query("DELETE FROM incidencias WHERE idIncidencia = :id")
    suspend fun incidenciaBorrar(id: Long)

    // ---------- OPERACIONES SIN SEÑAL (CU-05 A1 / CU-08 A1) ----------
    @Insert
    suspend fun pendienteGuardar(operacion: OperacionPendiente)

    // En el mismo orden en que se hicieron (ej: iniciar antes que finalizar)
    @Query("SELECT * FROM operaciones_pendientes ORDER BY id")
    suspend fun pendienteListar(): List<OperacionPendiente>

    @Query("DELETE FROM operaciones_pendientes WHERE id = :id")
    suspend fun pendienteBorrar(id: Long)

    @Query("SELECT COUNT(*) FROM operaciones_pendientes")
    fun pendienteContar(): Flow<Int>
}