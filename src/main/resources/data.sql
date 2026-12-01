-- Datos semilla del escenario simulado (Anexo C). Valores referenciales y configurables.

INSERT INTO tipo_incidencia (nombre, criticidad, categoria) VALUES ('Caída de red', 'ALTA', 'INFRAESTRUCTURA');
INSERT INTO tipo_incidencia (nombre, criticidad, categoria) VALUES ('Falla de servidor o almacenamiento', 'ALTA', 'INFRAESTRUCTURA');
INSERT INTO tipo_incidencia (nombre, criticidad, categoria) VALUES ('Falla de impresora o periférico', 'BAJA', 'INFRAESTRUCTURA');
INSERT INTO tipo_incidencia (nombre, criticidad, categoria) VALUES ('Error en sistema institucional', 'MEDIA', 'APLICACIONES');
INSERT INTO tipo_incidencia (nombre, criticidad, categoria) VALUES ('Problema de correo electrónico', 'MEDIA', 'APLICACIONES');
INSERT INTO tipo_incidencia (nombre, criticidad, categoria) VALUES ('Solicitud de acceso a sistema', 'BAJA', 'APLICACIONES');

INSERT INTO area_institucional (nombre) VALUES ('Administración');
INSERT INTO area_institucional (nombre) VALUES ('Recursos Humanos');
INSERT INTO area_institucional (nombre) VALUES ('Logística');
INSERT INTO area_institucional (nombre) VALUES ('Planeamiento y Presupuesto');
INSERT INTO area_institucional (nombre) VALUES ('Tecnologías de la Información');

-- Políticas SLA (Tabla 4): plazo por ciclo en horas hábiles y porcentaje de alerta.
INSERT INTO politica_sla (prioridad, plazo_horas_habiles, porcentaje_alerta) VALUES ('CRITICA', 2, 80);
INSERT INTO politica_sla (prioridad, plazo_horas_habiles, porcentaje_alerta) VALUES ('ALTA', 4, 80);
INSERT INTO politica_sla (prioridad, plazo_horas_habiles, porcentaje_alerta) VALUES ('MEDIA', 8, 80);
INSERT INTO politica_sla (prioridad, plazo_horas_habiles, porcentaje_alerta) VALUES ('BAJA', 24, 80);

-- Selección referencial de feriados nacionales del Perú 2026.
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-01-01', 'Año Nuevo');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-04-02', 'Jueves Santo');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-04-03', 'Viernes Santo');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-05-01', 'Día del Trabajo');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-06-29', 'San Pedro y San Pablo');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-07-28', 'Fiestas Patrias');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-07-29', 'Fiestas Patrias');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-08-30', 'Santa Rosa de Lima');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-10-08', 'Combate de Angamos');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-11-01', 'Todos los Santos');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-12-08', 'Inmaculada Concepción');
INSERT INTO feriado (fecha, descripcion) VALUES ('2026-12-25', 'Navidad');
