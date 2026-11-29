package com.example.belmonte.model

// Lugar frecuente con sus coordenadas (no es tabla, es una lista fija)
data class Lugar(
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

object Lugares {
    val lista = listOf(
        Lugar("Av. Apoquindo 4500, Las Condes", -33.4130, -70.5830),
        Lugar("Av. Providencia 1208, Providencia", -33.4280, -70.6140),
        Lugar("Aeropuerto AMB, Pudahuel", -33.3930, -70.7858),
        Lugar("Huérfanos 1160, Santiago", -33.4385, -70.6540),
        Lugar("Av. Kennedy 9001, Las Condes", -33.3900, -70.5470),
        Lugar("Ciudad Empresarial, Huechuraba", -33.3920, -70.6230),
        Lugar("Estación Central, Santiago", -33.4510, -70.6790),
        Lugar("Bodega Av. Pajaritos 3000, Maipú", -33.4850, -70.7480),
        Lugar("Faena Andes Sur, Rancagua", -34.1700, -70.7440),
        Lugar("Puerto de Valparaíso", -33.0380, -71.6270)
    )
}