package com.example.belmonte.database

import com.example.belmonte.model.AsignacionCupo
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CobroCupo
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Rol
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Vehiculo
import com.example.belmonte.model.Viaje

// Datos 100% ficticios para probar la app
object DatosPrueba {

    suspend fun cargar(db: AppDatabase) {
        val usuarioDao = db.usuarioDao()
        val viajeDao = db.viajeDao()
        val vehiculoDao = db.vehiculoDao()
        val cobroDao = db.cobroDao()

        // Si ya hay usuarios, los datos ya se cargaron antes -> no hacer nada
        if (usuarioDao.usuarioContar() > 0) return

        // ---------- EMPRESAS ----------
        usuarioDao.empresaAlmacenarTodos(listOf(
            Empresa(1, "76.123.456-7", "Minera Andes Sur SpA", "+56222334455", "contacto@andessur.test"),
            Empresa(2, "77.654.321-K", "Consultora Pacífico Austral Ltda.", "+56224455667", "contacto@pacifico.test")
        ))

        // ---------- USUARIOS (todos con clave 1234) ----------
        usuarioDao.usuarioAlmacenarTodos(listOf(
            Usuario(1, "11.111.111-1", "Valentina", "Rojas", "admin@belmonte.test", "1234", "+56911111111", Rol.ADMIN, null),
            Usuario(2, "12.222.222-2", "Tomás", "Fuentes", "tomas@andessur.test", "1234", "+56922222222", Rol.ADMIN_EMPRESA, 1),
            Usuario(3, "13.333.333-3", "Daniela", "Soto", "daniela@andessur.test", "1234", "+56933333333", Rol.SOLICITANTE, 1),
            Usuario(4, "14.444.444-4", "Ignacio", "Vera", "ignacio@pacifico.test", "1234", "+56944444444", Rol.ADMIN_EMPRESA, 2),
            Usuario(5, "15.555.555-5", "Fernanda", "Muñoz", "fernanda@pacifico.test", "1234", "+56955555555", Rol.SOLICITANTE, 2),
            Usuario(6, "16.666.666-6", "Miguel", "Torres", "miguel@belmonte.test", "1234", "+56966666666", Rol.CONDUCTOR, null),
            Usuario(7, "17.777.777-7", "Pedro", "Lagos", "pedro@belmonte.test", "1234", "+56977777777", Rol.CONDUCTOR, null),
            Usuario(8, "18.888.888-8", "Jorge", "Pérez", "jorge@belmonte.test", "1234", "+56988888888", Rol.CONDUCTOR, null),
            Usuario(9, "19.999.999-9", "Luis", "Contreras", "luis@belmonte.test", "1234", "+56999999999", Rol.CONDUCTOR, null)
        ))

        // ---------- TIPOS DE VEHÍCULO (tope de km y valor por km extra) ----------
        vehiculoDao.tipoAlmacenarTodos(listOf(
            TipoVehiculo(1, "AUTO", "Auto", "Hasta 4 pasajeros", 40, 1100),
            TipoVehiculo(2, "VAN", "Van", "Hasta 12 pasajeros", 40, 1600),
            TipoVehiculo(3, "CAMION", "Camión", "Traslado de materiales", 60, 2500)
        ))

        // ---------- VEHÍCULOS (flota de Belmonte) ----------
        vehiculoDao.vehiculoAlmacenarTodos(listOf(
            Vehiculo(1, 1, "KR-TW-21", "Toyota", "Camry", 2023, "Negro", 4),
            Vehiculo(2, 1, "LK-JH-44", "Hyundai", "Santa Fe", 2022, "Gris", 4),
            Vehiculo(3, 2, "PX-RT-89", "Mercedes-Benz", "Vito", 2023, "Blanco", 12),
            Vehiculo(4, 3, "JT-KL-52", "Hyundai", "HD65", 2021, "Blanco", 2)
        ))

        // ---------- VIAJES ----------
        viajeDao.viajeAlmacenarTodos(listOf(
            Viaje(
                idViaje = 101, idSolicitante = 3, idEmpresa = 1, idTipoVehiculo = 1,
                estado = EstadoViaje.PENDIENTE,
                nombrePasajero = "Daniela Soto", telefonoPasajero = "+56933333333",
                cantidadPasajeros = 1, descripcionCarga = null,
                fechaServicio = "2026-10-29", horaServicio = "07:30",
                direccionOrigen = "Av. Apoquindo 4500, Las Condes", latitudOrigen = -33.4130, longitudOrigen = -70.5830,
                direccionDestino = "Aeropuerto AMB, Pudahuel", latitudDestino = -33.3930, longitudDestino = -70.7858,
                numeroVuelo = "LA452", observaciones = "Lleva maleta grande",
                distanciaKm = 19.0, kmExtra = 0.0, cargoExtra = 0
            ),
            Viaje(
                idViaje = 102, idSolicitante = 5, idEmpresa = 2, idTipoVehiculo = 1,
                idConductor = 6, idVehiculo = 1, estado = EstadoViaje.ASIGNADO,
                nombrePasajero = "Fernanda Muñoz", telefonoPasajero = "+56955555555",
                cantidadPasajeros = 1, descripcionCarga = null,
                fechaServicio = "2026-10-28", horaServicio = "09:00",
                direccionOrigen = "Av. Providencia 1208, Providencia", latitudOrigen = -33.4280, longitudOrigen = -70.6140,
                direccionDestino = "Huérfanos 1160, Santiago", latitudDestino = -33.4385, longitudDestino = -70.6540,
                numeroVuelo = null, observaciones = null,
                distanciaKm = 3.9, kmExtra = 0.0, cargoExtra = 0
            ),
            Viaje(
                idViaje = 103, idSolicitante = 3, idEmpresa = 1, idTipoVehiculo = 1,
                idConductor = 7, idVehiculo = 2, estado = EstadoViaje.EN_CURSO,
                nombrePasajero = "Daniela Soto", telefonoPasajero = "+56933333333",
                cantidadPasajeros = 2, descripcionCarga = null,
                fechaServicio = "2026-10-28", horaServicio = "10:15",
                direccionOrigen = "Av. Apoquindo 4500, Las Condes", latitudOrigen = -33.4130, longitudOrigen = -70.5830,
                direccionDestino = "Av. Kennedy 9001, Las Condes", latitudDestino = -33.3900, longitudDestino = -70.5470,
                numeroVuelo = null, observaciones = "Reunión con cliente",
                distanciaKm = 4.2, kmExtra = 0.0, cargoExtra = 0
            ),
            Viaje(
                idViaje = 104, idSolicitante = 3, idEmpresa = 1, idTipoVehiculo = 1,
                idConductor = 6, idVehiculo = 1, estado = EstadoViaje.FINALIZADO,
                nombrePasajero = "Daniela Soto", telefonoPasajero = "+56933333333",
                cantidadPasajeros = 1, descripcionCarga = null,
                fechaServicio = "2026-10-20", horaServicio = "08:00",
                direccionOrigen = "Av. Apoquindo 4500, Las Condes", latitudOrigen = -33.4130, longitudOrigen = -70.5830,
                direccionDestino = "Ciudad Empresarial, Huechuraba", latitudDestino = -33.3920, longitudDestino = -70.6230,
                numeroVuelo = null, observaciones = null,
                distanciaKm = 4.4, kmExtra = 0.0, cargoExtra = 0
            ),
            Viaje(
                idViaje = 105, idSolicitante = 3, idEmpresa = 1, idTipoVehiculo = 2,
                idConductor = 8, idVehiculo = 3, estado = EstadoViaje.FINALIZADO,
                nombrePasajero = "Equipo de auditoría", telefonoPasajero = "+56933333333",
                cantidadPasajeros = 6, descripcionCarga = null,
                fechaServicio = "2026-10-21", horaServicio = "06:30",
                direccionOrigen = "Av. Apoquindo 4500, Las Condes", latitudOrigen = -33.4130, longitudOrigen = -70.5830,
                direccionDestino = "Aeropuerto AMB, Pudahuel", latitudDestino = -33.3930, longitudDestino = -70.7858,
                numeroVuelo = "JA301", observaciones = null,
                distanciaKm = 19.0, kmExtra = 0.0, cargoExtra = 0
            ),
            Viaje(
                idViaje = 106, idSolicitante = 5, idEmpresa = 2, idTipoVehiculo = 1,
                estado = EstadoViaje.CANCELADO,
                nombrePasajero = "Fernanda Muñoz", telefonoPasajero = "+56955555555",
                cantidadPasajeros = 1, descripcionCarga = null,
                fechaServicio = "2026-10-24", horaServicio = "18:00",
                direccionOrigen = "Av. Providencia 1208, Providencia", latitudOrigen = -33.4280, longitudOrigen = -70.6140,
                direccionDestino = "Estación Central, Santiago", latitudDestino = -33.4510, longitudDestino = -70.6790,
                numeroVuelo = null, observaciones = "Se canceló la reunión",
                distanciaKm = 6.5, kmExtra = 0.0, cargoExtra = 0
            ),
            Viaje(
                idViaje = 107, idSolicitante = 3, idEmpresa = 1, idTipoVehiculo = 3,
                idConductor = 9, idVehiculo = 4, estado = EstadoViaje.FINALIZADO,
                nombrePasajero = "Jefe de faena (recibe)", telefonoPasajero = "+56933333333",
                cantidadPasajeros = 0, descripcionCarga = "20 cajas de repuestos",
                fechaServicio = "2026-10-22", horaServicio = "07:00",
                direccionOrigen = "Bodega Av. Pajaritos 3000, Maipú", latitudOrigen = -33.4850, longitudOrigen = -70.7480,
                direccionDestino = "Faena Andes Sur, Rancagua", latitudDestino = -34.1700, longitudDestino = -70.7440,
                numeroVuelo = null, observaciones = null,
                distanciaKm = 76.18, kmExtra = 16.18, cargoExtra = 40450
            )
        ))

        // ---------- HISTORIAL DE ESTADOS ----------
        viajeDao.historialAlmacenarTodos(listOf(
            HistorialEstado(0, 101, EstadoViaje.PENDIENTE, 3, "2026-10-25 10:00", "Solicitud creada"),
            HistorialEstado(0, 102, EstadoViaje.PENDIENTE, 5, "2026-10-24 15:00", "Solicitud creada"),
            HistorialEstado(0, 102, EstadoViaje.ASIGNADO, 1, "2026-10-24 16:30", "Asignado a Miguel Torres"),
            HistorialEstado(0, 103, EstadoViaje.PENDIENTE, 3, "2026-10-26 09:00", "Solicitud creada"),
            HistorialEstado(0, 103, EstadoViaje.ASIGNADO, 1, "2026-10-26 11:00", "Asignado a Pedro Lagos"),
            HistorialEstado(0, 103, EstadoViaje.EN_CURSO, 7, "2026-10-28 10:10", "Conductor inició el viaje"),
            HistorialEstado(0, 106, EstadoViaje.PENDIENTE, 5, "2026-10-22 12:00", "Solicitud creada"),
            HistorialEstado(0, 106, EstadoViaje.CANCELADO, 5, "2026-10-23 09:00", "Cancelado por el solicitante")
        ))

        // ---------- INCIDENCIAS ----------
        viajeDao.incidenciaAlmacenarTodos(listOf(
            Incidencia(0, 103, 7, "TRAFICO", "Taco en Av. Kennedy, llegada con 10 min de retraso", "2026-10-28 10:30"),
            Incidencia(0, 105, 8, "PASAJERO", "Un pasajero llegó 15 min tarde al punto de encuentro", "2026-10-21 06:45")
        ))

        // ---------- COBROS (paquetes de octubre, ya pagados) ----------
        cobroDao.cobroAlmacenarTodos(listOf(
            Cobro(1, 1, "2026-10", "PAQUETE", 5000000, "PAGADO", "2026-10-01"),
            Cobro(2, 2, "2026-10", "PAQUETE", 1800000, "PAGADO", "2026-10-01")
        ))

        // ---------- QUÉ INCLUYE CADA PAQUETE ----------
        cobroDao.cobroCupoAlmacenarTodos(listOf(
            CobroCupo(1, 1, 1, 30),   // Andes Sur: 30 auto
            CobroCupo(2, 1, 2, 20),   // Andes Sur: 20 van
            CobroCupo(3, 1, 3, 10),   // Andes Sur: 10 camión
            CobroCupo(4, 2, 1, 15),   // Pacífico: 15 auto
            CobroCupo(5, 2, 2, 5)     // Pacífico: 5 van
        ))

        // ---------- CUPOS REPARTIDOS A CADA TRABAJADOR ----------
        cobroDao.asignacionAlmacenarTodos(listOf(
            AsignacionCupo(0, 1, 3, 10),  // Daniela: 10 auto
            AsignacionCupo(0, 2, 3, 5),   // Daniela: 5 van
            AsignacionCupo(0, 3, 3, 3),   // Daniela: 3 camión
            AsignacionCupo(0, 1, 2, 5),   // Tomás: 5 auto
            AsignacionCupo(0, 4, 5, 8),   // Fernanda: 8 auto
            AsignacionCupo(0, 5, 5, 2),   // Fernanda: 2 van
            AsignacionCupo(0, 4, 4, 3)    // Ignacio: 3 auto
        ))
    }
}