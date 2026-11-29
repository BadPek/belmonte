package com.example.belmonte.repository

import com.example.belmonte.dao.UsuarioDao
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Sesion
import com.example.belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    suspend fun login(email: String, password: String): Usuario? =
        usuarioDao.usuarioLogin(email, password)

    suspend fun obtenerUsuario(id: Long): Usuario? =
        usuarioDao.usuarioObtenerInfo(id)

    fun listarPorRol(rol: String): Flow<List<Usuario>> =
        usuarioDao.usuarioListarPorRol(rol)

    fun listarPorEmpresa(idEmpresa: Long): Flow<List<Usuario>> =
        usuarioDao.usuarioListarPorEmpresa(idEmpresa)

    suspend fun obtenerEmpresa(id: Long): Empresa? =
        usuarioDao.empresaObtener(id)

    suspend fun guardarSesion(idUsuario: Long) =
        usuarioDao.sesionGuardar(Sesion(idUsuario = idUsuario))

    suspend fun obtenerSesion(): Sesion? =
        usuarioDao.sesionObtener()

    suspend fun cerrarSesion() =
        usuarioDao.sesionCerrar()
}