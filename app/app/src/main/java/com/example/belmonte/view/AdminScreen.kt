package com.example.belmonte.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.navigation.Routes
import com.example.belmonte.viewmodel.AdminViewModel

@Composable
fun AdminScreen(
    navController: NavController,
    adminViewModel: AdminViewModel = viewModel()
) {
    val pendientes by adminViewModel.pendientes.collectAsState()
    val asignados by adminViewModel.asignados.collectAsState()
    val enCurso by adminViewModel.enCurso.collectAsState()

    Scaffold(
        topBar = {
            BarraBelmonte("Administrador Belmonte", onActualizar = { adminViewModel.refrescar() }) {
                adminViewModel.cerrarSesion {
                    navController.navigate(Routes.login) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Aviso si el backend no responde (se muestran los datos guardados en Room)
            item { AvisoConexion(adminViewModel.aviso) }

            // Resumen
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CajaDato("Pendientes", "${pendientes.size}", Modifier.weight(1f))
                    CajaDato("Asignados", "${asignados.size}", Modifier.weight(1f))
                    CajaDato("En curso", "${enCurso.size}", Modifier.weight(1f))
                }
            }

            // Gestión de usuarios: ver la lista o crear uno nuevo
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { navController.navigate(Routes.usuarios) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Group, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Usuarios")
                    }
                    OutlinedButton(
                        onClick = { navController.navigate(Routes.nuevoUsuario) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nuevo usuario")
                    }
                }
            }

            item { Text("Por asignar", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            if (pendientes.isEmpty()) {
                item { Text("No hay viajes pendientes", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(pendientes) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.asignarViaje}/${viaje.idViaje}") }
            }

            item { Text("Asignados (se pueden reasignar)", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(asignados) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.asignarViaje}/${viaje.idViaje}") }
            }

            item { Text("En curso", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(enCurso) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.detalleViaje}/${viaje.idViaje}") }
            }
        }
    }
}