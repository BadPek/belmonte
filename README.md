# Belmonte SpA · App de traslados corporativos

Proyecto DSY1105 Desarrollo de Aplicaciones Móviles (Duoc UC), de Andrés Osorio y Joaquín Henríquez.

- **backend/**: 4 microservicios Spring Boot (Java 21) + API Gateway con Spring Security + JWT
- **app/**: app Android (Kotlin, Jetpack Compose, MVVM, Retrofit, Room, MapLibre)
- **docs/**: script de la base de datos, informes y la explicación de la integración
  (`docs/integracion_app_backend.md`)

```
App Android (emulador) ──HTTP──▶ API Gateway :8080 ──▶ ms-usuarios  :8081 ─┐
     Retrofit + JWT                Spring Security       ms-viajes    :8082  ├──▶ MySQL belmonte_db :3306
     Room (copia local)            (valida el token)     ms-vehiculos :8083  │
                                                         ms-cobros    :8084 ─┘
```

---

## Paso a paso para dejarlo funcionando en cualquier PC (Windows)

### 0. Instalar los programas (solo la primera vez)

| Programa | Para qué | Dónde |
|---|---|---|
| **Git** | Bajar el proyecto | https://git-scm.com/download/win |
| **XAMPP** | Base de datos MySQL/MariaDB | https://www.apachefriends.org |
| **JDK 21** (Temurin) | Correr el backend | https://adoptium.net (marcar "Set JAVA_HOME") |
| **Android Studio** | Abrir la app y el emulador | https://developer.android.com/studio |
| VS Code + Antigravity (opcional) | Levantar el backend con un prompt | |

> No hace falta instalar Maven ni Gradle: el proyecto trae `mvnw.cmd` y `gradlew`, que se descargan solos.

### 1. Bajar el proyecto

Abre **cmd** y escribe:

```
mkdir C:\proyectos
cd C:\proyectos
git clone https://github.com/BadPek/belmonte.git
cd belmonte
git checkout main
```

El repositorio es **privado**, así que la primera vez Git abre el navegador para iniciar sesión en GitHub.

Si ya lo tenías clonado, actualízalo con:

```
cd C:\proyectos\belmonte
git pull
```

### 2. Crear la base de datos

1. Abre el **XAMPP Control Panel** y aprieta **Start** en **MySQL** (Apache también, si vas a usar phpMyAdmin).
2. Entra a **http://localhost/phpmyadmin** → pestaña **Importar** → **Seleccionar archivo** →
   `C:\proyectos\belmonte\docs\script_belmonte_db_v4.sql` → **Importar**.
3. Debe aparecer la base **`belmonte_db`** a la izquierda.

- El script **borra y vuelve a crear** la base (`DROP DATABASE IF EXISTS`). Sirve también para dejar los datos de prueba limpios antes de presentar.
- El backend se conecta con usuario `root` **sin contraseña** al puerto `3306` (lo normal en XAMPP).

### 3. Levantar el backend (5 servicios)

**Opción rápida: todo de una vez.** Con MySQL encendido, haz **doble clic en `levantar_backend.bat`**
(en `C:\proyectos\belmonte`). Compila los 5 servicios con la última versión del código y abre una
ventana por cada uno, en orden. Al final dice "Listo". No cierres las 5 ventanas que abre.

**Opción A: a mano con cmd.** Abre **5 ventanas de cmd**, una por servicio, en este orden:

```
cd C:\proyectos\belmonte\backend\ms-usuarios
mvnw.cmd spring-boot:run
```
```
cd C:\proyectos\belmonte\backend\ms-vehiculos
mvnw.cmd spring-boot:run
```
```
cd C:\proyectos\belmonte\backend\ms-viajes
mvnw.cmd spring-boot:run
```
```
cd C:\proyectos\belmonte\backend\ms-cobros
mvnw.cmd spring-boot:run
```
```
cd C:\proyectos\belmonte\backend\apigateway
mvnw.cmd spring-boot:run
```

Cada ventana termina mostrando `Started ...Application`. **No cierres las ventanas**: si las cierras, se apaga ese servicio.
La primera vez demora unos minutos, porque descarga las dependencias.

**Opción B: con Antigravity (VS Code).** Abre la carpeta `C:\proyectos\belmonte` en VS Code y pega este prompt:

```
En C:\proyectos\belmonte\backend hay 5 proyectos Spring Boot con Maven Wrapper.
Levántalos con mvnw.cmd spring-boot:run en este orden: ms-usuarios (8081), ms-vehiculos (8083),
ms-viajes (8082), ms-cobros (8084) y al final apigateway (8080). Déjalos corriendo en segundo plano.
No modifiques archivos ni hagas commit. Al final verifica que http://127.0.0.1:8080/swagger-ui.html
responda y dime si los 5 están arriba.
```

> Si cierras VS Code, se apagan los servicios que levantó Antigravity.

**Comprobar que funciona:** abre **http://localhost:8080/swagger-ui.html**.
Arriba a la derecha puedes elegir usuarios, viajes, vehículos o cobros.

Para probar un endpoint en Swagger:
1. Ejecuta `POST /api/v1/usuarios/login` con:
   `{"email":"valeria.admin@belmonte.test","contrasena":"Password123*"}`
2. Copia el `token`, aprieta **Authorize** y pégalo.
3. Sin token responde **401**. Con un rol sin permiso, **403**.

### 4. Abrir la app en Android Studio

1. Android Studio → **Open** → elige la carpeta **`C:\proyectos\belmonte\app`**. Ojo: es la carpeta `app`, no `belmonte`.
2. Espera que termine el **Gradle Sync** (barra de abajo). La primera vez tarda varios minutos.
3. **Emulador:** **Device Manager** → **+** → **Create Virtual Device** → un teléfono (ej. *Medium Phone*) →
   imagen de sistema **API 36 o superior** (la app pide `minSdk 36`) → **Finish** → ▶ para encenderlo.
4. Con el emulador encendido, aprieta **▶ Run 'app'** (triángulo verde de arriba).

### 5. Entrar a la app

Todos los usuarios de prueba tienen la clave **`Password123*`**.

| Rol | Correo |
|---|---|
| Administrador Belmonte | `valeria.admin@belmonte.test` |
| Solicitante (Minera Andes Sur) | `daniela.munoz@andessur.test` |
| Solicitante (Pacífico Austral) | `fernanda.castro@pacificoaustral.test` |
| Admin empresa (Minera Andes Sur) | `tomas.herrera@andessur.test` |
| Admin empresa (Pacífico Austral) | `ignacio.vera@pacificoaustral.test` |
| Conductores | `pedro.soto@belmonte.test`, `miguel.rojas@belmonte.test`, `jorge.alarcon@belmonte.test`, `luis.carrasco@belmonte.test` |

Recorrido sugerido para mostrar todo:
1. **Daniela** solicita un viaje.
2. **Valeria** lo asigna a **Pedro**.
3. **Pedro** lo inicia, reporta una incidencia y lo finaliza.
4. **Daniela** ve el seguimiento.

---

## Problemas comunes

| Problema | Solución |
|---|---|
| La app dice **"Sin conexión al servidor central"** | El backend no está corriendo, o falta el **apigateway (8080)**. Revisa http://localhost:8080/swagger-ui.html. La app debe correr en el **emulador**, no en un celular físico. |
| **"Usuario o clave incorrectos"** con la clave correcta | La base no está importada, o MySQL está apagado en XAMPP. |
| Un servicio no arranca: **"Port 808x was already in use"** | Ya hay otro corriendo en ese puerto. En cmd: `netstat -ano \| findstr :8080` y después `taskkill /PID <número> /F`. |
| Un servicio no arranca: **"Communications link failure"** | MySQL está apagado: dale Start en XAMPP. |
| Android Studio: **"jlink executable ... does not exist"** | **File → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** → elige **JetBrains Runtime (jbr)**, el que trae Android Studio. Después **Sync**. |
| La app dice **"Tu sesión expiró"** | El token dura 8 horas: cierra sesión y vuelve a entrar. |
| Después de actualizar la app pide login de nuevo | Es normal: cambió la versión de la base local (Room). |
| En Windows no se ven los cambios del repo | `git pull` en `C:\proyectos\belmonte`, y en Android Studio **Sync Project**. |

---

## Para usar un celular físico en vez del emulador

`10.0.2.2` es la dirección del PC **vista desde el emulador**. En un celular real:

1. El celular y el PC deben estar en el mismo WiFi. En cmd, `ipconfig` muestra la IP del PC (ej. `192.168.1.10`).
2. Cambia `BASE_URL` en `app/app/src/main/java/com/example/belmonte/data/remote/RetrofitClient.kt`
   por `http://192.168.1.10:8080/`.
3. Agrega esa IP en `app/app/src/main/res/xml/network_security_config.xml`.
4. Permite el puerto 8080 en el Firewall de Windows.

---

## Dónde está cada cosa en la app (panel izquierdo, vista "Android")

| Qué | Archivo |
|---|---|
| IP y puerto del backend | `kotlin+java/com.example.belmonte/data/remote/RetrofitClient.kt` (`BASE_URL`) |
| Endpoints (Retrofit) | `data/remote/UsuarioApi.kt`, `ViajeApi.kt`, `VehiculoApi.kt`, `CobroApi.kt` |
| Token JWT | `data/remote/SesionToken.kt` + interceptor en `RetrofitClient.kt` |
| Base de datos local (Room) | `database/AppDatabase.kt`, tablas en `model/`, consultas en `dao/` |
| Repositorios (Retrofit + Room) | `data/repository/` |
| Pantallas y lógica | `view/` (Screens) y `viewmodel/` (ViewModels) |
| Permisos, ícono y pantalla de inicio | `manifests/AndroidManifest.xml` |
| Permitir HTTP local | `res/xml/network_security_config.xml` |
| Dependencias y versiones | `Gradle Scripts/build.gradle.kts (Module :app)` y `libs.versions.toml` |

Más detalle de la integración: [`docs/integracion_app_backend.md`](docs/integracion_app_backend.md).
Endpoints del backend: [`backend/README.md`](backend/README.md).

## APK firmado

Se genera en Android Studio con **Build → Generate Signed App Bundle or APK → APK → release**.
La llave (`.jks`) y sus claves **no se suben al repositorio** (están en `.gitignore`).
