# COAC Memoria — Gestión del Concurso y Archivo Histórico del Carnaval

Plataforma web de código abierto para la gestión integral del Concurso Oficial de Agrupaciones Carnavalescas (COAC) del Ayuntamiento de Cádiz y la conservación de su memoria histórica.

Proyecto de prácticas de la asignatura **Ingeniería Web** (Grado en Ingeniería Informática, Universidad de Cádiz — curso 2026/2027).

## Equipo
* **Sergio Cabrera** — Product Owner & Desarrollo
* **Rubén García** — Scrum Master & Desarrollo

## Stack tecnológico
* **Backend:** Java 21 + Spring Boot 4
* **Frontend:** Vaadin 25
* **Base de datos:** H2 Database (persistencia en fichero)
* **Construcción y pruebas:** Apache Maven
* **Despliegue:** AWS
* **Forja y gestión:** GitHub (Issues, Milestones, Pull Requests y Releases)

## Cómo ejecutar en local
1. Clonar el repositorio:
   ```bash
    git clone https://github.com/melenasergio/iw2026-2027-coac-memoria.git

```
2. Entrar en la carpeta y arrancar con Maven:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Abrir el navegador en `http://localhost:8080`.

## Documentación
Toda la documentación del proyecto se encuentra en formato Markdown dentro de la carpeta [`docs/`](docs/):
* [Plan de proyecto](docs/plan-proyecto.md)
* [Análisis de requisitos](docs/requisitos.md)
* [Diseño y construcción](docs/diseno.md)
* [Pruebas](docs/pruebas.md)
* [Despliegue y operaciones](docs/despliegue.md)