package com.example.belmonte.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.belmonte.model.Rol
import com.example.belmonte.navigation.Routes
import com.example.belmonte.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    loginViewModel: LoginViewModel = viewModel()
) {
    val rol by loginViewModel.rolLogueado.collectAsState()

    // Cuando el login es correcto, el rol cambia y navegamos según quién es
    LaunchedEffect(rol) {
        if (rol.isNotEmpty()) {
            val destino = when (rol) {
                Rol.ADMIN -> Routes.inicioAdmin
                Rol.ADMIN_EMPRESA -> Routes.inicioEmpresa
                Rol.CONDUCTOR -> Routes.inicioConductor
                else -> Routes.inicioSolicitante
            }
            navController.navigate(destino) {
                popUpTo(Routes.login) { inclusive = true } // no volver al login con "atrás"
            }
            loginViewModel.limpiarRol()
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo "B" como en el mockup
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("B", color = MaterialTheme.colorScheme.onPrimary, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Belmonte SpA", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Traslados corporativos", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(32.dp))
            Text("bienvenido", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(45.dp))
            OutlinedTextField(
                value = loginViewModel.mail,
                onValueChange = { loginViewModel.cambiarMail(it) },
                label = { Text("Correo") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = loginViewModel.password,
                onValueChange = { loginViewModel.cambiarPassword(it) },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = if (loginViewModel.textoVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { loginViewModel.cambiarVisibilidad() }) {
                        Icon(
                            imageVector = if (loginViewModel.textoVisible) Icons.Filled.VisibilityOff
                            else Icons.Filled.Visibility,
                            contentDescription = "Mostrar contraseña"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (loginViewModel.mensajeError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(loginViewModel.mensajeError, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { loginViewModel.login() },
                enabled = !loginViewModel.cargando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (loginViewModel.cargando) "Conectando..." else "Iniciar sesión", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Usuarios de prueba: clave Password123*",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}