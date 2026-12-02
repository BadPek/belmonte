# Backend Belmonte — Microservicios Spring Boot (Java 21 + Maven + MySQL)

Base: proyecto v2 de Joaquín (estructura controller / service / repository / dto / model),
corregido para que calce con `belmonte_db` (script v4) y completado con lo que usa la app.

## Servicios

| Servicio | Puerto | Tablas | Swagger |
|---|---|---|---|
| **apigateway** | 8080 | — (redirige) | — |
| ms-usuarios | 8081 | usuarios, roles, empresas | http://localhost:8081/swagger-ui.html |
| ms-viajes | 8082 | viajes, historial_estados_viaje, historial_reasignaciones, incidencias | http://localhost:8082/swagger-ui.html |
| ms-vehiculos | 8083 | vehiculos, tipos_vehiculo | http://localhost:8083/swagger-ui.html |
| ms-cobros | 8084 | cobros, cobro_cupos, asignaciones_cupo | http://localhost:8084/swagger-ui.html |

**La app Android llama siempre al gateway (8080).** El gateway (`apigateway/src/main/resources/application.yaml`)
manda cada ruta a su microservicio según el path.

## Endpoints

### ms-usuarios
| Método | Ruta | Para qué |
|---|---|---|
| POST | `/api/v1/usuarios/login` | Login (email + contraseña, BCrypt). 401 si falla |
| GET | `/api/v1/usuarios` · `?idRol=4` · `?idEmpresa=1` | Listar / conductores / trabajadores de una empresa |
| GET | `/api/v1/usuarios/{id}` | Un usuario |
| POST · PUT · DELETE | `/api/v1/usuarios` · `/{id}` | CRUD |
| GET | `/api/v1/empresas` · `/{id}` | Empresas cliente |

### ms-viajes
| Método | Ruta | Para qué |
|---|---|---|
| POST | `/api/v1/viajes` | Pedir un viaje (queda PENDIENTE, calcula distancia y cargo extra) |
| GET | `/api/v1/viajes` · `?idSolicitante=` · `?idConductor=` · `?idEmpresa=` · `?idEstado=` | Listar con filtro |
| GET | `/api/v1/viajes/{id}` | Detalle |
| PUT | `/api/v1/usuarios/{id}/contrasena` | Cambiar contraseña (revisa la actual con BCrypt) |
| PUT | `/api/v1/viajes/{id}/asignar` | Admin asigna conductor y vehículo (solo PENDIENTE) |
| PUT | `/api/v1/viajes/{id}/reasignar` | Admin cambia el conductor de un viaje ASIGNADO, con motivo |
| GET | `/api/v1/viajes/{id}/reasignaciones` | Historial de reasignaciones |
| PUT | `/api/v1/viajes/{id}/estado` | Iniciar (3), finalizar (4), cancelar (5) |
| GET | `/api/v1/viajes/{id}/historial` | Seguimiento |
| GET · POST | `/api/v1/viajes/{id}/incidencias` | Incidencias del conductor |

### ms-vehiculos
| Método | Ruta | Para qué |
|---|---|---|
| GET | `/api/v1/vehiculos` · `?idTipoVehiculo=3` | Flota / por tipo |
| GET | `/api/v1/vehiculos/{id}` · `/patente/{patente}` | Un vehículo (la patente la usa el QR) |
| POST · PUT · DELETE | `/api/v1/vehiculos` · `/{id}` | CRUD |
| GET | `/api/v1/tipos-vehiculo` · `/{id}` | AUTO / VAN / CAMION con km incluidos y valor km extra |

### ms-cobros
| Método | Ruta | Para qué |
|---|---|---|
| GET | `/api/v1/cobros` · `?idEmpresa=1` · `&periodo=2026-12` | Cobros |
| POST | `/api/v1/cobros` | Registrar cobro (PENDIENTE) |
| PUT | `/api/v1/cobros/{id}/pagar` | Marcar pagado |
| GET · POST | `/api/v1/cobros/{id}/cupos` | Líneas del paquete |
| GET | `/api/v1/cupos` | Todas las líneas de paquetes |
| GET | `/api/v1/cupos/resumen?idEmpresa=1&periodo=2026-12` | Contratados / repartidos / por repartir |
| GET | `/api/v1/cupos/usuario/{id}?periodo=2026-12` | Cupos asignados a un trabajador |
| GET · POST | `/api/v1/cupos/asignaciones` | Repartir cupos a un trabajador |

## Casos de uso comprometidos → dónde están

| CU | Nombre | Endpoint (por el gateway 8080) | En la app |
|---|---|---|---|
| CU-01 | Iniciar sesión | `POST /api/v1/usuarios/login` | Login |
| CU-02 | Registrar solicitud | `POST /api/v1/viajes` | Nueva solicitud |
| CU-03 | Asignar conductor | `GET /api/v1/viajes?idEstado=1` + `GET /api/v1/usuarios?idRol=4` + `PUT /api/v1/viajes/{id}/asignar` | Admin: pendientes |
| CU-04 | Consultar viajes asignados | `GET /api/v1/viajes?idConductor={id}` (copia en Room) | Conductor: mis viajes |
| CU-05 | Iniciar viaje | `PUT /api/v1/viajes/{id}/estado` con `idEstado=3` | Detalle del viaje |
| CU-06 | Navegar con mapas | — (Intent de Android a Maps/Waze) | Detalle del viaje |
| CU-07 | Finalizar viaje | `PUT /api/v1/viajes/{id}/estado` con `idEstado=4` | Detalle del viaje |
| CU-08 | Reportar incidencia | `POST /api/v1/viajes/{id}/incidencias` | Reportar problema |
| CU-09 | Seguimiento | `GET /api/v1/viajes/{id}` + `/historial` + `GET /api/v1/usuarios/{idConductor}` + `GET /api/v1/vehiculos/{idVehiculo}` | Mis traslados |
| CU-10 | Reasignar conductor | `PUT /api/v1/viajes/{id}/reasignar` | Admin: viaje asignado |

## Integraciones (lo que se defiende)

1. **App → Gateway → Microservicio → MySQL**: la app usa Retrofit con `BASE_URL = http://10.0.2.2:8080/`.
2. **Gateway**: `application.yaml`, una ruta por microservicio (`Path=/api/v1/viajes/**` → `localhost:8082`).
3. **Entre microservicios**: `ms-viajes/client/VehiculoClient.java` usa `RestClient` para pedirle a ms-vehiculos
   - el tipo de vehículo (km incluidos y valor del km extra) para calcular el **cargo extra** al crear un viaje;
   - el vehículo (tipo y capacidad) para validar la **asignación**.
4. **Errores**: `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) responde 404, 400, 401, 409 y 503 con un JSON ordenado.

## Reglas de negocio en el backend
- Flujo de estados: PENDIENTE → ASIGNADO → EN_CURSO → FINALIZADO; CANCELADO solo desde PENDIENTE o ASIGNADO.
- Cada cambio de estado guarda una fila en `historial_estados_viaje`.
- Pasajeros por tipo: auto 1–4, van 1–8, camión 0–2 (y carga obligatoria).
- Asignar solo desde PENDIENTE (RN-05); reasignar solo desde ASIGNADO y con motivo (RN-12, tabla `historial_reasignaciones`).
- Al asignar o reasignar: el vehículo debe ser del tipo pedido y tener capacidad.
- Solo paquetes PAGADOS habilitan cupos; no se puede repartir más de lo comprado.
- Contraseñas con BCrypt; el login nunca devuelve la contraseña.

## Cómo correrlo
1. XAMPP → Start MySQL → phpMyAdmin → Importar `docs/script_belmonte_db_v4.sql`.
2. Abrir cada carpeta en IntelliJ / VS Code y ejecutar su `*Application.java`
   (orden: ms-vehiculos, ms-usuarios, ms-viajes, ms-cobros, apigateway).
3. Probar en Swagger o por el gateway: `http://localhost:8080/api/v1/viajes`.

Usuarios de prueba (clave `Password123*`): `valeria.admin@belmonte.test` (admin), `tomas.herrera@andessur.test`
(admin empresa), `daniela.munoz@andessur.test` (solicitante), `luis.carrasco@belmonte.test` (conductor)… ver script.

## Pendiente / fuera de alcance
- Seguridad con JWT (el login devuelve el usuario; la app guarda la sesión en Room).
- Validar cupos en el backend al crear un viaje (hoy lo valida la app antes de enviar).

## Pruebas unitarias (JUnit 5 + Mockito)

Prueban la lógica de los services con repositories falsos (`@Mock`), sin MySQL:

| Archivo | Qué prueba |
|---|---|
| `ms-usuarios/src/test/.../service/UsuarioServiceImplTest.java` | CU-01: clave correcta, clave incorrecta, correo inexistente, usuario inactivo |
| `ms-viajes/src/test/.../service/ViajeServiceImplTest.java` | CU-02 cálculo de km extra y rechazos; CU-05/07 transiciones de estado; CU-08 solo el conductor asignado; CU-10 solo se reasigna un viaje ASIGNADO |

Para correrlas: `mvnw.cmd test -Dtest=*ServiceImplTest` (en la carpeta del microservicio).

## Swagger unificado (en el gateway)

Abre **http://localhost:8080/swagger-ui.html** y usa el selector de arriba a la derecha
("Select a definition") para elegir ms-usuarios, ms-viajes, ms-vehiculos o ms-cobros.
Se configura en `apigateway/src/main/resources/application.yaml` (rutas `/docs/...` + `springdoc.swagger-ui.urls`).
Cada microservicio también tiene su propio Swagger en `http://localhost:808X/swagger-ui.html`.

## Levantar todo con doble clic (Windows)

En la raíz del repo está **`levantar_backend.bat`**: abre una ventana por servicio, en orden
(vehículos → usuarios → viajes → cobros → gateway) con `java -jar`. Si falta un `.jar`, lo compila.
Antes enciende MySQL en XAMPP. Para apagar un servicio, cierra su ventana.

## Gestión de usuarios
- `POST /api/v1/usuarios`: el admin de Belmonte crea usuarios desde la app (pantalla "Nuevo usuario").
  La contraseña se guarda con BCrypt. Si el rol es CONDUCTOR (4) también se crea la fila en `conductores`
  (clase de licencia obligatoria), para que se le puedan asignar viajes.
- `PUT /api/v1/usuarios/{id}/contrasena` con `{ "actual": "...", "nueva": "..." }`: cada usuario cambia su clave
  (ícono de la llave en la app). Responde 400 si la actual no coincide o si la nueva tiene menos de 8 caracteres.
- `PUT /api/v1/usuarios/{id}/activo?activo=false`: **borrado lógico**. No elimina la fila (tiene viajes, historial y
  cobros asociados), solo deja `activo = false`; el login rechaza a los inactivos. `?activo=true` lo reactiva.

## Seguridad: Spring Security + JWT (CU-01)
- `POST /api/v1/usuarios/login` (público) valida con BCrypt y devuelve
  `{ "token": "eyJ...", "tipo": "Bearer", "expiraEnHoras": 8, "usuario": { ... } }`.
  El token lo firma `ms-usuarios` (`JwtService`, HMAC-SHA256) con `sub` = idUsuario, `email`, `rol` y vencimiento.
- El **API Gateway** (`config/SeguridadConfig.java`, Spring Security WebFlux + OAuth2 Resource Server) exige
  `Authorization: Bearer <token>` en todas las rutas `/api/**` menos el login y Swagger. Sin token o con token
  vencido/adulterado responde **401** y la petición no llega al microservicio.
- **Roles:** el gateway convierte el claim `rol` en permiso de Spring Security. Solo `ROLE_ADMIN` asigna,
  reasigna, devuelve a pendientes y crea/desactiva usuarios; solo `ROLE_CONDUCTOR` reporta incidencias;
  `ROLE_SOLICITANTE` crea viajes. Rol sin permiso → **403**.
- `PUT /api/v1/viajes/{id}/liberar` `{ "idAdmin": 1, "motivo": "..." }`: CU-10 A1, el viaje ASIGNADO vuelve a
  PENDIENTE sin conductor (queda en el historial quién y por qué).
- La clave se configura en `jwt.secreto` (ms-usuarios y gateway, deben ser iguales) o con la variable `JWT_SECRETO`.
- Swagger unificado: ejecutar el login, copiar el token y pegarlo en el botón **Authorize**.
- Probar desde la terminal:
  ```
  curl -X POST http://localhost:8080/api/v1/usuarios/login -H "Content-Type: application/json" -d "{\"email\":\"valeria.admin@belmonte.test\",\"contrasena\":\"Password123*\"}"
  curl http://localhost:8080/api/v1/viajes                                   (sin token -> 401)
  curl http://localhost:8080/api/v1/viajes -H "Authorization: Bearer <token>"   (-> 200)
  ```
