package com.example.belmonte.data.repository

import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Usuario

// Junta los 4 repositories: baja del backend todo lo que el usuario logueado puede ver
// y lo deja en Room. Lo usan las pantallas de inicio al abrirse y con el botón "Actualizar".
class SincronizarRepository(db: AppDatabase) {

    private val usuarioRepository = UsuarioRepository(db.usuarioDao())
    private val vehiculoRepository = VehiculoRepository(db.vehiculoDao())
    private val viajeRepository = ViajeRepository(db.viajeDao())
    private val cobroRepository = CobroRepository(db.cobroDao())

    // Devuelve el usuario logueado (o null si no hay sesión)
    suspend fun sincronizarTodo(): Usuario? {
        val sesion = usuarioRepository.obtenerSesion() ?: return null
        val usuario = usuarioRepository.obtenerUsuario(sesion.idUsuario) ?: return null

        // Primero lo que se hizo sin señal (CU-05 A1 / CU-08 A1), así el backend queda al día
        // antes de bajar los datos. Si no hay conexión, lanza IOException y no se pierde nada.
        viajeRepository.enviarPendientes()

        vehiculoRepository.sincronizar()           // ms-vehiculos
        usuarioRepository.sincronizar(usuario)     // ms-usuarios
        viajeRepository.sincronizar(usuario)       // ms-viajes
        cobroRepository.sincronizar(usuario)       // ms-cobros
        return usuario
    }
}
