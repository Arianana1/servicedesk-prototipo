# Registro de defectos

D01–D06 corresponden a la Tabla 19 del Informe Final (sección 6.4). D07 y D08 se detectaron en la revisión de
coherencia entre el informe y la interfaz web del 01/12/2026.

| ID | Síntoma observado | Causa | Corrección | Estado |
|---|---|---|---|---|
| D01 | La aplicación no arrancaba: faltaba un bean de repositorio de catálogo | Repositorios declarados como interfaces anidadas, que Spring Data no detecta | Cada repositorio pasó a su propio archivo | Resuelto |
| D02 | La aplicación no arrancaba: faltaba RestClient.Builder | En Spring Boot 4 su autoconfiguración está en un módulo no incluido | El planificador construye su cliente con RestClient.builder() | Resuelto |
| D03 | Con urgencia inválida, la respuesta 422 omitía los demás errores (incumplía FE1) | La urgencia se convertía en el controlador antes de la validación completa | La urgencia se valida con el resto de campos, hoy en ValidadorRegistroIncidencia (CN33) | Resuelto |
| D04 | Ante un fallo de base de datos, el portal mostraba la página de error por defecto (FE3) | El manejo de FE3 solo existía en la API | El portal conserva los datos y ofrece reintentar (CN48); la API responde 503 (CN47) | Resuelto |
| D05 | El umbral de alerta de la política SLA no se usaba | El 80 % estaba fijado como constante | El umbral se lee de PoliticaSla (CB20) | Resuelto |
| D06 | El portal dependía del paquete api y la API de infrastructure, contra la dirección de capas | Clases de conversión y de demostración ubicadas en otra capa | EntradaRegistro pasó al paquete entrada y DemoRelojController a infrastructure.reloj | Resuelto |
| D07 | Sin conexión a Internet, el portal perdía los estilos y el menú desplegable (cambiar usuario y cerrar sesión) | Bootstrap y Bootstrap Icons se cargaban desde una CDN | Se sirven como WebJars desde la propia aplicación (ADR-06) | Resuelto |
| D08 | El Monitor SLA mostraba al Usuario Final el estado de sus incidencias, que es CU02 (fuera del prototipo) | La vista se abrió a todos los roles | El monitor se restringió a Técnicos N1 y N2 y Supervisor OTI y se quitaron los conteos por estado (ADR-07; prueba UI01) | Resuelto |

**Revisión de trazabilidad diseño ↔ código (01/12/2026).** Los nombres de métodos, atributos y paquetes del código se
alinearon con las Figuras 9 y 11 a 21 del Informe Final (por ejemplo, `IPriorizador.calcular`, `IGeneradorCodigo.siguiente`,
`ValidadorRegistroIncidencia.EntradaValida`, `RegistroHistorial` con actor y transición para RF08, y `CalendarioInstitucional`
y `SeguridadConfig` en `infrastructure.persistencia` y `infrastructure.configuracion`).
