# E3.4 · Pruebas y evidencias

## Resultado del 29 de diciembre de 2026

Versión candidata 1.0.0-rc3, Java 21.0.13.1, Maven 3.10.2, Spring Boot 4.2.1, Vaadin 25.4.0 y H2. Se arrancó el proyecto desde las fuentes con `./mvnw spring-boot:run` en Linux. También se ejecutó `./mvnw clean verify -Pe2e` con Chromium y Playwright para Java. Se comprobó el idioma del documento desde el navegador y se probaron el acceso público y las tres cuentas.

| Comprobación | Casos | Fallos | Errores | Omitidos |
| --- | ---: | ---: | ---: | ---: |
| CoacMemoriaApplicationTests | 24 | 0 | 0 | 0 |
| ClavesDemoTest | 2 | 0 | 0 | 0 |
| Total de la ejecución estándar | 26 | 0 | 0 | 0 |
| ConcursoIT, solo con el perfil e2e | 1 | 0 | 0 | 0 |
| Total con el perfil e2e | 27 | 0 | 0 | 0 |

Para ejecutar las 26 pruebas estándar, usa `./mvnw -B clean verify` o `.\mvnw.cmd -B clean verify` en Windows. Revisa los XML de `target/surefire-reports/`. Los tests de integración utilizan una base H2 en memoria, con claves efímeras y transacciones aisladas. Los tests del fichero de claves usan una carpeta temporal.

## Trazabilidad

| Requisito o táctica | Comprobación | Resultado esperado y observado |
| --- | --- | --- |
| RF01, RF02 | Consulta de ficha con y sin autorización | Solo aparecen los componentes autorizados |
| RF03 | Búsqueda combinada y paginación | 24 fichas cerradas en cuatro páginas de seis, con las dos primeras sin solapes |
| Eficiencia | Contador de sentencias de Hibernate con contexto limpio | Dos sentencias para la primera página completa de seis fichas, incluida la cuenta total |
| RF04, RF09 | Dos vocales y publicación del fallo | Media oculta antes de publicar, 90 puntos tras votos de 92,5 y 87,5, edición posterior rechazada |
| RF05 | Autorización en servicios y cuentas iniciales | Una agrupación no administra ni puntúa. No se pisan ficheros de claves y se rechaza una configuración parcial |
| RF06 | Años, fechas y cierre | Se bloquean año duplicado, plazo inverso, reapertura y cierre con resultados pendientes |
| RF07 | Alta, edición y baja | Se impiden cambios en fichas ajenas, dobles inscripciones y altas fuera de plazo |
| Fiabilidad | Error en el formato de un componente después de cambiar el nombre | La transacción se revierte. Se conservan el nombre inicial y los dos componentes previos |
| RF08 | Orden manual y sorteo | Se rechazan cruces de edición, puestos inválidos y grupos repetidos. Sorteo de doce posiciones consecutivas |
| RF09 | Actualización y retirada | El segundo voto del vocal actualiza el anterior. Se rechazan valores no finitos y puntos fuera del intervalo |
| RF04, RF10 | Filtros de sesión y de clasificación | Se mantiene el turno 2 tras filtrar la primera sesión. Hay resultados para las doce combinaciones de categoría y modalidad en las cuatro fases de 2027 |
| RF10 | Una agrupación actúa dos veces en la misma fase | El segundo pase afecta a la media únicamente al publicarse. El número de vocales distintos se mantiene |
| Datos iniciales | Conteos y separación por edición | 64 fichas, 22 sesiones, 157 actuaciones y 412 puntuaciones. El jurado ve tres actuaciones pendientes de 2027 y ninguna de la edición abierta |

## Prueba de navegador reproducible

La clase `ConcursoIT` está escrita en Java y se ejecuta mediante el perfil opcional de Maven. Desde la raíz del proyecto, ejecuta

```bash
./mvnw clean verify -Pe2e
```

En PowerShell usa `.\mvnw.cmd clean verify -Pe2e`. Revisa `target/failsafe-reports/` al terminar. Este perfil añade Playwright y puede descargar navegadores. Si ya hay un Chromium compatible, se puede indicar su ruta en la variable de entorno `CHROMIUM_BIN`. En el ensayo se utilizó esa opción. El arranque ordinario con `spring-boot:run` funciona sin activar este perfil.

El ensayo levanta la aplicación en un puerto libre de la interfaz local. Utiliza una base temporal, tres contraseñas aleatorias y una segunda instancia sobre esa misma base para comprobar la persistencia.

El ensayo filtró la portada, abrió la primera sesión y comprobó el turno 2, una combinación vacía y el restablecimiento de los filtros. En la clasificación de 2027 comprobó 28, 24, 18 y 12 resultados publicados en las fases sucesivas, un finalista al elegir Adultos y Comparsa y ningún resultado en la convocatoria abierta de 2028.

También se comprobaron la ficha de «Los Escribanos», la búsqueda «Caleta», el cambio de página, el acceso móvil a 390 píxeles, una inscripción para 2028 y el sorteo. El jurado guardó 84 y 91 puntos. Tras publicar «Final · Segundo pase», la clasificación de Gran Final mostró 15 agrupaciones, incluidas las tres pendientes con 92,50, 84,00 y 91,00. Los comentarios siguieron ocultos y los resultados se conservaron al reiniciar.

En modo desarrollo se registró la petición de abrir la URL local en dos arranques sucesivos con Maven. El entorno de prueba de Linux interceptó la solicitud al navegador del sistema y la vista se comprobó con Chromium sin escritorio gráfico. La preferencia de abrir pestaña o ventana depende del navegador del equipo.

## Capturas de la aplicación

- [Orden de la primera sesión de 2027](capturas/orden.png)
- [Filtro Juveniles y Chirigota en móvil](capturas/orden-movil.png)
- [Gran Final antes del segundo pase](capturas/clasificacion.png)

## Límites de la evidencia

No se ha comprobado el acceso desde la red de la UCA, el proveedor de nube, el túnel ni la ejecución de GitHub Actions en el repositorio del equipo. No se han realizado pruebas de carga, auditoría completa de accesibilidad ni pruebas exhaustivas de concurrencia. Antes de defender, verificar en el equipo de destino el teclado, el contraste, la sesión de cada perfil y el acceso desde otro dispositivo.
