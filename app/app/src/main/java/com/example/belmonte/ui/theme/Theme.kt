package com.example.belmonte.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta oscura, igual al mockup
private val BelmonteColors = darkColorScheme(
    primary = AzulBelmonte,
    onPrimary = Color.White,
    primaryContainer = AzulEtiqueta,
    onPrimaryContainer = AzulClaro,
    secondary = AzulClaro,
    background = FondoOscuro,
    onBackground = TextoClaro,
    surface = FondoOscuro,
    onSurface = TextoClaro,
    surfaceVariant = Tarjeta,
    onSurfaceVariant = GrisTexto,
    outline = Borde,
    error = RojoError
)

@Composable
fun BelmonteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BelmonteColors,
        typography = Typography,
        content = content
    )
}