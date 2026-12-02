package com.example.belmonte.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.belmonte.dao.CobroDao
import com.example.belmonte.dao.UsuarioDao
import com.example.belmonte.dao.VehiculoDao
import com.example.belmonte.dao.ViajeDao
import com.example.belmonte.model.AsignacionCupo
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CobroCupo
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.OperacionPendiente
import com.example.belmonte.model.Sesion
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Vehiculo
import com.example.belmonte.model.Viaje

@Database(
    entities = [
        Usuario::class, Empresa::class, Sesion::class,
        TipoVehiculo::class, Vehiculo::class,
        Viaje::class, HistorialEstado::class, Incidencia::class,
        Cobro::class, CobroCupo::class, AsignacionCupo::class,
        OperacionPendiente::class
    ],
    version = 3,   // v2: columna "activo" en usuarios · v3: tabla operaciones_pendientes
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Room crea el código de estos DAO automáticamente
    abstract fun usuarioDao(): UsuarioDao
    abstract fun viajeDao(): ViajeDao
    abstract fun vehiculoDao(): VehiculoDao
    abstract fun cobroDao(): CobroDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "db_belmonte"
                )
                    // Room es solo una copia local del backend: si cambia la estructura
                    // se borra y se vuelve a llenar al sincronizar (hay que iniciar sesión de nuevo)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}