# Registros de decisión arquitectónica (ADR)

Corresponden a la Tabla 10 del Informe Final (sección 4.1.1). ADR-06 y ADR-07 documentan las decisiones de la
interfaz web incorporadas en la construcción.

| ADR | Alternativas evaluadas | Decisión y consecuencia |
|---|---|---|
| **ADR-01** Unidad desplegable | La Guía pide «MVC + API REST para un microservicio de gestión de tickets». (a) Microservicio de tickets desplegado aparte, con portal y worker como clientes HTTP; (b) servicio de tickets con contrato REST propio (ITicketsREST, IJobsSLA) dentro de una unidad desplegable modular. | (b) para el prototipo: conserva el contrato REST del servicio de tickets, la separación MVC y las capas, con menos nodos, autenticación entre servicios y puntos de fallo (RNF03, RNF08). Extraer el servicio como microservicio desplegado aparte no exige cambiar las capas internas y queda como evolución. |
| **ADR-02** Avisos | (a) Envío dentro de la transacción; (b) broker de mensajería; (c) aviso PENDIENTE en la misma transacción y despacho posterior. | (c): consistencia entre ticket y aviso sin infraestructura adicional; entrega «al menos una vez», hasta 3 intentos. |
| **ADR-03** Persistencia | (a) Entidades de persistencia separadas con mapeadores; (b) anotaciones JPA en el dominio. | (b): el dominio no invoca SQL, HTTP ni Spring; solo declara metadatos de mapeo. Evita duplicar el modelo. |
| **ADR-04** Idempotencia | (a) Bandera en memoria; (b) bloqueo pesimista; (c) restricción única más verificación previa. | (c): un evento repetido viola la restricción y la transacción se revierte sin efectos; suficiente con un planificador. |
| **ADR-05** Estilo | Repositorio; tuberías y filtros; objetos distribuidos; capas sobre cliente-servidor. | Capas sobre cliente-servidor con cliente delgado: el registro es solicitud-respuesta y no hay distribución que justifique objetos distribuidos. |
| **ADR-06** Bibliotecas de presentación | (a) CSS propio sin bibliotecas; (b) Bootstrap desde una CDN; (c) Bootstrap 5 y Bootstrap Icons empaquetados como WebJars y servidos por la propia aplicación. | (c): componentes visuales consistentes que apoyan la aprendibilidad (RNF07) sin lógica en el navegador (cliente delgado) y sin depender de Internet ni instalar software (RNF10). |
| **ADR-07** Visibilidad de CU09 y CU10 | (a) Solo log de la aplicación; (b) vista de consulta para todos los roles (implicaría CU02 y CU11, fuera del prototipo); (c) Monitor SLA de solo lectura para los receptores de los avisos (Técnicos N1 y N2, Supervisor OTI). | (c): hace observables las postcondiciones de CU09 y CU10 (ciclo vigente, historial y avisos) sin agregar reglas de negocio ni casos de uso. El Usuario Final no accede al monitor (403), por lo que CU02 y CU11 siguen fuera del prototipo. |
