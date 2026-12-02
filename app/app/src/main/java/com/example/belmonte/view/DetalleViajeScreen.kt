package com.example.belmonte.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.navigation.Routes
import com.example.belmonte.ui.theme.Naranjo
import com.example.belmonte.viewmodel.DetalleViajeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleViajeScreen(
    navController: NavController,
    idViaje: Long,
    detalleViajeViewModel: DetalleViajeViewModel = viewModel()
) {
    val vm = detalleViajeViewModel
    val viaje by vm.viaje.collectAsState()
    val conductor by vm.conductor.collectAsState()
    val vehiculo by vm.vehiculo.collectAsState()
    val historial by vm.historial.collectAsState()
    val context = LocalContext.current
    var mostrarDialogo by remember { mutableStateOf(false) }

    // Al abrir la pantalla, cargamos el viaje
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
            // Mientras carga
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
                // Tipo + estado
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Distancia: ${v.distanciaKm} km", fontSize = 14.sp)
                    if (v.cargoExtra > 0) {
                        Text(
                            "Km extra: ${v.kmExtra} → ${formatoPesos(v.cargoExtra)} (se cobra a la empresa)",
                            fontSize = 14.sp, color = Naranjo
                        )
                    }
                }

                Seccion(if (v.idTipoVehiculo == 3) "Carga" else "Pasajero") {
                    Text(v.nombrePasajero)
                    v.telefonoPasajero?.let { FilaIcono(Icons.Filled.Phone, it) }
                    if (v.idTipoVehiculo == 3) {
                        v.descripcionCarga?.let { Text("Carga: $it", fontSize = 14.sp) }
                        Text("Acompañantes: ${v.cantidadPasajeros}", fontSize = 14.sp)
                    } else {
                        Text("Pasajeros: ${v.cantidadPasajeros}", fontSize = 14.sp)
                    }
                    v.numeroVuelo?.let { Text("Vuelo: $it", fontSize = 14.sp) }
                    v.observaciones?.let { Text("Obs: $it", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }

                // Conductor asignado (como en el mockup)
                val c = conductor
                val veh = vehiculo
                if (c != null && veh != null) {
                    Seccion("Conductor asignado") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${c.nombres} ${c.apellidos}", fontWeight = FontWeight.Bold)
                                Text("${veh.marca} ${veh.modelo} · ${veh.patente}", fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            // Abre el teclado del teléfono con el número del conductor
                            IconButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${c.telefono}")))
                            }) {
                                Icon(Icons.Filled.Phone, contentDescription = "Llamar", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { navController.navigate("${Routes.qr}/${veh.patente}") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verificar vehículo (QR)")
                        }
                    }
                } else if (v.estado == EstadoViaje.PENDIENTE) {
                    Seccion("Conductor") {
                        Text("Solicitud en cola de despacho. Conductor por asignar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Seguimiento: historial de estados
                Seccion("Seguimiento") {
                    if (historial.isEmpty()) {
                        Text("Sin registros", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    historial.forEach { h ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(h.estado, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(h.fechaCambio, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                h.observacion?.let {
                                    Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                if (vm.mensajeError.isNotEmpty()) {
                    Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
                }

                // Cancelar (solo PENDIENTE o ASIGNADO)
                if (v.estado == EstadoViaje.PENDIENTE || v.estado == EstadoViaje.ASIGNADO) {
                    OutlinedButton(
                        onClick = { mostrarDialogo = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Text("Cancelar viaje")
                    }
                }
            }
        }
    }

    // Ventana de confirmación
    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("¿Cancelar viaje?") },
            text = { Text("El cupo vuelve a quedar disponible.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.cancelar()
                    mostrarDialogo = false
                }) {
                    Text("Sí, cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("No") }
            }
        )
    }
}