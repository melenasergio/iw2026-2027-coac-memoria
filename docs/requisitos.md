# E3.2 · Análisis de requisitos

El Ayuntamiento de Cádiz es el organizador ficticio. El concurso produce datos que deben seguir accesibles al cerrar la edición. El alcance se organiza por recorridos comprobables. Las reglas de la versión candidata quedan pendientes de validación con el profesor.

## Qué puede hacer cada perfil

| ID | Actor y objetivo | Criterio observable en la versión candidata |
| --- | --- | --- |
| RF01 | Público · seguir la edición | En `/` se propone una edición en curso. Se puede cambiar de año, buscar por nombre, filtrar por categoría y modalidad y abrir el programa y la clasificación de esa edición. |
| RF02 | Público · consultar una ficha | «Ver ficha» muestra tipo, categoría, modalidad, localidad, peña, autoría, repertorio en texto y componentes autorizados. No muestra la cuenta del representante. |
| RF03 | Público · investigar el archivo | `/archivo` filtra ediciones cerradas por año, categoría, modalidad, nombre o autor y premio. Devuelve seis fichas por página como máximo. |
| RF04 | Público · consultar el programa | En `/calendario` se eligen edición y fase. Cada sesión muestra fecha, hora y orden. El detalle filtra por categoría y modalidad y conserva el turno asignado. |
| RF05 | Administración · dar acceso | `/usuarios` permite crear una cuenta y asignar un perfil. Cada perfil accede a sus vistas. No se admite cambio posterior de rol desde esta pantalla. |
| RF06 | Administración · gestionar ediciones | `/ediciones` permite crear, corregir y eliminar ediciones vacías y abiertas o en curso, fijar bases, plazos y estado. Se rechazan años repetidos, plazos invertidos y cambios en el archivo cerrado. |
| RF07 | Agrupación y administración · gestionar inscripciones | `/inscripciones` registra una ficha por edición y representante. El representante solo gestiona las suyas y debe estar en plazo. El personal puede dar altas sin cuenta asociada y asignar premios antes del cierre. |
| RF08 | Administración · preparar las sesiones | `/sesiones` gestiona la fase, fecha y hora. En `/actuaciones` se asigna un turno manual o se sortean todas las agrupaciones en una sesión vacía. Se impiden duplicados y cruces de edición. |
| RF09 | Jurado y administración · publicar resultados | En `/puntuaciones` cada vocal solo ve, modifica y retira sus votos. En `/sesiones` administración confirma el fallo. Se publica la media y se bloquean los votos. |
| RF10 | Público · consultar la clasificación | `/clasificacion` filtra por edición, categoría, modalidad y fase. Muestra puesto, agrupación, categoría, modalidad, vocales distintos y media de los votos publicados. |

## Información y reglas que debe validar el cliente

- **Inscripción.** En esta versión una ficha de agrupación en un año representa su inscripción. Un nombre no se repite en la edición. El plazo incluye ambas fechas según la hora de Madrid. Administración puede corregir datos mientras la edición siga abierta o en curso. ¿Hace falta admitir varias agrupaciones por representante, documentación y aprobación?
- **Privacidad.** El nombre del grupo, la categoría, la modalidad, la localidad, la peña, la autoría, el tipo y el repertorio se publican al guardar. Los componentes requieren marcar una casilla. Para la demo se usan nombres ficticios. ¿Qué forma de autorización, plazo de conservación y tratamiento de menores establece el cliente?
- **Sorteo.** Una sesión vacía admite un sorteo completo, sin reparto entre sesiones ni cabezas de serie. Una agrupación puede actuar en sesiones distintas. ¿Qué restricciones hay por fase y modalidad?
- **Clasificación.** Las categorías son Adultos, Juveniles e Infantiles. Las modalidades son Comparsa, Chirigota, Coro y Cuarteto. Se consultan por separado Preliminares, Cuartos de Final, Semifinales y Gran Final. Los puestos se calculan entre los grupos que pasan los filtros. En caso de empate a dos decimales se comparte el puesto y se salta el siguiente. ¿Desea el cliente otro criterio de desempate?
- **Jurado.** Un voto por pareja de vocal y actuación, entre 0 y 100. Se permite publicar en una edición en curso cuando cada actuación de la sesión tiene al menos un voto. Se muestra la media aritmética con dos decimales. ¿Se exige que hayan votado todos los vocales? ¿Hay mínimos, ponderaciones o desempates?
- **Cierre y premios.** Administración anota el premio en la ficha antes del cierre. La aplicación no deduce el premio de la media. Para cerrar se exigen fallos publicados en todas las sesiones con actuaciones. Tras cerrar, la edición es de solo lectura. ¿Qué procedimiento de rectificación y catalogación histórica se necesita?

## Límites del incremento

Se mantienen como ampliaciones la gestión posterior de roles, la recuperación de cuentas, los adjuntos, el nombramiento del jurado por edición, los pases automáticos de fase, la gestión de actuaciones de calle y la importación de fondos antiguos. El repertorio es un campo de texto por ficha. El modelo no identifica a una misma agrupación a lo largo de los años.

La comprobación de accesibilidad cubre aspectos concretos de navegación y diseño. Para usar datos reales harían falta una revisión de privacidad y una auditoría de accesibilidad. Los resultados técnicos están en [pruebas](pruebas.md).
