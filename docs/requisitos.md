# Análisis de Requisitos — COAC Memoria

## 1. Actores del sistema
* **Público / Aficionado:** Consulta la edición en curso, fichas de agrupaciones y el archivo histórico sin iniciar sesión.
* **Agrupación:** Usuario autenticado que puede gestionar su inscripción y consultar sus datos.
* **Jurado:** Usuario autenticado que introduce y consulta puntuaciones de las actuaciones.
* **Personal Municipal (Admin):** Gestiona ediciones, plazos, sorteos, sesiones, usuarios y cataloga el archivo histórico.

## 2. Requisitos Funcionales (MVP)

### Front-office (Parte pública)
* **RF01 — Edición en curso:** Visualizar las agrupaciones inscritas, el orden de actuación y los resultados publicados de la edición activa.
* **RF02 — Ficha de agrupación:** Ver modalidad (comparsa, chirigota, coro, cuarteto), autoría, componentes, tipo y repertorio/letras.
* **RF03 — Archivo histórico:** Buscar agrupaciones y premios pasados filtrando por año, modalidad, nombre o autor (con paginación).
* **RF04 — Calendario:** Consultar las fechas de las sesiones del concurso.

### Back-office (Parte interna)
* **RF05 — Autenticación y usuarios:** Inicio de sesión y gestión de roles (Admin, Jurado, Agrupación).
* **RF06 — Gestión de ediciones:** Crear y editar ediciones (año, bases, plazos de inscripción, estado: abierta/cerrada).
* **RF07 — Gestión de inscripciones:** Dar de alta agrupaciones, su autoría y componentes asociadas a una edición.
* **RF08 — Sorteo y sesiones:** Asignar orden de actuación y programar agrupaciones en sesiones concretas.
* **RF09 — Puntuaciones del jurado:** Registrar puntuaciones por fase y agrupación, y publicar fallos.

## 3. Requisitos No Funcionales y Tácticas de Calidad
* **Seguridad:** Control de acceso basado en roles en vistas Vaadin (`@RolesAllowed`, `@PermitAll`) y en la capa de servicios.
* **Fiabilidad:** Uso de transacciones (`@Transactional`) en todos los métodos de servicio que modifican datos.
* **Eficiencia:** Listados paginados (`Pageable`) en el archivo histórico y consultas optimizadas para evitar el problema N+1.
* **Mantenibilidad:** Arquitectura en capas bien separada y pruebas automáticas con Maven.

## 4. Uso de herramientas de IA
* **Herramientas utilizadas:** Asistentes de IA para generación de estructura base, vistas de Vaadin, documentación inicial y pruebas.
* **Control:** Todo el código y documentación generados son revisados, comprendidos y validados por los integrantes del equipo antes de hacer commit.