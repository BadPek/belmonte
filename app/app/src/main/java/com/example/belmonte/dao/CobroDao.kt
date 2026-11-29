package com.example.belmonte.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.belmonte.model.AsignacionCupo
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CobroCupo
import com.example.belmonte.model.CupoResumen
import kotlinx.coroutines.flow.Flow

@Dao
interface CobroDao {

    // ---------- COBROS (lo que Belmonte le cobra a la empresa) ----------
    @Insert
    suspend fun cobroAlmacenarTodos(cobros: List<Cobro>)

    @Query("SELECT * FROM cobros WHERE idEmpresa = :idEmpresa ORDER BY periodo DESC")
    fun cobroListarPorEmpresa(idEmpresa: Long): Flow<List<Cobro>>

    // ---------- COBRO_CUPOS (qué incluye cada paquete: 30 auto, 20 van...) ----------
    @Insert
    suspend fun cobroCupoAlmacenarTodos(cobroCupos: List<CobroCupo>)

    // ---------- ASIGNACIONES (cuántos cupos le dio el admin a cada trabajador) ----------
    @Insert
    suspend fun asignacionAlmacenar(asignacion: AsignacionCupo)

    @Insert
    suspend fun asignacionAlmacenarTodos(asignaciones: List<AsignacionCupo>)

    @Update
    suspend fun asignacionActualizar(asignacion: AsignacionCupo)

    // ¿Este trabajador ya tiene cupos de este paquete? (para sumar o crear)
    @Query("SELECT * FROM asignaciones_cupo WHERE idCobroCupo = :idCobroCupo AND idUsuario = :idUsuario LIMIT 1")
    suspend fun asignacionObtener(idCobroCupo: Long, idUsuario: Long): AsignacionCupo?

    @Query("SELECT * FROM asignaciones_cupo WHERE idCobroCupo = :idCobroCupo")
    fun asignacionListarPorCupo(idCobroCupo: Long): Flow<List<AsignacionCupo>>

    // ---------- CONSULTAS DE CUPOS ----------

    // Pantalla del admin de empresa: por cada tipo, cuántos compró y cuántos ya repartió
    @Query("""
        SELECT cc.idCobroCupo AS idCobroCupo,
               cc.idTipoVehiculo AS idTipoVehiculo,
               cc.cantidadViajes AS contratados,
               (SELECT IFNULL(SUM(a.cantidadViajes), 0)
                  FROM asignaciones_cupo a
                 WHERE a.idCobroCupo = cc.idCobroCupo) AS repartidos
          FROM cobro_cupos cc
          JOIN cobros c ON c.idCobro = cc.idCobro
         WHERE c.idEmpresa = :idEmpresa
           AND c.periodo = :periodo
           AND c.estadoPago = 'PAGADO'
    """)
    fun cupoResumenEmpresa(idEmpresa: Long, periodo: String): Flow<List<CupoResumen>>

    // Cuántos cupos de un tipo le asignaron a un trabajador en el mes
    @Query("""
        SELECT IFNULL(SUM(a.cantidadViajes), 0)
          FROM asignaciones_cupo a
          JOIN cobro_cupos cc ON cc.idCobroCupo = a.idCobroCupo
          JOIN cobros c ON c.idCobro = cc.idCobro
         WHERE a.idUsuario = :idUsuario
           AND cc.idTipoVehiculo = :idTipo
           AND c.periodo = :periodo
           AND c.estadoPago = 'PAGADO'
    """)
    suspend fun cupoAsignadoUsuario(idUsuario: Long, idTipo: Int, periodo: String): Int
}