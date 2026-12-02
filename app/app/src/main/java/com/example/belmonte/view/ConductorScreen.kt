package com.example.belmonte.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.navigation.Routes
import com.example.belmonte.viewmodel.ConductorViewModel

@Composable
fun ConductorScreen(
    navController: NavController,
    conductorViewModel: ConductorViewModel = viewModel()
) {
    val usuario by conductorViewModel.usuario.collectAsState()
    val viajes by conductorViewModel.viajes.collectAsState()

    val porRealizar = viajes.filter { it.estado == EstadoViaje.ASIGNADO || it.estado == EstadoViaje.EN_CURSO }
    val realizados = viajes.filter { it.estado == EstadoViaje.FINALIZADO }

    Scaffold(
        topBar = {
            BarraBelmonte("Conductor", onActualizar = { conductorViewModel.refrescar() }) {
                conductorViewModel.cerrarSesion {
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
            item { AvisoConexion(conductorViewModel.aviso) }

            item { Text("Hola, ${usuario?.nombres ?: ""}", fontSize = 22.sp, fontWeight = FontWeight.Bold) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CajaDato("Por realizar", "${porRealizar.size}", Modifier.weight(1f))
                    CajaDato("Realizados", "${realizados.size}", Modifier.weight(1f))
                }
            }

            item { Text("Mis viajes", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            if (porRealizar.isEmpty()) {
                item { Text("No tienes servicios asignados para hoy", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(porRealizar) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.viajeConductor}/${viaje.idViaje}") }
            }

            item { Text("Realizados", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(realizados) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.viajeConductor}/${viaje.idViaje}") }
            }
        }
    }
}