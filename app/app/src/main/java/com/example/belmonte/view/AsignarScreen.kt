package com.example.belmonte.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.belmonte.viewmodel.AsignarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsignarScreen(
    navController: NavController,
    idViaje: Long,
    asignarViewModel: AsignarViewModel = viewModel()
) {
    val vm = asignarViewModel
    val viaje by vm.viaje.collectAsState()
    val conductores by vm.conductores.collectAsState()
    val vehiculos by vm.vehiculos.collectAsState()
    val asignado by vm.asignado.collectAsState()
    val incidencias by vm.incidencias.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(idViaje) { vm.cargar(idViaje) }

    LaunchedEffect(asignado) {
        if (asignado) {
            Toast.makeText(context, vm.resultado, Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (viaje?.estado == EstadoViaje.ASIGNADO) "Reasignar viaje #$idViaje" else "Asignar viaje #$idViaje")
                },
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
                TarjetaViaje(v) { }
                Text(
                    "Tipo pedido: ${nombreTipo(v.idTipoVehiculo)} · Pasajeros: ${v.cantidadPasajeros}",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // CU-08: incidencias reportadas por el conductor (alerta para el admin)
                if (incidencias.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("⚠ Incidencias reportadas (${incidencias.size})",
                                fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            incidencias.forEach { inc ->
                                Text("• ${textoIncidencia(inc.tipoIncidencia)}: ${inc.descripcion}", fontSize = 14.sp)
                                Text(inc.fechaRegistro.take(16).replace("T", " "), fontSize = 12.sp)
                            }
                        }
                    }
                }

                Seccion("Conductor") {
                    conductores.forEach { c ->
                        FilaSeleccion(
                            texto = "${c.nombres} ${c.apellidos}",
                            detalle = c.telefono,
                            seleccionado = vm.conductorSeleccionado == c.idUsuario
                        ) { vm.seleccionarConductor(c.idUsuario) }
                    }
                }

                Seccion("Vehículo (${nombreTipo(v.idTipoVehiculo)})") {
                    if (vehiculos.isEmpty()) {
                        Text("No hay vehículos de este tipo con capacidad suficiente",
                            color = MaterialTheme.colorScheme.error)
                    }
                    vehiculos.forEach { veh ->
                        FilaSeleccion(
                            texto = "${veh.marca} ${veh.modelo}",
                            detalle = "${veh.patente} · ${veh.capacidadPasajeros} pasajeros",
                            seleccionado = vm.vehiculoSeleccionado == veh.idVehiculo
                        ) { vm.seleccionarVehiculo(veh.idVehiculo) }
                    }
                }

                // CU-10: al reasignar, el motivo es obligatorio (RN-12)
                if (v.estado == EstadoViaje.ASIGNADO) {
                    OutlinedTextField(
                        value = vm.motivo,
                        onValueChange = { vm.cambiarMotivo(it) },
                        label = { Text("Motivo de la reasignación") },
                        placeholder = { Text("Ej: panne mecánica informada por el conductor") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (vm.mensajeError.isNotEmpty()) {
                    Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = { vm.asignar() },
                    enabled = !vm.enviando,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (v.estado == EstadoViaje.ASIGNADO) "Confirmar reasignación" else "Confirmar asignación",
                        fontSize = 16.sp
                    )
                }

                // CU-10 A1: si no hay choferes de reemplazo, el viaje vuelve a la cola (usa el mismo motivo)
                if (v.estado == EstadoViaje.ASIGNADO) {
                    OutlinedButton(
                        onClick = { vm.liberar() },
                        enabled = !vm.enviando,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Sin choferes: devolver a pendientes")
                    }
                }
            }
        }
    }
}

// Fila con RadioButton (para elegir una opción de una lista)
@Composable
private fun FilaSeleccion(texto: String, detalle: String, seleccionado: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        RadioButton(selected = seleccionado, onClick = onClick)
        Column {
            Text(texto)
            Text(detalle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}