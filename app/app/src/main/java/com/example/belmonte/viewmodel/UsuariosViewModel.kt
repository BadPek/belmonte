package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Usuario
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Admin de Belmonte: lista de todos los usuarios del sistema (GET /api/v1/usuarios)
class UsuariosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository(AppDatabase.getDatabase(application).usuarioDao())

    // Lista "viva" desde Room: si se crea un usuario aparece sola
    val usuarios: StateFlow<List<Usuario>> = repository.listarTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Para mostrar el nombre de la empresa en vez del id
    val empresas: StateFlow<List<Empresa>> = repository.listarEmpresas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtro por rol (null = todos)
    var filtroRol by mutableStateOf<String?>(null)

    var aviso by mutableStateOf("")
        private set

    init {
        refrescar()
    }

    // Pide la lista al backend y la guarda en Room. Sin conexión se ve la copia local.
    fun refrescar() {
        viewModelScope.launch {
            aviso = try {
                repository.sincronizarTodos()
                ""
            } catch (e: Exception) {
                if (ApiError.esSinConexion(e)) "Modo sin conexión: mostrando la última lista guardada"
                else ApiError.mensaje(e)
            }
        }
    }
}
