package com.example.belmonte.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.belmonte.viewmodel.CuentaViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.belmonte.R
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.Viaje
import com.example.belmonte.ui.theme.*

// Logo Belmonte (res/drawable/ic_logo_belmonte.xml): ruta origen -> destino
@Composable
fun LogoB(tamano: Dp) {
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(RoundedCornerShape(tamano * 0.25f))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_belmonte),
            contentDescription = "Logo Belmonte",
            modifier = Modifier.size(tamano * 0.8f)
        )
    }
}

// Barra superior: logo + "Belmonte SpA" + botón actualizar (opcional) + botón cerrar sesión
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraBelmonte(subtitulo: String, onActualizar: (() -> Unit)? = null, onCerrarSesion: () -> Unit) {
    var cambiarClave by remember { mutableStateOf(false) }
    if (cambiarClave) {
        DialogoCambiarContrasena(onCerrar = { cambiarClave = false })
    }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LogoB(36.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Belmonte SpA", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(subtitulo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        actions = {
            // Vuelve a pedir los datos al backend
            if (onActualizar != null) {
                IconButton(onClick = onActualizar) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                }
            }
            // Cambiar mi contraseña
            IconButton(onClick = { cambiarClave = true }) {
                Icon(Icons.Filled.Key, contentDescription = "Cambiar contraseña")
            }
            IconButton(onClick = onCerrarSesion) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
            }
        }
    )
}

// Ventana para cambiar la contraseña (PUT /api/v1/usuarios/{id}/contrasena)
@Composable
fun DialogoCambiarContrasena(onCerrar: () -> Unit, vm: CuentaViewModel = viewModel()) {
    val cerrar = {
        vm.limpiar()
        onCerrar()
    }
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text(if (vm.listo) "Contraseña actualizada" else "Cambiar contraseña") },
        text = {
            if (vm.listo) {
                Text("Desde ahora inicia sesión con tu contraseña nueva.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = vm.actual, onValueChange = { vm.actual = it },
                        label = { Text("Contraseña actual") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                    OutlinedTextField(
                        value = vm.nueva, onValueChange = { vm.nueva = it },
                        label = { Text("Nueva (mínimo 8)") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                    OutlinedTextField(
                        value = vm.repetir, onValueChange = { vm.repetir = it },
                        label = { Text("Repite la nueva") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                    if (vm.mensajeError.isNotEmpty()) {
                        Text(vm.mensajeError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            if (vm.listo) {
                TextButton(onClick = cerrar) { Text("Listo") }
            } else {
                TextButton(onClick = { vm.guardar() }, enabled = !vm.enviando) {
                    Text(if (vm.enviando) "Guardando..." else "Guardar")
                }
            }
        },
        dismissButton = {
            if (!vm.listo) TextButton(onClick = cerrar) { Text("Cancelar") }
        }
    )
}

// Etiqueta de color según el estado del viaje
@Composable
fun EtiquetaEstado(estado: String) {
    val (texto, color) = when (estado) {
        EstadoViaje.PENDIENTE -> "Pendiente" to Naranjo
        EstadoViaje.ASIGNADO -> "Asignado" to AzulClaro
        EstadoViaje.EN_CURSO -> "En curso" to Amarillo
        EstadoViaje.FINALIZADO -> "Finalizado" to VerdeOk
        else -> "Cancelado" to RojoError
    }
    Text(
        text = texto,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// Convierte el id del tipo en su nombre
fun nombreTipo(idTipo: Int): String = when (idTipo) {
    1 -> "Auto"
    2 -> "Van"
    else -> "Camión"
}

// Tarjeta de un viaje (como las del mockup)
@Composable
fun TarjetaViaje(viaje: Viaje, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Viaje #${viaje.idViaje} · ${nombreTipo(viaje.idTipoVehiculo)}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                EtiquetaEstado(viaje.estado)
            }
            Spacer(modifier = Modifier.height(10.dp))
            FilaIcono(Icons.Filled.TripOrigin, viaje.direccionOrigen)
            FilaIcono(Icons.Filled.Place, viaje.direccionDestino)
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline)
            FilaIcono(Icons.Filled.Schedule, "${viaje.fechaServicio} · ${viaje.horaServicio}")
        }
    }
}

// Ícono pequeño + texto gris
@Composable
fun FilaIcono(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(texto, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// 40450 -> "$40.450"
fun formatoPesos(monto: Int): String = "$" + "%,d".format(monto).replace(',', '.')

// Tarjeta con título (para agrupar información)
@Composable
fun Seccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            contenido()
        }
    }
}

// Caja con un número grande y un título abajo
@Composable
fun CajaDato(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(titulo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Aviso arriba de la pantalla cuando el backend no responde (CU-04 A1: "Modo sin conexión")
@Composable
fun AvisoConexion(mensaje: String) {
    if (mensaje.isEmpty()) return
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(modifier = Modifier.width(8.dp))
            Text(mensaje, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 13.sp)
        }
    }
}
