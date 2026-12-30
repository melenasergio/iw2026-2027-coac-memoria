# AGENTS.md — Convenciones del proyecto COAC Memoria

## Stack obligatorio
- Java 21 (LTS)
- Spring Boot 4
- Vaadin 25 (interfaz en Java)
- Apache Maven
- Base de datos H2 en modo fichero con Spring Data JPA

## Arquitectura en capas
- `domain` / `entity`: Entidades JPA (Edicion, Agrupacion, Inscripcion, Usuario, Sesion, Puntuacion).
- `repository`: Interfaces `JpaRepository` con consultas optimizadas (evitar N+1 y usar paginación con `Pageable`).
- `service`: Lógica de negocio con `@Transactional`. Nunca acceder a repositorios directamente desde las vistas.
- `views`: Vistas de Vaadin 25 separadas en `views.publico` (Front-office) y `views.admin` (Back-office), protegidas con roles de Spring Security (`@RolesAllowed`, `@PermitAll`).
- `security`: Configuración de Spring Security y servicio de usuario autenticado.

## Convenciones de código y Git
- Idioma del código de dominio y la interfaz: **Español**.
- Nombres de clases en PascalCase, métodos/variables en camelCase.
- Cada funcionalidad debe implementarse **de punta a punta** (entidad + repositorio + servicio + vista + pruebas).
- Ramas por funcionalidad: `feature/nombre-tarea` o `fix/nombre-error`.
- No hacer push directo a `main`: usar **Pull Requests** revisados por el otro integrante del equipo.
- Nunca subir contraseñas reales de administrador ni claves de AWS al repositorio.

## Reglas para asistentes de IA
- Generar código limpio, compilable y compatible con Java 21, Spring Boot 4 y Vaadin 25.
- Añadir pruebas unitarias o de integración para la lógica de negocio principal.
- Recordar siempre que los requisitos definitivos los decide el equipo tras acordarlos con el cliente (profesor).

## Versión candidata
- La inscripción se representa por la ficha de Agrupacion en una edición. Revisar docs/requisitos.md antes de ampliar el dominio.
- Ejecutar el objetivo clean verify con Java 21. El recorrido opcional en Java con el perfil e2e se explica en docs/pruebas.md.
- Mantener fuera de Git las carpetas privado, data, target y los recursos generados por Vaadin.
