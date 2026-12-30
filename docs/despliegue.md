# E3.5 · Despliegue y operaciones

## Ejecución del proyecto desde las fuentes

Usa el JDK 21. Desde la raíz del proyecto ejecuta `./mvnw spring-boot:run`. En PowerShell usa `.\mvnw.cmd spring-boot:run`. Al completar el arranque en modo desarrollo, Vaadin solicita al navegador abrir [la portada local](http://localhost:8080/). Si no hay navegador asociado, abre ese enlace manualmente. Consulta las tres claves en `privado/acceso.properties`. Para detenerlo, pulsa Ctrl+C. La base H2 está en `data/coac-demo-v2.mv.db`.

Esta modalidad activa el entorno de desarrollo de Vaadin. Se ha comprobado el arranque desde las fuentes. Para exponer el servicio fuera del equipo utiliza el paquete de producción, con datos ficticios y acceso limitado a la prueba.

## Preparación de la release para evaluación

La entrega de P00 incluye un JAR en Releases. Se genera además del proyecto Maven. El entorno de evaluación y su URL siguen por confirmar.

1. Ejecuta `./mvnw clean verify` y comprueba los resultados descritos en [pruebas](pruebas.md).
2. El artefacto se genera en `target/coac-memoria-1.0.0-rc3.jar`. Para el servidor de evaluación elige una carpeta persistente y ejecuta el JAR con Java 21. El directorio de trabajo determina qué base y configuración se usan. Para conservar las claves de prueba en una instalación nueva, copia el fichero `privado/acceso.properties` por un canal privado antes del primer arranque.
3. En una carpeta nueva sin configuración, el primer arranque genera claves aleatorias en `privado/acceso.properties`. En un servidor se pueden suministrar las tres variables `COAC_ADMIN`, `COAC_JURADO` y `COAC_AGRUPACION` antes de iniciar. Usa valores distintos, de 12 a 72 caracteres ASCII imprimibles sin espacios. Si falta alguna, el arranque de una base vacía falla.
4. Si ya hay usuarios, la aplicación conserva sus contraseñas y sus datos. Cambiar solo el fichero o las variables no cambia esas contraseñas. Guarda las claves iniciales en un lugar privado. Evita mezclar variables de entorno con el fichero privado, porque las variables tienen prioridad.
5. Con el navegador, prueba la portada, `/calendario`, `/clasificacion`, `/archivo` y `/login` en la URL de evaluación. Comprueba los tres perfiles en navegadores independientes y cierra las sesiones de prueba.

## Acceso desde la UCA

Conecta el portátil a la red del aula. En Windows ejecuta `ipconfig`. En Linux usa `ip -4 addr`. En macOS consulta la dirección del adaptador activo en los ajustes de red. Selecciona la IPv4 de la UCA que comienza por `10.` y descarta las interfaces virtuales. La dirección que se entrega tiene la forma `http://10.x.x.x:8080/` con los cuatro números reales.

Verifica que se admite el puerto TCP de la aplicación solo en la red de prueba. Comprueba desde otro dispositivo de la misma red si carga la página y se puede iniciar sesión. No entregues la dirección de bucle local. Si el aula aísla los dispositivos o el profesor va a probar desde fuera, utiliza una opción HTTPS. En HTTP usa solo cuentas y datos ficticios.

## Alternativa HTTPS

Si el equipo ya tiene ngrok configurado, con la aplicación en marcha puede ejecutar `ngrok http 8080`. Usar la URL HTTPS que muestre la herramienta y probar el acceso desde una conexión distinta. Mantener la aplicación y el túnel disponibles durante la evaluación. Cerrar el túnel al terminar. No subir tokens al repositorio.

Para una instancia de nube se necesita Java 21, una cuenta de servicio sin privilegios, una única instancia con directorio persistente, un proxy HTTPS y las tres variables privadas. No compartas accesos al panel del proveedor. Anota el dominio y comprueba cada recorrido antes de anunciar el despliegue. Esta variante no ha sido ejecutada en la revisión.

## Publicación y reversión

La acción `verificar.yml` ejecuta Maven en pull requests, cambios en main, etiquetas que empiecen por v y ejecuciones manuales. Conserva informes XML y el JAR. Para una etiqueta como `v1.0.0-rc3` subida al remoto, solicita crear un borrador de release después de verificar. El equipo debe revisar y publicar ese borrador. Si la forja no permite escribir en Releases desde Actions, crearla manualmente con el JAR que haya pasado la verificación. Excluir siempre la configuración privada y los datos de prueba.

Antes de actualizar, detener el proceso de forma ordenada con Ctrl+C. Conservar una copia privada de `data/`, de la configuración y del JAR previo. Restaurar siempre el conjunto correspondiente a una misma versión. Para repetir un ensayo, extraer el proyecto en otra carpeta vacía y ejecutar el comando de Maven. Las bases anteriores `coacdb.mv.db` y `coac-demo-v1.mv.db` se conservan aparte. Esta versión no las importa automáticamente. No borrar la original.

| Síntoma | Comprobación |
| --- | --- |
| El proceso no inicia | Comprobar Java 21, el puerto libre, permisos de escritura y las tres claves cuando se configuran a mano |
| La base aparece bloqueada | Detener la otra instancia que usa el mismo directorio |
| Las claves no funcionan | Comprobar qué directorio y configuración se usaron al crear las cuentas |
| No aparece una edición para inscribir | Comprobar estado ABIERTA y fecha de Madrid. La edición de ejemplo admite altas hasta 38 días después de inicializar la base |
| El profesor no puede entrar | Probar el puerto desde otro equipo, comprobar la IP y el cortafuegos o renovar la URL del túnel |
