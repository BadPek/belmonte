@echo off
REM ==========================================================================
REM  Levanta el backend de Belmonte: 4 microservicios + API Gateway.
REM  Requisito: XAMPP con MySQL encendido (base belmonte_db).
REM  Cada servicio abre su propia ventana. Para apagar uno, cierra su ventana.
REM  Usa java -jar (1 proceso por servicio, menos memoria que mvnw spring-boot:run).
REM ==========================================================================
cd /d "%~dp0backend"

call :levantar ms-vehiculos 8083
call :levantar ms-usuarios  8081
call :levantar ms-viajes    8082
call :levantar ms-cobros    8084
call :levantar apigateway   8080

echo.
echo Listo. Prueba en el navegador: http://127.0.0.1:8080/api/v1/tipos-vehiculo
echo Swagger unificado:             http://localhost:8080/swagger-ui.html
pause
exit /b

:levantar
REM Si el .jar no existe, lo compila primero
if not exist "%1\target\%1-0.0.1-SNAPSHOT.jar" (
    echo Compilando %1 ...
    pushd %1
    call mvnw.cmd -q clean package -DskipTests
    popd
)
echo Levantando %1 en el puerto %2 ...
start "%1 (%2)" cmd /k java -Xmx384m -jar "%1\target\%1-0.0.1-SNAPSHOT.jar"
REM Espera a que arranque antes de seguir con el siguiente
timeout /t 20 /nobreak >nul
exit /b
