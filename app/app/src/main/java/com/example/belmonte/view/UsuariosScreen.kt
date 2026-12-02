package com.example.belmonte.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.Rol
import com.example.belmonte.navigation.Routes
import com.example.belmonte.viewmodel.UsuariosViewModel

// Texto amigable para cada rol
fun nombreRol(rol: String) = when (rol) {
    Rol.ADMIN -> "Admin Belmonte"
    Rol.ADMIN_EMPRESA -> "Admin empresa"
    Rol.SOLICITANTE -> "Solicitante"
    Rol.CONDUCTOR -> "Conductor"
    else -> rol
}

// Admin de Belmonte: ve todos los usuarios y puede crear uno nuevo
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(
    navController: NavController,
    usuariosViewModel: UsuariosViewModel = viewModel()
) {
    val vm = usuariosViewModel
    val usuarios by vm.usuarios.collectAsState()
    val empresas by vm.empresas.collectAsState()

    val filtrados = if (vm.filtroRol == null) usuarios else usuarios.filter { it.rol == vm.filtroRol }
    val filtros = listOf(null, Rol.ADMIN, Rol.ADMIN_EMPRESA, Rol.SOLICITANTE, Rol.CONDUCTOR)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Usuarios (${usuarios.size})") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.refrescar() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Routes.nuevoUsuario) },
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Nuevo") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { AvisoConexion(vm.aviso) }

            // Filtro por rol
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filtros.forEach { rol ->
                        FilterChip(
                            selected = vm.filtroRol == rol,
                            onClick = { vm.filtroRol = rol },
                            label = { Text(if (rol == null) "Todos" else nombreRol(rol)) }
                        )
                    }
                }
            }

            if (filtrados.isEmpty()) {
                item { Text("No hay usuarios para mostrar", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            items(filtrados, key = { it.idUsuario }) { usuario ->
                val empresa = empresas.firstOrNull { it.idEmpresa == usuario.idEmpresa }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${usuario.nombres} ${usuario.apellidos}",
                                fontWeight = FontWeight.Bold, fontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                            AssistChip(onClick = {}, label = { Text(nombreRol(usuario.rol), fontSize = 12.sp) })
                        }
                        Text(usuario.email, fontSize = 14.sp)
                        Text(
                            "RUT ${usuario.rut} · ${usuario.telefono}",
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            empresa?.razonSocial ?: "Belmonte SpA",
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            // Espacio para que el botón flotante no tape el último
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
