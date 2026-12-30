# E3.3 · Diseño y construcción

## C4 · Contexto

```mermaid
flowchart TB
    P["Afición y prensa"] -->|"Consulta concurso y memoria"| S["COAC Memoria"]
    A["Representante"] -->|"Inscribe y mantiene su ficha"| S
    J["Vocal del jurado"] -->|"Puntúa actuaciones"| S
    M["Personal municipal"] -->|"Programa y publica fallos"| S
```

## C4 · Contenedores

```mermaid
flowchart TB
    B["Navegador"] -->|"HTTP en red de prueba o HTTPS con proxy"| W
    subgraph Sistema["COAC Memoria · una instancia"]
        W["Aplicación Java 21 · Spring Boot 4 · Vaadin 25"] -->|"Spring Data JPA y JDBC"| D[("H2 en fichero")]
        W -->|"Lee las claves al inicializar"| C["Configuración privada"]
    end
```

El servidor entrega la interfaz y mantiene la sesión. Cada pestaña tiene su propia interfaz, pero las pestañas de un mismo perfil de navegador comparten autenticación. Para ensayar varios roles se requieren perfiles de navegador independientes. El almacenamiento en fichero implica una única instancia y un directorio persistente.

## C4 · Componentes

```mermaid
flowchart TB
    Navegador --> Seguridad["Spring Security y Vaadin"]
    Seguridad --> Publico["views.publico"]
    Seguridad --> Gestion["views.admin"]
    Publico --> Lectura["ConsultaService y EdicionService"]
    Gestion --> Negocio["Servicios de gestión"]
    Lectura --> Datos["Repositorios Spring Data JPA"]
    Negocio --> Datos
    Datos --> H2[("H2")]
```

- Las vistas públicas admiten acceso anónimo. Las de gestión usan `@RolesAllowed`. La navegación se construye a partir del usuario autenticado. La capa de servicios aplica `@PreAuthorize` y verifica la propiedad de las inscripciones.
- `UsuarioDetailsService` adapta la cuenta a Spring Security. `ClavesDemo` obtiene las claves iniciales. Las cuentas de acceso guardan hashes BCrypt. Los dos vocales de muestra están inhabilitados para iniciar sesión. El listado de cuentas solo expone usuario, nombre y perfil.
- `ConsultaService` devuelve resúmenes para las fichas y agrega medias publicadas. El archivo pagina en base de datos. El calendario agrupa por sesión sin solicitar los votos de cada actuación de forma individual.
- Las escrituras se ejecutan en transacciones. El bloqueo de la edición coordina operaciones de gestión y publicación. El servicio vuelve a consultar el estado antes de guardar. La interfaz abierta en otra ventana requiere actualizarse para ver cambios.
- Un cambio de componentes reemplaza la lista dentro de la misma transacción de la ficha. `spring.jpa.open-in-view=false` obliga a preparar los datos antes de mostrarlos.

## Calendario y clasificación

El año que se elige en portada se transmite a los enlaces de calendario y clasificación con el parámetro `edicion`. Si falta o no existe, se preselecciona la edición en curso. El calendario recibe los turnos ordenados y filtra en memoria la sesión abierta. Cada fila conserva su número de orden. Los datos de categoría, modalidad, peña y localidad proceden de la inscripción.

La clasificación filtra las sesiones publicadas de la edición y la fase solicitadas antes de agrupar por inscripción. La consulta calcula la media de todos los votos visibles por agrupación y el número de vocales distintos. Si una agrupación actúa dos veces en la misma fase, los votos de ambos pases publicados cuentan para la media. El mismo vocal cuenta una sola vez en la columna «Jurados». El servicio ordena los resultados a partir de la consulta y comparte puesto cuando las medias coinciden al redondear a dos decimales.

La publicación compara el número de actuaciones de la sesión con el total de actuaciones distintas que ya han recibido algún voto. Así, dos votos para un grupo no compensan la ausencia de puntuación de otro. Se realizan dos recuentos con independencia del número de grupos.

## Modelo de datos

```mermaid
erDiagram
    EDICION ||--o{ AGRUPACION : recibe
    EDICION ||--o{ SESION : programa
    AGRUPACION ||--o{ COMPONENTE : incluye
    AGRUPACION ||--o{ ACTUACION : presenta
    SESION ||--o{ ACTUACION : ordena
    ACTUACION ||--o{ PUNTUACION : recibe
    USUARIO ||--o{ PUNTUACION : emite
```

El año y el nombre de usuario son únicos. La agrupación almacena el nombre de la cuenta representante como referencia opcional, validada por el servicio. No hay clave foránea para esa referencia. Si se permite renombrar o eliminar usuarios habrá que migrarla. La edición y la agrupación determinan la inscripción. La base restringe las parejas de sesión y orden, sesión y grupo, actuación y jurado, edición y nombre, y edición y representante.

## Construcción

El `pom.xml` fija Spring Boot 4.2.1, Vaadin 25.4.0 y Java 21. El wrapper usa Maven 3.10.2. El objetivo `build-frontend` prepara el cliente. El plugin de Spring Boot genera el JAR autocontenido. El archivo de la demostración se almacena en `data/coac-demo-v2.mv.db`. Se utiliza actualización automática de esquema para este entorno docente. Antes de evolucionar datos reales serían necesarias migraciones versionadas y pruebas de restauración.
