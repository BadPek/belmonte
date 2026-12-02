# Integración App Android ↔ Backend (Retrofit)

## Flujo completo de una petición
```
Pantalla (Compose)  →  ViewModel  →  Repository  →  Api (Retrofit)  →  API Gateway :8080  →  Microservicio  →  MySQL
                                         ↓
                                   Room (copia local)  →  Flow  →  la pantalla se actualiza sola
```

## Dónde está cada pieza (app/app/src/main/...)
| Paso del profe | Archivo |
|---|---|
| 1. Versión en `libs.versions.toml` | `app/gradle/libs.versions.toml` → `retrofit = "3.0.0"` |
| 2. Dependencias | `app/app/build.gradle.kts` → `implementation(libs.retrofit)` y `libs.retrofit.converter.gson` |
| 3. Permitir HTTP local | `res/xml/network_security_config.xml` (10.0.2.2 y localhost) |
| 4. Manifest | `AndroidManifest.xml` → permiso `INTERNET` + `android:networkSecurityConfig` |
| 5. Modelos de la API | `java/.../data/model/` (`UsuarioDto`, `ViajeDto`, `VehiculoDto`, `CobroDto`, `ErrorDto`) |
| 6. Cliente | `java/.../data/remote/RetrofitClient.kt` (`BASE_URL = http://10.0.2.2:8080/`) |
| 7. Interfaces con `@GET/@POST/@PUT` | `java/.../data/remote/UsuarioApi.kt`, `ViajeApi.kt`, `VehiculoApi.kt`, `CobroApi.kt` |
| 8. Repositories | `java/.../data/repository/` (cada uno recibe su Api de `RetrofitClient`) |
| Errores | `java/.../data/remote/ApiError.kt` (lee el JSON de `GlobalExceptionHandler`) |
| Token JWT | `java/.../data/remote/SesionToken.kt` (lo guarda) + interceptor en `RetrofitClient.kt` (lo manda) |

## Caso de uso → código de la app
| CU | ViewModel | Repository → Api | Endpoint |
|---|---|---|---|
| CU-01 Login | `LoginViewModel.login()` | `UsuarioRepository.login()` → `UsuarioApi.login` | `POST /api/v1/usuarios/login` |
| CU-02 Solicitud | `NuevaSolicitudViewModel.enviarSolicitud()` | `ViajeRepository.crear()` | `POST /api/v1/viajes` |
| CU-03 Asignar | `AsignarViewModel.asignar()` | `ViajeRepository.asignar()` | `PUT /api/v1/viajes/{id}/asignar` |
| CU-04 Mis viajes | `ConductorViewModel.refrescar()` | `ViajeRepository.sincronizar()` | `GET /api/v1/viajes?idConductor=` |
| CU-05 Iniciar | `ViajeConductorViewModel.iniciar()` | `ViajeRepository.cambiarEstado(3)` | `PUT /api/v1/viajes/{id}/estado` |
| CU-06 Maps/Waze | `ViajeConductorScreen.abrirMapa()` | — (Intent `geo:`) | — |
| CU-07 Finalizar | `ViajeConductorViewModel.finalizar()` | `ViajeRepository.cambiarEstado(4)` | `PUT /api/v1/viajes/{id}/estado` |
| CU-08 Incidencia | `ViajeConductorViewModel.reportarIncidencia()` | `ViajeRepository.reportarIncidencia()` | `POST /api/v1/viajes/{id}/incidencias` |
| CU-09 Seguimiento | `DetalleViajeViewModel.cargar()` | `sincronizarViaje()` + `sincronizarHistorial()` | `GET /api/v1/viajes/{id}` y `/historial` |
| CU-10 Reasignar | `AsignarViewModel.asignar()` (si está ASIGNADO) | `ViajeRepository.reasignar()` | `PUT /api/v1/viajes/{id}/reasignar` |
| CU-10 A1 Sin choferes | `AsignarViewModel.liberar()` (botón "devolver a pendientes") | `ViajeRepository.liberar()` | `PUT /api/v1/viajes/{id}/liberar` |
| CU-08 (admin ve incidencias) | `AsignarViewModel` (tarjeta roja ⚠ en Asignar/Reasignar) | `sincronizarIncidencias()` | `GET /api/v1/viajes/{id}/incidencias` |

## Seguridad: Spring Security + JWT (CU-01)
```
1. App  --POST /api/v1/usuarios/login {email, contrasena}-->  Gateway (ruta pública)  -->  ms-usuarios
2. ms-usuarios compara la clave con BCrypt y, si está bien, FIRMA un token JWT (JwtService, HMAC-SHA256)
   respuesta: { "token": "eyJ...", "tipo": "Bearer", "expiraEnHoras": 8, "usuario": {...} }
3. La app guarda el token (SesionToken, SharedPreferences)
4. En cada petición, el interceptor de OkHttp (RetrofitClient) agrega:  Authorization: Bearer eyJ...
5. El API Gateway (Spring Security, SeguridadConfig) verifica la firma y el vencimiento:
      válido   -> deja pasar la petición al microservicio
      inválido -> 401 y la petición NUNCA llega al microservicio
6. Cerrar sesión borra el token (UsuarioRepository.cerrarSesion)
```
- **Roles (autorización):** el gateway lee el claim `rol` del token y limita cada endpoint:
  | Acción | Rol permitido |
  |---|---|
  | Crear / desactivar usuarios | `ROLE_ADMIN` |
  | Solicitar viaje (CU-02) | `ROLE_SOLICITANTE`, `ROLE_ADMIN_EMPRESA`, `ROLE_ADMIN` |
  | Asignar / reasignar / devolver a pendientes (CU-03, CU-10) | `ROLE_ADMIN` |
  | Reportar incidencia (CU-08) | `ROLE_CONDUCTOR` |
  | Repartir cupos | `ROLE_ADMIN_EMPRESA`, `ROLE_ADMIN` |
  | Modificar vehículos y cobros | `ROLE_ADMIN` |
  | Consultas (GET) | cualquier rol con token |
  Sin token → **401**. Con token pero sin el rol → **403** ("Tu usuario no tiene permiso para esta acción").
- El token trae: `sub` = idUsuario, `email`, `rol`, fecha de emisión y de vencimiento (8 horas = una jornada).
- ms-usuarios y el gateway comparten la clave secreta (`jwt.secreto`, o variable de entorno `JWT_SECRETO`).
- ¿Por qué se valida en el gateway? Es la única puerta de entrada: se valida una vez y en un solo lugar,
  en vez de repetir la seguridad en los 4 microservicios.
- Archivos backend: `ms-usuarios/.../service/JwtService.java`, `dto/LoginResponseDTO.java`,
  `apigateway/.../config/SeguridadConfig.java`. Test: `JwtServiceTest` (token válido / otra clave falla).
- Swagger (8080): primero ejecutar el login, copiar el `token`, botón **Authorize** y pegarlo.

## BD local (Room) + backend
- **Leer:** las pantallas leen Room con `Flow`. Al abrir cada pantalla de inicio (y con el botón ⟳),
  `SincronizarRepository.sincronizarTodo()` baja del backend lo que ese usuario puede ver y lo guarda en Room.
- **Escribir:** primero va al backend; lo que responde se guarda en Room (`@Insert(onConflict = REPLACE)`).
- **Sin conexión (CU-04 A1):** si el backend no responde, se muestran los datos guardados en Room con el aviso
  "Modo sin conexión".
- **Login:** al iniciar sesión se limpia Room (`clearAllTables`) y se guarda la sesión nueva.

## Errores típicos
| Error | Causa | Solución |
|---|---|---|
| `CLEARTEXT communication not permitted` | Falta `network_security_config` | Revisar paso 3 y 4 |
| `Failed to connect to /10.0.2.2:8080` | Backend o gateway apagado | Levantar los 4 MS + gateway |
| Campos `null` en la app | El nombre del campo no calza con el JSON | Comparar el DTO con Swagger |
| Funciona en debug y no en el APK release | R8 renombró los DTO | `keepRules/rules.keep` ya los protege |

> `10.0.2.2` solo existe en el **emulador**. En un teléfono físico hay que poner la IP del PC (ej. `192.168.1.20`)
> en `BASE_URL` y en `network_security_config.xml`.

## Android 17 y la red local (por qué `targetSdk = 36`)
Desde Android 17 (API 37), una app con `targetSdk = 37` **no puede conectarse a la red local** (incluido `10.0.2.2`,
que es el PC visto desde el emulador) si no pide el permiso `ACCESS_LOCAL_NETWORK`. El síntoma es
"Sin conexión al servidor central" aunque el backend responda en el navegador. Con `targetSdk = 36` la app mantiene
el acceso (permiso implícito por tener `INTERNET`). `compileSdk` sigue en 37.

## Notificaciones
- `AndroidManifest.xml`: permiso `POST_NOTIFICATIONS`.
- `MainActivity.kt`: al abrir la app se pide el permiso (`rememberLauncherForActivityResult` + `RequestPermission`).
- `notificaciones/Notificaciones.kt`: crea el canal "Viajes" y muestra la notificación.
- Conductor: aviso "Nuevo viaje asignado" al sincronizar. Solicitante: aviso cuando su viaje cambia de estado.

## Mapa (MapLibre, igual que AppOpenMap del profe)
- `libs.versions.toml`: `maplibreCompose = "0.20.0"` + bibliotecas `maplibre-compose` y `maplibre-runtime`
  (Kotlin subió a 2.4.21, la misma versión del proyecto del profe).
- `view/MapaViaje.kt`: mapa con marcador verde (origen), rojo (destino) y línea de la ruta, usando las
  coordenadas que vienen del backend. Se muestra en el detalle del viaje (solicitante) y en el viaje del conductor.
- Los mapas base salen de `tiles.openfreemap.org` (HTTPS, por eso no va en network_security_config).

## Usuarios: listar, crear, desactivar y cambiar contraseña
| Qué | Pantalla / ViewModel | Endpoint |
|---|---|---|
| Admin ve todos los usuarios agrupados por empresa (desplegables) y con filtro por rol | `UsuariosScreen` / `UsuariosViewModel` (botón "Usuarios" en AdminScreen) | `GET /api/v1/usuarios` → se guarda en Room |
| Admin crea usuario | `NuevoUsuarioScreen` / `NuevoUsuarioViewModel` (botón "Nuevo usuario" en AdminScreen) | `POST /api/v1/usuarios` |
| Admin desactiva / activa (borrado lógico) | Botón "Desactivar" en cada tarjeta de `UsuariosScreen` / `UsuariosViewModel.cambiarActivo` | `PUT /api/v1/usuarios/{id}/activo?activo=false` |
| Cambiar contraseña | Ícono de llave en la barra (`DialogoCambiarContrasena` en Componentes.kt) / `CuentaViewModel` | `PUT /api/v1/usuarios/{id}/contrasena` |

### ¿Por qué desactivar y no borrar?
Un usuario tiene viajes, historial de estados, incidencias y cobros que apuntan a él (llaves foráneas).
Si se borrara la fila, MySQL lo rechaza o los viajes quedan sin dueño. Por eso se hace un **borrado lógico**:
la columna `usuarios.activo` pasa a `false`, el login lo rechaza (`UsuarioServiceImpl.login`) y en la app
los conductores inactivos ya no aparecen para asignar viajes (`UsuarioDao.usuarioListarPorRol ... AND activo = 1`).
Se puede revertir con "Activar". El admin no puede desactivarse a sí mismo.

Room pasó a la versión 2 (columna nueva `activo`) con `fallbackToDestructiveMigration(true)`:
como Room es solo una copia del backend, si cambia la estructura se borra y se vuelve a llenar al sincronizar.

## Sin señal (CU-04 A1, CU-05 A1 y CU-08 A1)
- **Ver (CU-04 A1):** sin conexión se muestran los datos guardados en Room con el aviso "Modo sin conexión".
- **Iniciar / finalizar (CU-05 A1) y reportar incidencia (CU-08 A1):** si Retrofit lanza `IOException`
  (no hay red), `ViajeConductorViewModel` llama a `ViajeRepository.cambiarEstadoSinConexion()` o
  `reportarIncidenciaSinConexion()`: el cambio se aplica **en Room** (la pantalla lo muestra al tiro) y se guarda
  en la tabla **`operaciones_pendientes`** (`model/OperacionPendiente.kt`).
- **Al volver la señal:** `SincronizarRepository.sincronizarTodo()` (al abrir las pantallas o con ⟳) llama
  primero a `ViajeRepository.enviarPendientes()`, que manda las operaciones **en el mismo orden** en que se
  hicieron. Si todavía no hay red, no se borra nada. Si el backend rechaza una (ej. el viaje fue reasignado),
  se descarta para no trabar la cola.
- Room pasó a la versión 3 por la tabla nueva.
