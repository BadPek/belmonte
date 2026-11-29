package com.example.belmonte.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.navigation.Routes
import com.example.belmonte.ui.theme.Naranjo
import com.example.belmonte.ui.theme.VerdeOk
import com.example.belmonte.viewmodel.EmpresaViewModel

@Composable
fun EmpresaScreen(
    navController: NavController,
    empresaViewModel: EmpresaViewModel = viewModel()
) {
    val vm = empresaViewModel
    val empresa by vm.empresa.collectAsState()
    val resumen by vm.resumen.collectAsState()
    val trabajadores by vm.trabajadores.collectAsState()
    val cobros by vm.cobros.collectAsState()
    val viajes by vm.viajes.collectAsState()
    val context = LocalContext.current
    var mostrarRepartir by remember { mutableStateOf(false) }

    // Suma de los km extra de los viajes finalizados de este mes
    val extrasMes = viajes
        .filter { it.estado == EstadoViaje.FINALIZADO && it.fechaServicio.startsWith(vm.periodo) }
        .sumOf { it.cargoExtra }

    Scaffold(
        topBar = {
            BarraBelmonte("Administrador de empresa", onActualizar = { vm.refrescar() }) {
                vm.cerrarSesion {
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
            item { AvisoConexion(vm.aviso) }

            item {
                Text(empresa?.razonSocial ?: "", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Periodo ${vm.periodo}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // ---------- CUPOS ----------
            item {
                Seccion("Cupos del mes") {
                    if (resumen.isEmpty()) {
                        Text("No hay paquete pagado este mes", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    resumen.forEach { r ->
                        val porRepartir = r.contratados - r.repartidos
                        Text(nombreTipo(r.idTipoVehiculo), fontWeight = FontWeight.SemiBold)
                        Text(
                            "${r.contratados} contratados · ${r.repartidos} repartidos · $porRepartir por repartir",
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { if (r.contratados > 0) r.repartidos.toFloat() / r.contratados else 0f },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            vm.limpiarError()
                            mostrarRepartir = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Repartir cupos")
                    }
                }
            }

            // ---------- COBROS ----------
            item {
                Seccion("Cobros") {
                    cobros.forEach { c ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${c.tipoCobro} · ${c.periodo}", fontWeight = FontWeight.SemiBold)
                                Text(
                                    c.estadoPago, fontSize = 12.sp,
                                    color = if (c.estadoPago == "PAGADO") VerdeOk else Naranjo
                                )
                            }
                            Text(formatoPesos(c.monto), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Km extra acumulados del mes", fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(formatoPesos(extrasMes), color = Naranjo, fontWeight = FontWeight.Bold)
                    }
                    Text("Se cobran a fin de mes en un cobro EXTRAS", fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // ---------- VIAJES DE LA EMPRESA ----------
            item { Text("Viajes de la empresa", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(viajes) { viaje ->
                TarjetaViaje(viaje) { navController.navigate("${Routes.detalleViaje}/${viaje.idViaje}") }
            }
        }
    }

    // ---------- Ventana para repartir cupos ----------
    if (mostrarRepartir) {
        var idTrabajador by remember { mutableStateOf<Long?>(null) }
        var idTipo by remember { mutableStateOf(1) }
        var cantidad by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { mostrarRepartir = false },
            title = { Text("Repartir cupos") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Trabajador", fontWeight = FontWeight.SemiBold)
                    trabajadores.forEach { t ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clickable { idTrabajador = t.idUsuario }
                        ) {
                            RadioButton(selected = idTrabajador == t.idUsuario, onClick = { idTrabajador = t.idUsuario })
                            Text("${t.nombres} ${t.apellidos}")
                        }
                    }

                    Text("Tipo de vehículo", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        resumen.forEach { r ->
                            FilterChip(
                                selected = idTipo == r.idTipoVehiculo,
                                onClick = { idTipo = r.idTipoVehiculo },
                                label = { Text(nombreTipo(r.idTipoVehiculo)) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it },
                        label = { Text("Cantidad de viajes") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (vm.mensajeError.isNotEmpty()) {
                        Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.repartir(idTrabajador, idTipo, cantidad) {
                        mostrarRepartir = false
                        Toast.makeText(context, "Cupos asignados", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Asignar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRepartir = false }) { Text("Cancelar") }
            }
        )
    }
}