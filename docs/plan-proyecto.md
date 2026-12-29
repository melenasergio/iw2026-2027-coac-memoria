# Plan de proyecto — COAC Memoria

## 1. Equipo y roles
| Integrante | Rol principal | Responsabilidades |
| :--- | :--- | :--- |
| **Sergio Cabrera** | Product Owner / Desarrollo | Gestión y priorización del backlog, comunicación con el cliente (profesor), análisis, código, pruebas y documentación. |
| **Rubén García** | Scrum Master / Desarrollo | Seguimiento del proceso, gestión de bloqueos, revisión de PRs, código, pruebas y documentación. |

## 2. Roadmap y Sprints
Debido al plazo de entrega (antes del 7 de enero de 2027), el equipo trabaja en **dos sprints intensivos** registrados como *Milestones* en GitHub:

* **Hito 0 (Inicio):** Configuración de la forja, `README.md`, `AGENTS.md`, `docs/plan-proyecto.md` y creación de Issues/Milestones.
* **Sprint 1 — Núcleo y Back-office:** Estructura base Maven/Spring Boot 4/Vaadin 25, seguridad por roles, CRUD de Ediciones, Agrupaciones e Inscripciones, y gestión de sesiones/jurado.
* **Sprint 2 — Front-office, Calidad y Despliegue:** Parte pública (edición en curso, ficha de agrupación, archivo histórico paginado), pruebas automáticas, verificación de tácticas de calidad, generación de Release `.jar` y despliegue en AWS.
* **Hito final:** Entrega completa, documentación final en `docs/` y defensa de 20 minutos.

## 3. Eventos de Scrum
* **Planificación de Sprint:** Al inicio de cada sprint se seleccionan y asignan los Issues del Milestone.
* **Daily Scrum (15 min):** Sincronización diaria rápida (qué hice ayer, qué hago hoy, qué me bloquea).
* **Review y Retrospectiva:** Al cerrar cada sprint se prueba el incremento completo, se actualiza este plan y se revisan mejoras.

## 4. Modelo de trabajo en GitHub
* **Fuente única de verdad:** Todo se gestiona en `iw2026-2027-coac-memoria`.
* **Issues:** Cada historia de usuario o tarea técnica tiene su propio Issue.
* **Ramas y Pull Requests:** Cada Issue se desarrolla en una rama independiente y se integra en `main` mediante Pull Request revisado por el otro compañero.
* **Documentación:** Versionada en `docs/` en formato Markdown.

## 5. Definición de Done (DoD)
Una funcionalidad se considera terminada únicamente cuando:
1. Funciona de punta a punta (interfaz Vaadin, lógica de servicio y persistencia en BD).
2. Compila sin errores con `mvn clean package`.
3. Tiene pruebas automáticas asociadas que pasan correctamente.
4. El Pull Request ha sido revisado e integrado en `main`.
5. La documentación afectada en `docs/` está actualizada.

## 6. Acuerdos del equipo y uso de IA
* **Reparto equilibrado:** Ambos integrantes contribuyen en código, pruebas y documentación.
* **Uso responsable de IA:** Se utilizan asistentes de IA para agilizar el desarrollo de código base, vistas y documentación, pero cada integrante revisa, comprende y responde de cada commit que firma.