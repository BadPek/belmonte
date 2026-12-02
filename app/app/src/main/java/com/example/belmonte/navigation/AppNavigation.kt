package com.example.belmonte.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.belmonte.view.AdminScreen
import com.example.belmonte.view.AsignarScreen
import com.example.belmonte.view.ConductorScreen
import com.example.belmonte.view.DetalleViajeScreen
import com.example.belmonte.view.EmpresaScreen
import com.example.belmonte.view.LoginScreen
import com.example.belmonte.view.NuevaSolicitudScreen
import com.example.belmonte.view.NuevoUsuarioScreen
import com.example.belmonte.view.QrScreen
import com.example.belmonte.view.SolicitanteScreen
import com.example.belmonte.view.UsuariosScreen
import com.example.belmonte.view.ViajeConductorScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.login) {
        composable(Routes.login) { LoginScreen(navController) }

        // ---------- Solicitante ----------
        composable(Routes.inicioSolicitante) { SolicitanteScreen(navController) }
        composable(Routes.nuevaSolicitud) { NuevaSolicitudScreen(navController) }
        composable(
            route = "${Routes.detalleViaje}/{idViaje}",
            arguments = listOf(navArgument("idViaje") { type = NavType.LongType })
        ) { backStackEntry ->
            val idViaje = backStackEntry.arguments?.getLong("idViaje") ?: 0L
            DetalleViajeScreen(navController, idViaje)
        }
        composable("${Routes.qr}/{patente}") { backStackEntry ->
            val patente = backStackEntry.arguments?.getString("patente") ?: ""
            QrScreen(patenteEsperada = patente)
        }

        // ---------- Admin Belmonte ----------
        composable(Routes.inicioAdmin) { AdminScreen(navController) }
        composable(Routes.usuarios) { UsuariosScreen(navController) }
        composable(Routes.nuevoUsuario) { NuevoUsuarioScreen(navController) }
        composable(
            route = "${Routes.asignarViaje}/{idViaje}",
            arguments = listOf(navArgument("idViaje") { type = NavType.LongType })
        ) { backStackEntry ->
            val idViaje = backStackEntry.arguments?.getLong("idViaje") ?: 0L
            AsignarScreen(navController, idViaje)
        }

        // ---------- Conductor ----------
        composable(Routes.inicioConductor) { ConductorScreen(navController) }
        composable(
            route = "${Routes.viajeConductor}/{idViaje}",
            arguments = listOf(navArgument("idViaje") { type = NavType.LongType })
        ) { backStackEntry ->
            val idViaje = backStackEntry.arguments?.getLong("idViaje") ?: 0L
            ViajeConductorScreen(navController, idViaje)
        }

        // ---------- Admin empresa ----------
        composable(Routes.inicioEmpresa) { EmpresaScreen(navController) }
    }
}