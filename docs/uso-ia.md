# Uso de IA y responsabilidad

La documentación de partida mencionaba asistentes para el esqueleto de la aplicación, las vistas y la documentación. El equipo debe completar los nombres y los usos de aquellas herramientas si fueron distintas.

En la preparación de la versión candidata se usó **ChatGPT con Codex** para comparar el repositorio y el enunciado, proponer reglas pendientes de validación, desarrollar servicios y pantallas, escribir y ejecutar pruebas, revisar el arranque en navegador y redactar documentación y automatizaciones. Se usaron Maven, JUnit, H2 y Chromium con Playwright para comprobar el resultado. En la segunda revisión se comprobó el arranque con Maven Wrapper, se trasladó la configuración de idioma al servidor Java y se adaptó el ensayo de navegador a Java. Se consultó el ejemplo de otro equipo para comprobar la estructura del proyecto y la forma de arranque.

Para la tercera revisión se utilizaron las capturas aportadas por el equipo como referencia para los filtros de calendario y clasificación. Se amplió la demo con agrupaciones y sesiones ficticias, se configuró la apertura del navegador y se comprobaron los recorridos con Maven y Chromium.

Antes de integrar los cambios, ambos integrantes deben revisar el código y los documentos, confirmar o modificar las decisiones con el cliente y comprobar la aplicación en su entorno. Registrar en la pull request qué revisó cada persona y qué cambió después de la revisión. Las decisiones del cliente y las contribuciones individuales no pueden deducirse de una propuesta de código.

Para integrar la versión candidata en GitHub se utilizó ChatGPT para comparar con la rama principal, preparar una actualización revisable, mejorar la presentación del README y excluir del nuevo árbol los archivos locales y generados. Se intentó ejecutar `clean verify` con Java 21, pero el entorno no pudo descargar Maven Wrapper; la verificación de esta integración queda pendiente de GitHub Actions y de la revisión del equipo.
