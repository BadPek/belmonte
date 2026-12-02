package com.example.belmonte.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.ui.theme.Naranjo
import com.example.belmonte.ui.theme.VerdeOk
import com.example.belmonte.viewmodel.ViajeConductorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViajeConductorScreen(
    navController: NavController,
    idViaje: Long,
    viajeConductorViewModel: ViajeConductorViewModel = viewModel()
) {
    val vm = viajeConductorViewModel
    val viaje by vm.viaje.collectAsState()
    val incidencias by vm.incidencias.collectAsState()
    val context = LocalContext.current
    var mostrarIncidencia by remember { mutableStateOf(false) }
    // CU-05 / CU-07: confirmación antes de cambiar el estado ("iniciar" o "finalizar")
    var confirmar by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(idViaje) { vm.cargar(idViaje) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Viaje #$idViaje") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        val v = viaje
        if (v == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(nombreTipo(v.idTipoVehiculo), fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    EtiquetaEstado(v.estado)
                }
                FilaIcono(Icons.Filled.Schedule, "${v.fechaServicio} · ${v.horaServicio}")

                // Mapa con origen (verde), destino (rojo) y la ruta
                MapaViaje(
                    viaje = v,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Seccion("Ruta") {
                    FilaIcono(Icons.Filled.TripOrigin, v.direccionOrigen)
                    FilaIcono(Icons.Filled.Place, v.direccionDestino)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Distancia: ${v.distanciaKm} km", fontSize = 14.sp)
                }

                Seccion(if (v.idTipoVehiculo == 3) "Carga" else "Pasajero") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.nombrePasajero, fontWeight = FontWeight.Bold)
                            if (v.idTipoVehiculo == 3) {
                                v.descripcionCarga?.let { Text("Carga: $it", fontSize = 14.sp) }
                            } else {
                                Text("Pasajeros: ${v.cantidadPasajeros}", fontSize = 14.sp)
                            }
                            v.numeroVuelo?.let { Text("Vuelo: $it", fontSize = 14.sp) }
                        }
                        v.telefonoPasajero?.let { telefono ->
                            IconButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
                            }) {
                                Icon(Icons.Filled.Phone, contentDescription = "Llamar", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    v.observaciones?.let { Text("Obs: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }

                // ---------- Acciones según el estado ----------
                if (v.estado == EstadoViaje.ASIGNADO) {
                    OutlinedButton(
                        onClick = { abrirMapa(context, v.latitudOrigen, v.longitudOrigen, v.direccionOrigen) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Navigation, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Navegar al origen")
                    }
                    Button(
                        onClick = { confirmar = "iniciar" },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Iniciar viaje", fontSize = 16.sp)
                    }
                }

                if (v.estado == EstadoViaje.EN_CURSO) {
                    OutlinedButton(
                        onClick = { abrirMapa(context, v.latitudDestino, v.longitudDestino, v.direccionDestino) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Navigation, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Navegar al destino")
                    }
                    Button(
                        onClick = { confirmar = "finalizar" },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeOk)
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Finalizar viaje", fontSize = 16.sp)
                    }
                }

                if (v.estado == EstadoViaje.ASIGNADO || v.estado == EstadoViaje.EN_CURSO) {
                    OutlinedButton(
                        onClick = {
                            vm.limpiarError()
                            mostrarIncidencia = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Naranjo)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reportar incidencia")
                    }
                }

                // Error del backend al iniciar/finalizar (ej: transición no permitida)
                if (vm.mensajeError.isNotEmpty() && !mostrarIncidencia) {
                    Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
                }

                // Incidencias registradas
                if (incidencias.isNotEmpty()) {
                    Seccion("Incidencias") {
                        incidencias.forEach { i ->
                            Text("${textoIncidencia(i.tipoIncidencia)}: ${i.descripcion}", fontSize = 14.sp)
                            Text(i.fechaRegistro, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }

    // ---------- Confirmación de iniciar (CU-05) / finalizar (CU-07) ----------
    confirmar?.let { accion ->
        val iniciar = accion == "iniciar"
        AlertDialog(
            onDismissRequest = { confirmar = null },
            title = { Text(if (iniciar) "Iniciar viaje" else "Finalizar viaje") },
            text = {
                Text(
                    if (iniciar) "¿Deseas iniciar este traslado? El pasajero verá que vas en camino."
                    else "¿Confirmas que llegaste al destino? El viaje quedará cerrado y no se puede reabrir."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmar = null
                    if (iniciar) vm.iniciar() else vm.finalizar()
                }) { Text(if (iniciar) "Iniciar" else "Finalizar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = null }) { Text("Cancelar") }
            }
        )
    }

    // ---------- Ventana para reportar incidencia ----------
    if (mostrarIncidencia) {
        var tipo by remember { mutableStateOf("CONGESTION_CRITICA") }
        var descripcion by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { mostrarIncidencia = false },
            title = { Text("Reportar incidencia") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Opciones en filas de a 2 (los códigos son los que acepta el backend)
                    tiposIncidencia.chunked(2).forEach { fila ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            fila.forEach { (codigo, texto) ->
                                FilterChip(
                                    selected = tipo == codigo,
                                    onClick = { tipo = codigo },
                                    label = { Text(texto) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("¿Qué pasó?") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (vm.mensajeError.isNotEmpty()) {
                        Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.reportarIncidencia(tipo, descripcion) {
                        mostrarIncidencia = false
                        Toast.makeText(context, "Incidencia reportada", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Enviar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarIncidencia = false }) { Text("Cancelar") }
            }
        )
    }
}

// Tipos de incidencia: código del backend (CHECK de la tabla incidencias) -> texto en pantalla
private val tiposIncidencia = listOf(
    "COLISION" to "Colisión",
    "PANNE_MECANICA" to "Panne mecánica",
    "CONGESTION_CRITICA" to "Congestión",
    "PASAJERO_NO_SE_PRESENTA" to "No se presentó",
    "OTRO" to "Otro"
)

fun textoIncidencia(codigo: String): String =
    tiposIncidencia.find { it.first == codigo }?.second ?: codigo

// Abre Google Maps / Waze en esas coordenadas (Intent implícito)
private fun abrirMapa(context: Context, lat: Double, lng: Double, nombre: String) {
    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(nombre)})")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // CU-06 A1: no hay app de mapas -> se abre la ubicación en el navegador
        val web = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, web))
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(context, "No hay app de mapas ni navegador", Toast.LENGTH_SHORT).show()
        }
    }
}