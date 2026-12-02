package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// CU-05 A1 / CU-08 A1: lo que el conductor hizo SIN SEÑAL queda en esta tabla de Room
// y se envía al backend cuando vuelve la conexión (SincronizarRepository.sincronizarTodo).
@Entity(tableName = "operaciones_pendientes")
data class OperacionPendiente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,                 // "ESTADO" (iniciar / finalizar) o "INCIDENCIA"
    val idViaje: Long,
    val idUsuario: Long,
    val idEstado: Int? = null,        // ESTADO: 3 = EN_CURSO, 4 = FINALIZADO
    val observacion: String? = null,
    val tipoIncidencia: String? = null,
    val descripcion: String? = null,
    val idIncidenciaLocal: Long? = null, // copia temporal de la incidencia que se ve mientras tanto
    val creada: String
) {
    companion object {
        const val ESTADO = "ESTADO"
        const val INCIDENCIA = "INCIDENCIA"
    }
}
