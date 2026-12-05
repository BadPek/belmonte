-- =============================================================================
--  BELMONTE · Consultas para mostrar en vivo en la presentación
--  Abrir en MySQL Workbench (File > Open SQL Script) o pegar en phpMyAdmin (pestaña SQL).
--  Ejecutar UNA consulta: poner el cursor sobre ella y Ctrl + Enter.
--  Después de cada acción en la app, volver a ejecutar la consulta para ver el cambio.
-- =============================================================================
USE belmonte_db;

-- 1) VIAJES: estado actual, solicitante y conductor (lo más importante)
--    Ver cómo cambia: PENDIENTE -> ASIGNADO -> EN_CURSO -> FINALIZADO
SELECT v.id_viaje,
       e.codigo                               AS estado,
       CONCAT(s.nombres, ' ', s.apellidos)    AS solicitante,
       CONCAT(c.nombres, ' ', c.apellidos)    AS conductor,
       v.direccion_origen,
       v.direccion_destino,
       v.fecha_servicio,
       v.hora_servicio
FROM viajes v
JOIN estados_viaje e ON e.id_estado  = v.id_estado
JOIN usuarios s      ON s.id_usuario = v.id_solicitante
LEFT JOIN usuarios c ON c.id_usuario = v.id_conductor      -- LEFT: los PENDIENTE no tienen conductor
ORDER BY v.id_viaje DESC;

-- 2) HISTORIAL DE ESTADOS: cada cambio queda registrado con quién y cuándo
SELECT h.id_viaje,
       e.codigo                               AS nuevo_estado,
       CONCAT(u.nombres, ' ', u.apellidos)    AS quien,
       h.fecha_cambio,
       h.observacion
FROM historial_estados_viaje h
JOIN estados_viaje e ON e.id_estado  = h.id_estado
JOIN usuarios u      ON u.id_usuario = h.id_usuario
ORDER BY h.id_historial DESC
LIMIT 15;

-- 3) INCIDENCIAS reportadas por los conductores (CU-08)
SELECT i.id_incidencia, i.id_viaje,
       CONCAT(u.nombres, ' ', u.apellidos)    AS conductor,
       i.tipo_incidencia, i.descripcion, i.fecha_registro
FROM incidencias i
JOIN usuarios u ON u.id_usuario = i.id_conductor
ORDER BY i.id_incidencia DESC;

-- 4) REASIGNACIONES con motivo (CU-10)
SELECT r.id_viaje,
       CONCAT(a.nombres, ' ', a.apellidos)    AS conductor_anterior,
       CONCAT(n.nombres, ' ', n.apellidos)    AS conductor_nuevo,
       r.motivo, r.fecha_reasignacion
FROM historial_reasignaciones r
JOIN usuarios a ON a.id_usuario = r.id_conductor_anterior
JOIN usuarios n ON n.id_usuario = r.id_conductor_nuevo
ORDER BY r.id_reasignacion DESC;

-- 5) USUARIOS: los creados desde la app aparecen arriba.
--    La contraseña se guarda cifrada con BCrypt (nunca en texto plano).
--    activo = 0 -> desactivado por el admin (no puede iniciar sesión).
SELECT u.id_usuario, r.nombre AS rol, u.nombres, u.apellidos, u.email,
       LEFT(u.password_hash, 25) AS password_bcrypt,
       u.activo
FROM usuarios u
JOIN roles r ON r.id_rol = u.id_rol
ORDER BY u.id_usuario DESC;
