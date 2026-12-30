# COAC Memoria

Proyecto de Ingeniería Web de la Universidad de Cádiz, curso 2026/2027. Desde la portada se accede al calendario, la clasificación por fases y el archivo histórico. Las agrupaciones se inscriben, el jurado puntúa y el personal municipal organiza el concurso y publica los fallos.

## Qué puedes hacer

| Perfil | Funcionalidades |
| --- | --- |
| Público | Consultar el programa, filtrar actuaciones, ver clasificaciones y recorrer el archivo histórico. |
| Agrupación | Gestionar su ficha e inscripción en una edición abierta. |
| Jurado | Registrar y corregir sus puntuaciones antes de publicar el fallo. |
| Administración | Gestionar ediciones, inscripciones, sesiones y actuaciones; sortear turnos y publicar fallos. |

## Vista previa

**Clasificación del concurso**

![Clasificación del COAC por fases, categoría y modalidad](docs/capturas/clasificacion.png)

**Orden de actuación**

![Orden de actuación con filtros de modalidad y categoría](docs/capturas/orden.png)

[Ver la versión móvil del orden de actuación](docs/capturas/orden-movil.png).

## Arranque rápido con Maven

1. Instala el **JDK 21**. Comprueba en la terminal que `java -version` y `javac -version` muestran la versión 21.
2. Descomprime el proyecto y abre una terminal en la carpeta que contiene `pom.xml`, `mvnw`, `.mvn` y `src`. En IntelliJ IDEA abre esa carpeta como proyecto Maven y selecciona el JDK 21.
3. En Git Bash, macOS o Linux, ejecuta

   ```bash
   ./mvnw spring-boot:run
   ```

   En PowerShell de Windows, el comando equivalente es

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Cuando el servidor esté listo, Vaadin pedirá al navegador predeterminado que abra la portada. El navegador decide si usa una pestaña o una ventana. Si trabajas sin escritorio o no se abre, entra en [http://localhost:8080/](http://localhost:8080/). Deja la terminal abierta mientras uses la aplicación. Para pararla, pulsa Ctrl+C.

El wrapper descarga Maven y las dependencias en la primera ejecución. Usa una conexión a Internet. Si al descomprimir se pierde el permiso de ejecución en Linux o macOS, usa `chmod +x mvnw` y repite el paso 3. Si otro proceso está usando el puerto 8080, detén la otra instancia antes de arrancar.

## Probar la demo

En las tres ediciones hay **64 agrupaciones, 22 sesiones, 157 actuaciones y 412 votos** de ejemplo. Los datos son ficticios.

| Edición | Inscritas | Sesiones | Qué probar |
| --- | ---: | ---: | --- |
| 2027 · En curso | 28 | 11 | Calendario, clasificación y un fallo pendiente de publicación |
| 2026 · Cerrada | 24 | 10 | Archivo, premios, componentes autorizados y resultados de las cuatro fases |
| 2028 · Abierta | 12 | 1 | Nueva inscripción y sorteo de una sesión vacía |

1. En [Calendario](http://localhost:8080/calendario), abre **Preliminares · Sesión 1** de 2027 con **Ver orden de actuación**. Elige **Juveniles** y **Chirigota**. Quedará «Con la mochila a cuestas» en el turno 2 de los siete originales. Pulsa **Limpiar filtros** para recuperar el programa.
2. En [Clasificación](http://localhost:8080/clasificacion), prueba las cuatro fases de 2027. Con las categorías y modalidades en **Todas**, verás 28 agrupaciones en Preliminares, 24 en Cuartos de Final, 18 en Semifinales y 12 en Gran Final. Pulsa el nombre de una agrupación para ver su ficha.
3. Para ensayar el fallo de **Final · Segundo pase**, entra como `jurado` y vota a «Los que llegan tarde» y «La marea». «Los Escribanos» ya tiene 92,50 puntos. Después entra como `admin`, elige esa sesión en **Sesiones y fallos** y confirma **Publicar fallo**. Al actualizar la Gran Final aparecerán 15 agrupaciones.

**Si ya usabas una versión anterior**, descomprime el ZIP en otra carpeta. La demo ampliada utiliza `data/coac-demo-v2.mv.db`. La base anterior se conserva aparte y sus cambios no se importan automáticamente. Al reiniciar esta versión se conservan las pruebas hechas en ella.

## Cuentas de prueba

En el primer arranque con una base vacía, la aplicación genera tres contraseñas aleatorias en **`privado/acceso.properties`**. Para cada perfil, usa el nombre de la segunda columna y copia como contraseña el valor situado después de `=` en la propiedad correspondiente.

| Perfil | Usuario | Propiedad de la contraseña |
| --- | --- | --- |
| Administración | `admin` | `coac.admin` |
| Jurado | `jurado` | `coac.jurado` |
| Agrupación | `agrupacion` | `coac.agrupacion` |
| Público | Acceso libre | Sin contraseña |

Los dos vocales de muestra adicionales solo aportan votos históricos y tienen el acceso desactivado. Cada instalación nueva genera sus propias claves salvo que se configuren previamente. Se conservan las cuentas y los resultados al reiniciar en la misma carpeta. El fichero de configuración privada y la base de datos se excluyen de Git.

## Estructura y pruebas

El código de aplicación, las vistas de Vaadin Flow y las pruebas se escriben en Java 21. El proyecto usa Spring Boot 4.2.1, Vaadin 25.4.0, Spring Security, JPA y H2. Maven Wrapper utiliza Maven 3.10.2. Vaadin gestiona los recursos del navegador. La carpeta `src/main/frontend/generated/` puede aparecer al arrancar. Se regenera automáticamente.

| Ruta | Contenido |
| --- | --- |
| `src/main/java/es/uca/iw/coac/` | Clase principal, dominio, repositorios, servicios, seguridad y vistas Java |
| `src/main/resources/` | Configuración y estilos CSS |
| `src/test/java/` | Pruebas automáticas de negocio e integración |
| `src/e2e/java/` | Ensayo opcional del concurso en Chromium con Playwright para Java |
| `docs/` | Documentación de la entrega |

Ejecuta `./mvnw test` para comprobar los servicios o `./mvnw clean verify` para verificar y empaquetar el proyecto. El perfil opcional de navegador se explica en [pruebas](docs/pruebas.md).

## Equipo

**Sergio Cabrera** ejerce de Product Owner y desarrollador. **Rubén García** ejerce de Scrum Master y desarrollador.

[Repositorio del equipo](https://github.com/melenasergio/iw2026-2027-coac-memoria) · Versión candidata `1.0.0-rc3`

## Documentación

- [E3.1 · Plan de proyecto](docs/plan-proyecto.md)
- [E3.2 · Requisitos, reglas provisionales y límites](docs/requisitos.md)
- [E3.3 · Diseño y construcción, diagramas C4](docs/diseno.md)
- [E3.4 · Pruebas y evidencias](docs/pruebas.md)
- [E3.5 · Despliegue y operaciones](docs/despliegue.md)
- [Preparación de entrega y defensa](docs/defensa.md)
- [Uso de IA y revisión](docs/uso-ia.md)
