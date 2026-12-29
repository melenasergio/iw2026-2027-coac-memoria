# Diseño y Construcción — COAC Memoria

## 1. Arquitectura C4 (Contexto y Contenedores)

```mermaid
flowchart TB
    subgraph Usuarios
        pub[Aficionado / Investigador]
        adm[Personal Municipal / Admin]
        jur[Jurado]
        agr[Agrupación]
    end

    subgraph Sistema["COAC Memoria (AWS)"]
        app["Aplicación Web Monolítica\n(Java 21 + Spring Boot 4 + Vaadin 25)"]
        db[("Base de Datos H2\n(./data/coacdb)")]
    end

    pub -->|HTTPS - Front-office| app
    adm -->|HTTPS - Back-office| app
    jur -->|HTTPS - Back-office| app
    agr -->|HTTPS - Back-office| app
    app -->|Spring Data JPA| db
```

## 2. Arquitectura en capas (Componentes)
El proyecto sigue una arquitectura en capas clásica:
1. **`views` (Vaadin 25):** Vistas públicas (`views.publico`) y de gestión (`views.admin`). Solo llaman a la capa de servicios.
2. **`security` (Spring Security):** Configuración de autenticación, cifrado de contraseñas (`BCrypt`) y roles.
3. **`service`:** Lógica de negocio y reglas del dominio. Anotada con `@Transactional`.
4. **`repository` (Spring Data JPA):** Interfaces de acceso a datos con soporte de paginación.
5. **`domain` (Entidades JPA):** Modelo relacional persistido en H2.

## 3. Modelo de Dominio (Entidades principales)
* **`Usuario`:** `id`, `username`, `passwordHash`, `nombre`, `rol` (`ADMIN`, `JURADO`, `AGRUPACION`).
* **`Edicion`:** `id`, `anio`, `nombre`, `fechaInicioInscripcion`, `fechaFinInscripcion`, `estado` (`ABIERTA`, `EN_CURSO`, `CERRADA`).
* **`Agrupacion`:** `id`, `nombre`, `modalidad` (`COMPARSA`, `CHIRIGOTA`, `CORO`, `CUARTETO`), `autorLetra`, `autorMusica`, `tipo`, `edicion` (ManyToOne).
* **`Componente`:** `id`, `nombre`, `rol` (ej. tenor, caja, guitarra), `agrupacion` (ManyToOne).
* **`Sesion`:** `id`, `nombre`, `fase` (`PRELIMINAR`, `CUARTOS`, `SEMIFINAL`, `FINAL`), `fecha`, `edicion` (ManyToOne).
* **`Actuacion`:** `id`, `orden`, `sesion` (ManyToOne), `agrupacion` (ManyToOne).
* **`Puntuacion`:** `id`, `puntos`, `comentario`, `actuacion` (ManyToOne), `jurado` (ManyToOne -> Usuario).

## 4. Configuración de Base de Datos (H2)
En `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:file:./data/coacdb;AUTO_SERVER=TRUE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Consola web de H2 para desarrollo (http://localhost:8080/h2-console)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```