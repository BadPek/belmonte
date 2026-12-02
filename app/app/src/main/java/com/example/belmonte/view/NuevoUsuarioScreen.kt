package com.example.belmonte.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.viewmodel.NuevoUsuarioViewModel

// Formulario del admin de Belmonte para crear un usuario (cualquier rol)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoUsuarioScreen(
    navController: NavController,
    nuevoUsuarioViewModel: NuevoUsuarioViewModel = viewModel()
) {
    val vm = nuevoUsuarioViewModel
    val empresas by vm.empresas.collectAsState()
    val context = LocalContext.current

    // Cuando el backend lo crea, avisamos y volvemos
    LaunchedEffect(vm.creado) {
        if (vm.creado.isNotEmpty()) {
            Toast.makeText(context, "Usuario creado: ${vm.creado}", Toast.LENGTH_LONG).show()
            navController.popBackStack()
        }
    }

    val roles = listOf(1 to "Admin Belmonte", 2 to "Admin empresa", 3 to "Solicitante", 4 to "Conductor")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo usuario") },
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
            // Rol (en filas de a 2)
            Text("Rol", fontWeight = FontWeight.Bold)
            roles.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { (id, texto) ->
                        FilterChip(
                            selected = vm.idRol == id,
                            onClick = { vm.cambiarRol(id) },
                            label = { Text(texto) }
                        )
                    }
                }
            }

            // Empresa: solo admin de empresa y solicitante
            if (vm.necesitaEmpresa()) {
                Text("Empresa", fontWeight = FontWeight.Bold)
                if (empresas.isEmpty()) {
                    Text("No hay empresas cargadas: vuelve al inicio y aprieta Actualizar",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                }
                empresas.forEach { empresa ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = vm.idEmpresa == empresa.idEmpresa,
                            onClick = { vm.idEmpresa = empresa.idEmpresa }
                        )
                        Text(empresa.razonSocial)
                    }
                }
            }

            OutlinedTextField(
                value = vm.nombres, onValueChange = { vm.nombres = it },
                label = { Text("Nombres") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.apellidos, onValueChange = { vm.apellidos = it },
                label = { Text("Apellidos") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.rut, onValueChange = { vm.rut = it },
                label = { Text("RUT (ej: 12345678-9)") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.email, onValueChange = { vm.email = it },
                label = { Text("Correo (será su usuario)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.telefono, onValueChange = { vm.telefono = it },
                label = { Text("Teléfono") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            // Licencia: solo conductores (se guarda en la tabla conductores)
            if (vm.idRol == 4) {
                OutlinedTextField(
                    value = vm.claseLicencia, onValueChange = { vm.claseLicencia = it },
                    label = { Text("Clase de licencia (A2, A3, A4...)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = vm.contrasena, onValueChange = { vm.contrasena = it },
                label = { Text("Contraseña inicial (mínimo 8)") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Text("El usuario puede cambiarla después con el ícono de la llave.",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (vm.mensajeError.isNotEmpty()) {
                Text(vm.mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { vm.crear() },
                enabled = !vm.enviando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (vm.enviando) "Creando..." else "Crear usuario", fontSize = 16.sp)
            }
        }
    }
}
