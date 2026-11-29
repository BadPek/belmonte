package com.example.belmonte.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.Lugar
import com.example.belmonte.model.Lugares
import com.example.belmonte.ui.theme.Naranjo
import com.example.belmonte.ui.theme.VerdeOk
import com.example.belmonte.viewmodel.NuevaSolicitudViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaSolicitudScreen(
    navController: NavController,
    nuevaSolicitudViewModel: NuevaSolicitudViewModel = viewModel()
) {
    val vm = nuevaSolicitudViewModel
    val tipos by vm.tipos.collectAsState()
    val cupos by vm.cupos.collectAsState()
    val creada by vm.solicitudCreada.collectAsState()
    val context = LocalContext.current

    // Cuando se crea, avisamos y volvemos al inicio
    LaunchedEffect(creada) {
        if (creada) {
            Toast.makeText(context, "Solicitud enviada", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    val tipoActual = tipos.find { it.idTipoVehiculo == vm.tipoSeleccionado }
    val distancia = vm.distanciaKm()
    val esCamion = vm.tipoSeleccionado == 3

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva solicitud") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tipo de vehículo con sus cupos
            Text("Tipo de vehículo", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (idTipo in 1..3) {
                    FilterChip(
                        selected = vm.tipoSeleccionado == idTipo,
                        onClick = { vm.cambiarTipo(idTipo) },
                        label = { Text("${nombreTipo(idTipo)} (${cupos[idTipo - 1]})") }
                    )
                }
            }
            Text("Entre paréntesis: cupos disponibles este mes", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            SelectorLugar("Origen", vm.origen) { vm.cambiarOrigen(it) }
            SelectorLugar("Destino", vm.destino) { vm.cambiarDestino(it) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vm.fecha, onValueChange = { vm.cambiarFecha(it) },
                    label = { Text("Fecha (AAAA-MM-DD)") }, singleLine = true,
                    modifier = Modifier.weight(1.5f)
                )
                OutlinedTextField(
                    value = vm.hora, onValueChange = { vm.cambiarHora(it) },
                    label = { Text("Hora") }, singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = vm.nombrePasajero, onValueChange = { vm.cambiarNombre(it) },
                label = { Text(if (esCamion) "Quién recibe la carga" else "Nombre del pasajero") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.telefono, onValueChange = { vm.cambiarTelefono(it) },
                label = { Text("Teléfono de contacto") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.cantidadPasajeros, onValueChange = { vm.cambiarCantidad(it) },
                label = { Text(if (esCamion) "Acompañantes (0 a 2)" else "Cantidad de pasajeros") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (esCamion) {
                OutlinedTextField(
                    value = vm.descripcionCarga, onValueChange = { vm.cambiarCarga(it) },
                    label = { Text("Descripción de la carga") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = vm.numeroVuelo, onValueChange = { vm.cambiarVuelo(it) },
                label = { Text("N° de vuelo (opcional)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.observaciones, onValueChange = { vm.cambiarObservaciones(it) },
                label = { Text("Observaciones (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Resumen de distancia y cargo extra
            if (distancia != null && tipoActual != null) {
                val kmExtra = (distancia - tipoActual.kmIncluidos).coerceAtLeast(0.0)
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resumen", fontWeight = FontWeight.Bold)
                        Text("Distancia estimada: ${"%.1f".format(distancia)} km")
                        Text("Incluidos en el cupo: ${tipoActual.kmIncluidos} km")
                        if (kmExtra > 0) {
                            val cargo = (kmExtra * tipoActual.valorKmExtra).roundToInt()
                            Text(
                                "Km extra: ${"%.1f".format(kmExtra)} → ${formatoPesos(cargo)} a fin de mes",
                                color = Naranjo
                            )
                        } else {
                            Text("Sin cargo extra", color = VerdeOk)
                        }
                    }
                }
            }

            if (vm.mensajeError.isNotEmpty()) {
                Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { vm.enviarSolicitud() },
                enabled = !vm.enviando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (vm.enviando) "Enviando..." else "Enviar solicitud", fontSize = 16.sp)
            }
        }
    }
}

// Botón que abre una lista desplegable con los lugares frecuentes
@Composable
private fun SelectorLugar(etiqueta: String, seleccionado: Lugar?, onSeleccionar: (Lugar) -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    Column {
        Text(etiqueta, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(
                onClick = { expandido = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.Place, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(seleccionado?.nombre ?: "Seleccionar...", modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                Lugares.lista.forEach { lugar ->
                    DropdownMenuItem(
                        text = { Text(lugar.nombre) },
                        onClick = {
                            onSeleccionar(lugar)
                            expandido = false
                        }
                    )
                }
            }
        }
    }
}