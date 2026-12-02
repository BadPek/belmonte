package com.example.belmonte.data.repository

import com.example.belmonte.dao.UsuarioDao
import com.example.belmonte.data.model.CambioContrasenaRequest
import com.example.belmonte.data.model.LoginRequest
import com.example.belmonte.data.model.UsuarioRequest
import com.example.belmonte.data.model.aEntidad
import com.example.belmonte.data.remote.RetrofitClient
import com.example.belmonte.data.remote.SesionToken
import com.example.belmonte.data.remote.UsuarioApi
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Rol
import com.example.belmonte.model.Sesion
import com.example.belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

// El repository decide de dónde salen los datos:
//  - API (Retrofit) para lo que está en el backend
//  - Room (DAO) como copia local, que es lo que leen las pantallas
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val api: UsuarioApi = RetrofitClient.usuarioApi
) {

    // ---------- API ----------

    // CU-01: valida email y contraseña en el backend (BCrypt). Lanza HttpException 401 si falla.
    // Guarda el token JWT: desde aquí todas las peticiones lo llevan (ver RetrofitClient).
    suspend fun login(email: String, password: String): Usuario {
        val respuesta = api.login(LoginRequest(email, password))
        val usuario = respuesta.usuario ?: throw IllegalStateException("El backend no devolvió el usuario")
        SesionToken.token = respuesta.token
        return usuario.aEntidad()
    }

    // Baja los usuarios que este usuario necesita ver y los guarda en Room
    suspend fun sincronizar(usuario: Usuario) {
        val lista = mutableListOf(usuario)
        // Admin de Belmonte: ve a todos los usuarios (pantalla "Usuarios")
        if (usuario.rol == Rol.ADMIN) {
            lista += api.listar().map { it.aEntidad() }
        }
        // Conductores: el admin los asigna y el solicitante ve el suyo (CU-03, CU-09)
        lista += api.listar(idRol = ROL_CONDUCTOR).map { it.aEntidad() }
        // Trabajadores de su empresa (admin de empresa reparte cupos)
        if (usuario.rol == Rol.ADMIN_EMPRESA && usuario.idEmpresa != null) {
            lista += api.listar(idEmpresa = usuario.idEmpresa).map { it.aEntidad() }
        }
        val unicos = lista.distinctBy { it.idUsuario }
        usuarioDao.usuarioAlmacenarTodos(unicos)
        usuarioDao.usuarioBorrarExcepto(unicos.map { it.idUsuario })

        usuarioDao.empresaAlmacenarTodos(api.listarEmpresas().map { it.aEntidad() })
    }

    // Admin: baja TODOS los usuarios del backend (GET /api/v1/usuarios sin filtros) y los deja en Room
    suspend fun sincronizarTodos() {
        val lista = api.listar().map { it.aEntidad() }
        usuarioDao.usuarioAlmacenarTodos(lista)
        usuarioDao.usuarioBorrarExcepto(lista.map { it.idUsuario })
        usuarioDao.empresaAlmacenarTodos(api.listarEmpresas().map { it.aEntidad() })
    }

    // Admin: crea el usuario en el backend y lo guarda en Room
    suspend fun crear(request: UsuarioRequest): Usuario {
        val usuario = api.crear(request).aEntidad()
        usuarioDao.usuarioAlmacenar(usuario)
        return usuario
    }

    // Admin: activa o desactiva en el backend y actualiza la copia en Room
    suspend fun cambiarActivo(idUsuario: Long, activo: Boolean) {
        val usuario = api.cambiarActivo(idUsuario, activo).aEntidad()
        usuarioDao.usuarioAlmacenar(usuario)
    }

    suspend fun cambiarContrasena(idUsuario: Long, actual: String, nueva: String) {
        api.cambiarContrasena(idUsuario, CambioContrasenaRequest(actual, nueva))
    }

    // Si un usuario no está en Room, lo pide al backend y lo guarda
    suspend fun obtenerUsuarioRemoto(id: Long): Usuario {
        val usuario = api.obtener(id).aEntidad()
        usuarioDao.usuarioAlmacenar(usuario)
        return usuario
    }

    // ---------- ROOM ----------

    // Guarda al usuario logueado y su sesión (así la app sabe quién es al volver a abrirla)
    suspend fun guardarSesion(usuario: Usuario) {
        usuarioDao.usuarioAlmacenar(usuario)
        usuarioDao.sesionGuardar(Sesion(idUsuario = usuario.idUsuario))
    }

    suspend fun obtenerUsuario(id: Long): Usuario? =
        usuarioDao.usuarioObtenerInfo(id)

    fun listarTodos(): Flow<List<Usuario>> =
        usuarioDao.usuarioListarTodos()

    fun listarPorRol(rol: String): Flow<List<Usuario>> =
        usuarioDao.usuarioListarPorRol(rol)

    fun listarPorEmpresa(idEmpresa: Long): Flow<List<Usuario>> =
        usuarioDao.usuarioListarPorEmpresa(idEmpresa)

    fun listarEmpresas(): Flow<List<Empresa>> =
        usuarioDao.empresaListar()

    suspend fun obtenerEmpresa(id: Long): Empresa? =
        usuarioDao.empresaObtener(id)

    suspend fun obtenerSesion(): Sesion? =
        usuarioDao.sesionObtener()

    // Cerrar sesión: borra la sesión de Room y el token (ya no se puede llamar al backend)
    suspend fun cerrarSesion() {
        SesionToken.borrar()
        usuarioDao.sesionCerrar()
    }

    companion object {
        private const val ROL_CONDUCTOR = 4    // id_rol de ROLE_CONDUCTOR en la tabla roles
    }
}
