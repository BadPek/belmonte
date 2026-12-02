package com.example.belmonte.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Sesion
import com.example.belmonte.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // ---------- USUARIOS ----------
    // REPLACE: si el id ya existe lo reemplaza (así se actualiza la copia local con lo del backend)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun usuarioAlmacenar(usuario: Usuario)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun usuarioAlmacenarTodos(usuarios: List<Usuario>)

    // Borra los que ya no vienen del backend (para que Room quede igual que la API)
    @Query("DELETE FROM usuarios WHERE idUsuario NOT IN (:ids)")
    suspend fun usuarioBorrarExcepto(ids: List<Long>)

    @Query("SELECT * FROM usuarios WHERE idUsuario = :id")
    suspend fun usuarioObtenerInfo(id: Long): Usuario?

    // Admin de Belmonte: todos los usuarios, ordenados por rol y apellido
    @Query("SELECT * FROM usuarios ORDER BY rol, apellidos, nombres")
    fun usuarioListarTodos(): Flow<List<Usuario>>

    // Solo activos: un conductor desactivado no aparece para asignarle viajes
    @Query("SELECT * FROM usuarios WHERE rol = :rol AND activo = 1")
    fun usuarioListarPorRol(rol: String): Flow<List<Usuario>>

    @Query("SELECT * FROM usuarios WHERE idEmpresa = :idEmpresa AND activo = 1")
    fun usuarioListarPorEmpresa(idEmpresa: Long): Flow<List<Usuario>>

    // ---------- EMPRESAS ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun empresaAlmacenarTodos(empresas: List<Empresa>)

    @Query("SELECT * FROM empresas ORDER BY razonSocial")
    fun empresaListar(): Flow<List<Empresa>>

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