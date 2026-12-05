@echo off
REM ==========================================================================
REM  Levanta TODO el backend de Belmonte de una vez: 4 microservicios + API Gateway.
REM  Requisito: XAMPP con MySQL encendido (base belmonte_db importada).
REM
REM  Uso: doble clic en este archivo.
REM   1) Compila los 5 servicios con la ultima version del codigo (mvnw package).
REM   2) Abre una ventana por servicio, en orden, y al final el API Gateway.
REM  Para apagar un servicio, cierra su ventana. Para apagar todo, cierra las 5.
REM ==========================================================================
title Belmonte - levantando backend
cd /d "%~dp0backend"

echo ============================================
echo  1/2  Compilando los 5 servicios...
echo       (la primera vez tarda varios minutos)
echo ============================================
for %%S in (ms-usuarios ms-vehiculos ms-viajes ms-cobros apigateway) do (
    echo Compilando %%S ...
    pushd %%S
    call mvnw.cmd -q clean package -DskipTests
    if errorlevel 1 (
        echo.
        echo [ERROR] No se pudo compilar %%S. Revisa el mensaje de arriba.
        popd
        pause
        exit /b 1
    )
    popd
)

echo.
echo ============================================
echo  2/2  Levantando los servicios...
echo ============================================
call :levantar ms-usuarios  8081
call :levantar ms-vehiculos 8083
call :levantar ms-viajes    8082
call :levantar ms-cobros    8084
call :levantar apigateway   8080

echo.
echo Listo. Espera unos segundos a que el gateway termine de arrancar y prueba:
echo   Swagger unificado: http://localhost:8080/swagger-ui.html
echo.
echo Puedes cerrar ESTA ventana. NO cierres las 5 ventanas de los servicios.
pause
exit /b

:levantar
echo Levantando %1 en el puerto %2 ...
start "%1 (%2)" cmd /k java -Xmx384m -jar "%1\target\%1-0.0.1-SNAPSHOT.jar"
REM Espera a que arranque antes de seguir con el siguiente
timeout /t 15 /nobreak >nul
exit /b
