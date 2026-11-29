package com.example.belmonte.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Sesion
import com.example.belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // ---------- USUARIOS ----------
    @Insert
    suspend fun usuarioAlmacenar(usuario: Usuario)

    @Insert
    suspend fun usuarioAlmacenarTodos(usuarios: List<Usuario>)

    @Update
    suspend fun usuarioActualizar(usuario: Usuario)

    // Login: busca un usuario con ese email y password
    @Query("SELECT * FROM usuarios WHERE email = :email AND password = :password LIMIT 1")
    suspend fun usuarioLogin(email: String, password: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE idUsuario = :id")
    suspend fun usuarioObtenerInfo(id: Long): Usuario?

    @Query("SELECT * FROM usuarios WHERE rol = :rol")
    fun usuarioListarPorRol(rol: String): Flow<List<Usuario>>

    @Query("SELECT * FROM usuarios WHERE idEmpresa = :idEmpresa")
    fun usuarioListarPorEmpresa(idEmpresa: Long): Flow<List<Usuario>>

    // Sirve para saber si la BD está vacía (cargar datos de prueba)
    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun usuarioContar(): Int

    // ---------- EMPRESAS ----------
    @Insert
    suspend fun empresaAlmacenarTodos(empresas: List<Empresa>)

    @Query("SELECT * FROM empresas WHERE idEmpresa = :id")
    suspend fun empresaObtener(id: Long): Empresa?

    // ---------- SESIÓN (quién está logueado) ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sesionGuardar(sesion: Sesion)

    @Query("SELECT * FROM sesion WHERE id = 1")
    suspend fun sesionObtener(): Sesion?

    @Query("DELETE FROM sesion")
    suspend fun sesionCerrar()
}