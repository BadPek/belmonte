package com.example.belmonte.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.Rol
import com.example.belmonte.model.Usuario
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

// Admin de Belmonte: ve todos los usuarios agrupados por empresa (desplegables),
// puede filtrar por rol, crear uno nuevo y desactivar / activar.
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

    // Grupos por empresa. El personal de Belmonte (idEmpresa = null) usa la clave 0 y va primero.
    val grupos: List<Pair<Long, List<Usuario>>> = filtrados
        .groupBy { it.idEmpresa ?: 0L }
        .toList()
        .sortedBy { (idEmpresa, _) ->
            if (idEmpresa == 0L) "" else empresas.firstOrNull { it.idEmpresa == idEmpresa }?.razonSocial ?: "zzz"
        }

    fun nombreEmpresa(idEmpresa: Long) =
        if (idEmpresa == 0L) "Belmonte SpA"
        else empresas.firstOrNull { it.idEmpresa == idEmpresa }?.razonSocial ?: "Empresa $idEmpresa"

    // Qué empresas están desplegadas (se guarda solo mientras la pantalla está abierta)
    var abiertas by remember { mutableStateOf(setOf<Long>()) }

    // Usuario al que se le va a cambiar el estado (abre el diálogo de confirmación)
    var aConfirmar by remember { mutableStateOf<Usuario?>(null) }

    aConfirmar?.let { usuario ->
        val desactivar = usuario.activo
        AlertDialog(
            onDismissRequest = { aConfirmar = null },
            title = { Text(if (desactivar) "Desactivar usuario" else "Activar usuario") },
            text = {
                Text(
                    if (desactivar)
                        "${usuario.nombres} ${usuario.apellidos} ya no podrá iniciar sesión. " +
                        "Sus viajes e historial se conservan. Puedes volver a activarlo cuando quieras."
                    else
                        "${usuario.nombres} ${usuario.apellidos} podrá volver a iniciar sesión."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.cambiarActivo(usuario, !desactivar)
                    aConfirmar = null
                }) { Text(if (desactivar) "Desactivar" else "Activar") }
            },
            dismissButton = {
                TextButton(onClick = { aConfirmar = null }) { Text("Cancelar") }
            }
        )
    }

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

            if (grupos.isEmpty()) {
                item { Text("No hay usuarios para mostrar", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            grupos.forEach { (idEmpresa, lista) ->
                // Con un filtro de rol activo se despliegan todas, para ver el resultado altiro
                val abierta = idEmpresa in abiertas || vm.filtroRol != null

                // Encabezado de la empresa: al tocarlo se despliega / pliega
                item(key = "empresa-$idEmpresa") {
                    EncabezadoEmpresa(
                        nombre = nombreEmpresa(idEmpresa),
                        cantidad = lista.size,
                        abierta = abierta,
                        onClick = {
                            abiertas = if (idEmpresa in abiertas) abiertas - idEmpresa else abiertas + idEmpresa
                        }
                    )
                }

                if (abierta) {
                    items(lista, key = { it.idUsuario }) { usuario ->
                        TarjetaUsuario(
                            usuario = usuario,
                            puedeDesactivar = usuario.idUsuario != vm.idPropio,
                            onCambiarEstado = { aConfirmar = usuario }
                        )
                    }
                }
            }

            // Espacio para que el botón flotante no tape el último
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun EncabezadoEmpresa(nombre: String, cantidad: Int, abierta: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Business, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    if (cantidad == 1) "1 usuario" else "$cantidad usuarios",
                    fontSize = 13.sp
                )
            }
            Icon(
                if (abierta) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (abierta) "Plegar" else "Desplegar"
            )
        }
    }
}

@Composable
private fun TarjetaUsuario(usuario: Usuario, puedeDesactivar: Boolean, onCambiarEstado: () -> Unit) {
    Card(
        // Los inactivos se ven "apagados"
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp)
            .alpha(if (usuario.activo) 1f else 0.5f),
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!usuario.activo) {
                    Text("Inactivo", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.weight(1f))
                // El admin no puede desactivarse a sí mismo
                if (puedeDesactivar) {
                    TextButton(onClick = onCambiarEstado) {
                        Text(
                            if (usuario.activo) "Desactivar" else "Activar",
                            color = if (usuario.activo) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
