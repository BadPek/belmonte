package com.example.belmonte.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.navigation.Routes
import com.example.belmonte.viewmodel.SolicitanteViewModel

@Composable
fun SolicitanteScreen(
    navController: NavController,
    solicitanteViewModel: SolicitanteViewModel = viewModel()
) {
    val usuario by solicitanteViewModel.usuario.collectAsState()
    val viajes by solicitanteViewModel.viajes.collectAsState()
    val cupos by solicitanteViewModel.cupos.collectAsState()

    // Separamos los viajes en activos e historial
    val activos = viajes.filter {
        it.estado == EstadoViaje.PENDIENTE || it.estado == EstadoViaje.ASIGNADO || it.estado == EstadoViaje.EN_CURSO
    }
    val historial = viajes.filter {
        it.estado == EstadoViaje.FINALIZADO || it.estado == EstadoViaje.CANCELADO
    }

    Scaffold(
        topBar = {
            BarraBelmonte("Solicitante", onActualizar = { solicitanteViewModel.refrescar() }) {
                solicitanteViewModel.cerrarSesion {
                    navController.navigate(Routes.login) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            }
        },
        bottomBar = {
            Button(
                onClick = { navController.navigate(Routes.nuevaSolicitud) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nueva Solicitud", fontSize = 16.sp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Aviso si el backend no responde (se muestran los datos guardados en Room)
            item { AvisoConexion(solicitanteViewModel.aviso) }

            item {
                Text("Hola, ${usuario?.nombres ?: ""}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            // Cupos disponibles del mes
            item {
                Text("Cupos disponibles este mes", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CajaCupo("Auto", cupos[0], Modifier.weight(1f))
                    CajaCupo("Van", cupos[1], Modifier.weight(1f))
                    CajaCupo("Camión", cupos[2], Modifier.weight(1f))
                }
            }

            item { Text("Viajes activos", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            if (activos.isEmpty()) {
                item { Text("No tienes viajes activos", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(activos) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.detalleViaje}/${viaje.idViaje}") }
            }

            item { Text("Historial", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(historial) { viaje ->
            TarjetaViaje(viaje) { navController.navigate("${Routes.detalleViaje}/${viaje.idViaje}") }
            }
        }
    }
}

@Composable
private fun CajaCupo(nombre: String, cantidad: Int, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$cantidad", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(nombre, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}