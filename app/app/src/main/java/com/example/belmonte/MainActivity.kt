package com.example.belmonte

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.enableEdgeToEdge
import com.example.belmonte.data.remote.SesionToken
import com.example.belmonte.navigation.AppNavigation
import com.example.belmonte.ui.theme.BelmonteTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Token JWT guardado (para que Retrofit lo mande en cada petición)
        SesionToken.init(this)
        setContent {
            // Ventana "¿Permitir que Belmonte te envíe notificaciones?" (permiso en tiempo de ejecución)
            val permisoNotificaciones = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { concedido ->
                println("FSR: permiso de notificaciones -> $concedido")
            }
            LaunchedEffect(Unit) {
                permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
            }

            BelmonteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}