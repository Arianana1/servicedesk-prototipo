# servicedesk-prototipo

Prototipo vertical del **Sistema de Mesa de Ayuda de TI (Service Desk)** de la Oficina de Tecnologías de la
Información (OTI) del Gobierno Regional de Lima Metropolitana (GORELIM). Proyecto Integrador de Diseño de
Sistemas de Información — FISI, UNMSM, 2026-2 (Caso B).

## Alcance del prototipo

| Caso de uso | Implementación |
|---|---|
| **CU01** Registrar incidencia | Portal web MVC (`/incidencias/nueva`) y API REST `POST /api/tickets` |
| **CU10** Escalar incidencia automáticamente por SLA | Job `POST /internal/jobs/evaluar-sla` invocado por el Planificador SLA (N1 → N2 → Supervisor OTI) |
| **Regla CU09** Monitorear y notificar alerta SLA (80 %) | En la misma ejecución del job, sin interfaz propia |

Los demás casos de uso del catálogo (CU02–CU08, CU11–CU14) están fuera del alcance del prototipo.

## Interfaz web (Thymeleaf + Bootstrap 5 + Bootstrap Icons)

| Vista | Quién | Qué muestra |
|---|---|---|
| `/login` | Todos | Inicio de sesión. En el perfil demo, botones que completan los usuarios de prueba. |
| `/incidencias/nueva` | `ufinal` | Formulario de CU01 con selector de categoría, campo propio dinámico y validación conjunta (FE1). |
| `/incidencias/confirmacion` | `ufinal` | Comprobante con código, prioridad, bandeja y vencimiento. |
| `/monitor` | `tecn1`, `tecn2`, `sup` | **Monitor SLA de solo lectura**: evidencia de la alerta CU09 y del escalamiento CU10 (barra de consumo del ciclo, historial y avisos). |

El Monitor SLA es solo para los receptores de los avisos de CU09 y CU10: `tecn1` y `tecn2` ven las incidencias de su
nivel vigente (con la opción «Todas») y `sup`, todas. El Usuario Final no accede (403), porque la consulta de estado
(CU02) y el tablero (CU11) están fuera del prototipo. El monitor no permite atender, resolver, comentar, reabrir ni
editar. Al iniciar sesión, el Usuario Final va al registro y los demás roles al Monitor SLA.

Bootstrap 5.3.3 y Bootstrap Icons 1.11.3 se sirven como WebJars desde la propia aplicación: el portal funciona sin
Internet. Las decisiones de arquitectura y los defectos están en [`docs/`](docs/).

En el perfil demo aparece una barra de simulación ligera: +30 min, +1 h, «Día hábil siguiente» y
**«Ejecutar Planificador SLA»**, que invoca la API interna como lo hace el planificador. El interruptor «Auto (10 s)»
del monitor permite ver cómo el despachador cambia los avisos de *Pendiente* a *Enviado*.

Colores: verde = en plazo, ámbar = alerta del 80 % (CU09), rojo = vencido (CU10), gris = incumplimiento final.
Prioridad: rojo Crítica, naranja Alta, azul Media, verde Baja.

## Requisitos

- JDK 21
- Visual Studio Code con *Extension Pack for Java* y *Spring Boot Extension Pack* (opcional: *Spring Boot Dashboard*)
- No hace falta instalar Maven: se usa el Maven Wrapper (`mvnw` / `mvnw.cmd`).

## Ejecución

Desde la carpeta `servicedesk-prototipo`:

| Acción | Linux / macOS / Git Bash | Windows (PowerShell o CMD) |
|---|---|---|
| Perfil normal | `./mvnw spring-boot:run` | `.\mvnw.cmd spring-boot:run` |
| Perfil demo | `./mvnw spring-boot:run -Dspring-boot.run.profiles=demo` | `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"` |
| Pruebas + cobertura | `./mvnw test` | `.\mvnw.cmd test` |

En PowerShell, el argumento `-D...` va entre comillas.

El portal queda en <http://localhost:8080>. En VS Code también se puede usar **Run and Debug** con las
configuraciones *ServiceDesk (perfil normal)* y *ServiceDesk (perfil demo)* de `.vscode/launch.json`, o las
tareas de `.vscode/tasks.json` (Terminal → Run Task).

## Usuarios de prueba

| Usuario | Contraseña | Rol | Puede registrar incidencias |
|---|---|---|---|
| `ufinal` | `ufinal123` | `USUARIO_FINAL` | Sí |
| `tecn1` | `tecn1123` | `TECNICO_N1` | No (403) |
| `tecn2` | `tecn2123` | `TECNICO_N2` | No (403) |
| `sup` | `sup123` | `SUPERVISOR_OTI` | No (403) |

Si `tecn1`, `tecn2` o `sup` inician sesión en el portal, ven la página «Acceso no permitido»
(`templates/error/403.html`): sus pantallas corresponden a casos de uso fuera del prototipo, y en él participan
como receptores de los avisos de alerta y escalamiento.

Token técnico de la API interna (cabecera `X-Internal-Token`): `token-interno-demo`
(propiedad `servicedesk.jobs.token`; se puede reemplazar con la variable de entorno `SERVICEDESK_JOBS_TOKEN`).

## Contrato REST (Anexo B)

### `POST /api/tickets` — HTTP Basic, rol `USUARIO_FINAL`, `multipart/form-data`

Campos: `tipoId`, `areaId`, `urgencia` (`ALTA` | `MEDIA` | `BAJA`), `descripcion` (10–1000 caracteres),
`codigoEquipo` (Infraestructura) o `sistemaAfectado` (Aplicaciones), `adjunto` opcional (JPG/PNG/PDF reales,
≤ 10 485 760 bytes).

```bash
curl -u ufinal:ufinal123 -F tipoId=1 -F areaId=3 -F urgencia=ALTA \
     -F "descripcion=Sin conexión a la red en el piso 3" -F codigoEquipo=PAT-00123 \
     http://localhost:8080/api/tickets
```

Respuestas: `201 {codigo, tipo, categoria, prioridad, estado, nivel, bandeja, inicioCiclo, venceEn}` ·
`401` sin credenciales · `403` rol no autorizado · `422 {errores: [{campo, mensaje}]}` · `503` fallo de persistencia.
Los instantes se devuelven en UTC (ISO-8601, sufijo `Z`); el portal los muestra en hora de Lima.

### `POST /internal/jobs/evaluar-sla` — cabecera `X-Internal-Token`

```bash
curl -X POST -H "X-Internal-Token: token-interno-demo" http://localhost:8080/internal/jobs/evaluar-sla
```

Respuestas: `200 {evaluados, alertas, escalados, vencimientosFinales, ciclosCerrados, errores}` · `401` token ausente o inválido.
El Planificador SLA lo invoca cada 60 s (cada 15 s en el perfil demo).

## Perfil demo

El perfil `demo` añade un reloj desplazable (para demostrar el escalamiento sin esperar horas hábiles reales),
reduce el período del Planificador SLA a 15 s y habilita la consola H2.

| Endpoint (solo perfil demo) | Efecto |
|---|---|
| `GET /demo/reloj` | Muestra la hora del reloj de demostración |
| `POST /demo/reloj?instante=2026-11-23T09:40` | Fija el reloj (fecha y hora de **Lima**) |
| `POST /demo/reloj?minutos=30` | Adelanta el reloj N minutos |
| `POST /demo/reloj/siguiente-dia-habil` | Salta al siguiente día hábil a las 08:00 |
| `DELETE /demo/reloj` | Vuelve al reloj real |
| `POST /demo/planificador/ejecutar` | Ejecuta ahora el Planificador SLA y devuelve el resumen |
| `/h2-console` | Consola H2 (JDBC URL `jdbc:h2:mem:servicedesk`, usuario `sa`, sin contraseña) |

Guion de demostración desde la interfaz: inicie sesión como `ufinal`, registre una «Caída de red» con urgencia ALTA
(Crítica, vence en 2 h hábiles), cambie a `tecn1` con el menú de usuario y use la barra de simulación: +1 h y luego +30 min (≈ 90 %) →
«Ejecutar Planificador SLA» muestra la alerta CU09; +30 min y otra ejecución → el ticket se escala a N2 (CU10). Cambie a `tecn2` para
verlo en su bandeja y a `sup` para seguir hasta el vencimiento final.

Guion de demostración con curl (Figura 27):

```bash
curl -X POST "http://localhost:8080/demo/reloj?instante=2026-11-23T08:00"
curl -u ufinal:ufinal123 -F tipoId=1 -F areaId=3 -F urgencia=ALTA \
     -F "descripcion=Sin conexión a la red en el piso 3" -F codigoEquipo=PAT-00123 \
     http://localhost:8080/api/tickets          # Crítica: el ciclo N1 vence a las 10:00
curl -X POST "http://localhost:8080/demo/reloj?instante=2026-11-23T09:40"   # siguiente ejecución: alerta 80 %
curl -X POST "http://localhost:8080/demo/reloj?instante=2026-11-23T10:01"   # siguiente ejecución: escala a N2
```

El log muestra cada ejecución del Planificador SLA (hilo `scheduling-1`), la alerta, el escalamiento y los avisos
despachados (`AVISO a ...`) unos 5 s después.

## Reglas de negocio implementadas

- **Código de ticket**: `INC-AAAAMM-NNNN`, correlativo mensual (mes calendario de Lima).
- **Prioridad** (Tabla 3): criticidad del tipo × urgencia → Crítica / Alta / Media / Baja.
- **Plazo por ciclo** (Tabla 4): Crítica 2 h, Alta 4 h, Media 8 h, Baja 24 h hábiles; alerta al 80 % (`porcentajeAlerta` de `PoliticaSla`).
- **Calendario hábil**: lunes a viernes `[08:00, 18:00)` de `America/Lima`, granularidad de 1 minuto, sin feriados.
  Fuera de horario, el ciclo empieza en el siguiente instante hábil. Cada escalamiento abre un ciclo nuevo con el
  plazo íntegro desde el vencimiento teórico del anterior.
- **Bandejas**: `N1-INFRAESTRUCTURA` y `N1-APLICACIONES` (asignadas por el creador de cada categoría); al escalar, `N2` y `SUPERVISOR_OTI` (asignadas por la cadena de niveles, `ResultadoDerivacion`).
- **Avisos**: registro → bandeja N1; alerta → bandeja responsable y Supervisor OTI; escalamiento → grupo destino,
  grupo de origen, Supervisor OTI y usuario; vencimiento final → Supervisor OTI. Se despachan cada 5 s, con un
  máximo de 3 intentos.

## Datos semilla (Anexo C)

Tipos: Caída de red (Alta, Infraestructura), Falla de servidor o almacenamiento (Alta, Infraestructura), Falla de
impresora o periférico (Baja, Infraestructura), Error en sistema institucional (Media, Aplicaciones), Problema de
correo electrónico (Media, Aplicaciones), Solicitud de acceso a sistema (Baja, Aplicaciones).
Áreas: Administración, Recursos Humanos, Logística, Planeamiento y Presupuesto, Tecnologías de la Información.
Feriados 2026: 1/1, 2/4, 3/4, 1/5, 29/6, 28/7, 29/7, 30/8, 8/10, 1/11, 8/12, 25/12. Archivo: `src/main/resources/data.sql`.

## Arquitectura (paquetes)

```
pe.gorelim.servicedesk
├── portal          RegistroIncidenciaController, FormularioIncidencia, MonitorSlaController, ModeloComunPortal,
│                   Iconografia (+ fragmentos, login, registrar, confirmacion, monitor-sla, error/403)
├── api             TicketsRestController, JobsSlaRestController, ManejadorErroresApi
├── entrada         EntradaRegistro (conversión común MultipartFile → ArchivoAdjunto; D06)
├── application     RegistrarIncidenciaUC, ValidadorRegistroIncidencia, EvaluarSlaJob, EscalarSlaUC, MonitorearSlaUC, DTO
│   ├── monitor     ConsultarMonitorSla (solo lectura), VistaIncidenciaSla, VistaEventoSla, VistaAviso, SemaforoSla
│   ├── puertos     IIncidenciaRepositorio, ICicloSlaRepositorio, IRegistroHistorialRepositorio, ...
│   └── observadores ObservadorHistorialSla, ObservadorNotificacionesSla
├── domain          (sin Spring; solo metadatos JPA, ADR-03)
│   ├── modelo      Incidencia (abstracta) y subclases, CicloSla, catálogo, historial, notificación, 9 enumeraciones
│   ├── excepciones ValidacionException, ErrorCampo
│   ├── politicas   IPriorizador, MatrizPrioridad, ICalendarioHabiles, CalendarioHabiles, ValidadorAdjunto
│   ├── creacion    Factory Method: CreadorIncidencia, creadores concretos, RegistroCreadores, DatosRegistro
│   ├── derivacion  Chain of Responsibility: ManejadorNivel, ManejadorN1, ManejadorN2, ManejadorSupervisor
│   └── eventos     Observer: PublicadorEventosSla, IObservadorSla, EventoSla (sealed) y sus 3 eventos
└── infrastructure
    ├── persistencia  repositorios Spring Data (un archivo cada uno; D01), CatalogoRepositorioAdapter, GeneradorCodigoTicket
    ├── calendario    CalendarioInstitucional
    ├── planificador  PlanificadorSla (RestClient.builder(); D02)
    ├── notificacion  DespachadorNotificaciones, NotificadorSimulado
    ├── reloj         RelojSistema, RelojDemo, DemoRelojController (solo demo; D06)
    ├── seguridad     SeguridadConfig
    └── configuracion ConfiguracionDominio
```

## Pruebas

`./mvnw test` ejecuta **73 pruebas** (JUnit 5, AssertJ, MockMvc, Spring Security Test): las 69 del informe y 4 de la interfaz.

- **45 de caja negra** (`src/test/java/.../cajanegra`): CN01–CN51. Los casos CN40–CN46 se verifican en un único
  recorrido continuo del mismo ticket.
- **24 de caja blanca y de patrones** (`src/test/java/.../cajablanca`): CB01–CB21, FM1, FM2 y CR1–CR3.
- **4 complementarias de la interfaz** (`src/test/java/.../portal`): UI01–UI04 (acceso al Monitor SLA solo para
  técnicos y supervisor, paso de bandeja tras CU10, semáforo y trazabilidad de CU09, redirección por rol al iniciar sesión).

Cada prueba muestra su código en `@DisplayName`. Resultados en `target/surefire-reports`; cobertura JaCoCo en
`target/site/jacoco/index.html`. Las pruebas de integración usan un reloj controlado (`RelojPrueba`) y no programan
el Planificador SLA ni el despachador (perfil `test`).
