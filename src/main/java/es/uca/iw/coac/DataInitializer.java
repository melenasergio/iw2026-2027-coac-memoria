package es.uca.iw.coac;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.security.ClavesDemo;
import java.io.IOException;
import java.nio.file.Path;
import es.uca.iw.coac.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final EdicionRepository ediciones;
    private final AgrupacionRepository grupos;
    private final ComponenteRepository componentes;
    private final SesionRepository sesiones;
    private final ActuacionRepository actuaciones;
    private final PuntuacionRepository votos;
    private final PasswordEncoder encoder;
    private final Environment config;

    public DataInitializer(UsuarioRepository usuarios, EdicionRepository ediciones, AgrupacionRepository grupos,
                           ComponenteRepository componentes, SesionRepository sesiones, ActuacionRepository actuaciones,
                           PuntuacionRepository votos, PasswordEncoder encoder, Environment config) {
        this.usuarios = usuarios;
        this.ediciones = ediciones;
        this.grupos = grupos;
        this.componentes = componentes;
        this.sesiones = sesiones;
        this.actuaciones = actuaciones;
        this.votos = votos;
        this.encoder = encoder;
        this.config = config;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (usuarios.count() != 0) return;
        Map<Rol, String> claves = ClavesDemo.iniciales(config, Path.of("privado", "acceso.properties"));
        for (Rol rol : Rol.values()) {
            String login = rol.name().toLowerCase(Locale.ROOT);
            String clave = claves.get(rol);
            usuarios.save(new Usuario(login, encoder.encode(clave), "Demo " + login, rol));
        }
        Usuario titular = usuarios.findByUsername("jurado").orElseThrow();
        // Vocales ficticios para simular medias de varios jueces. No admiten inicio de sesión.
        List<Usuario> tribunal = List.of(titular,
                usuarios.save(new Usuario("vocal.mar", "!", "Vocal de muestra · Mar", Rol.JURADO)),
                usuarios.save(new Usuario("vocal.sal", "!", "Vocal de muestra · Sal", Rol.JURADO)));

        Edicion archivo = edicion(2026, EstadoEdicion.CERRADA, LocalDate.of(2025, 11, 1));
        Edicion actual = edicion(2027, EstadoEdicion.EN_CURSO, LocalDate.of(2026, 11, 1));
        LocalDate hoy = LocalDate.now(ZoneId.of("Europe/Madrid"));
        Edicion abierta = edicion(2028, EstadoEdicion.ABIERTA, hoy.minusDays(7));

        List<Agrupacion> historicas = inscribir(archivo, ARCHIVO);
        List<Agrupacion> inscritas = inscribir(actual, CONCURSO);
        inscribir(abierta, CONVOCATORIA);
        abierta.setBases("Convocatoria de demostración. Una inscripción por representante. "
                + "Indica categoría, modalidad y autoría. Utiliza únicamente datos ficticios.");
        sesiones.save(new Sesion("Sesión para sorteo", Fase.PRELIMINAR,
                LocalDate.of(2028, 1, 18), abierta));

        // Los doce primeros cubren todas las combinaciones de categoría y modalidad.
        programar(archivo, historicas, tribunal, Fase.PRELIMINAR, 24, 4, 12);
        programar(archivo, historicas, tribunal, Fase.CUARTOS, 20, 3, 21);
        programar(archivo, historicas, tribunal, Fase.SEMIFINAL, 16, 2, 28);
        programar(archivo, historicas, tribunal, Fase.FINAL, 12, 1, 35);

        programar(actual, inscritas, tribunal, Fase.PRELIMINAR, 28, 4, 20);
        programar(actual, inscritas, tribunal, Fase.CUARTOS, 24, 3, 28);
        programar(actual, inscritas, tribunal, Fase.SEMIFINAL, 18, 2, 34);
        programar(actual, inscritas, tribunal, Fase.FINAL, 12, 1, 41);

        // Se deja una sesión sin publicar para ensayar el flujo del jurado y la administración.
        Sesion pendiente = new Sesion("Final · Segundo pase", Fase.FINAL, LocalDate.of(2027, 2, 11), actual);
        pendiente.setHora(LocalTime.of(21, 0));
        sesiones.save(pendiente);
        for (int i = 0; i < 3; i++) {
            var a = actuaciones.save(new Actuacion(i + 1, pendiente, inscritas.get(12 + i)));
            if (i == 0) votos.save(new Puntuacion(92.5, "Buena afinación.", a, titular));
        }
    }

    private Edicion edicion(int anio, EstadoEdicion estado, LocalDate inicio) {
        return ediciones.save(new Edicion(anio, "COAC " + anio, inicio, inicio.plusDays(45), estado));
    }

    private List<Agrupacion> inscribir(Edicion e, String[] nombres) {
        List<Agrupacion> lista = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            int k = (i + e.getAnio()) % LUGARES.length;
            String letra = AUTORES[k];
            String musica = AUTORES[(k + 3) % AUTORES.length];
            var grupo = new Agrupacion(nombres[i], Modalidad.values()[i % 4], letra, musica, TIPOS[k], e);
            grupo.setCategoria(Categoria.values()[(i / 4) % 3]);
            grupo.setLocalidad(LUGARES[k]);
            grupo.setPena(PENAS[(i * 5 + e.getAnio()) % PENAS.length]);
            String pieza = switch (grupo.getModalidad()) {
                case CORO -> "Tango · El reloj del muelle";
                case CUARTETO -> "Parodia · ¿Quién tiene la llave?";
                case CHIRIGOTA -> "Pasodoble · Una silla en la acera";
                case COMPARSA -> "Pasodoble · Las manos de mi barrio";
            };
            grupo.setRepertorio("Presentación · " + nombres[i] + "\n" + pieza
                    + "\nCuplé · A la vuelta de " + LUGARES[k] + "\nPopurrí · " + TIPOS[k]);
            grupo.setPublicarComponentes(i % 5 != 3);
            if (e.getEstado() == EstadoEdicion.CERRADA) {
                grupo.setPremio(i < 12 ? "Primer premio" : "Segundo premio");
            }
            boolean escribanos = "Los Escribanos".equals(nombres[i]);
            if (escribanos) {
                grupo.setRepresentante("agrupacion");
                grupo.setAutorLetra("Inés Alba");
                grupo.setRepertorio("Presentación · El cuaderno de la bahía\n\nEn cada hoja guardamos una esquina del barrio.");
            }
            if ("Los que llegan tarde".equals(nombres[i])) grupo.setPublicarComponentes(false);
            grupos.save(grupo);
            componentes.save(new Componente(escribanos ? "Juan Pérez" : letra, "Dirección", grupo));
            componentes.save(new Componente(escribanos ? "María López" : musica, "Tenor", grupo));
            if (!escribanos) {
                componentes.save(new Componente(AUTORES[(k + 6) % AUTORES.length], "Guitarra", grupo));
            }
            lista.add(grupo);
        }
        return lista;
    }

    private void programar(Edicion edicion, List<Agrupacion> participantes, List<Usuario> tribunal,
                           Fase fase, int total, int numeroSesiones, int diaDelAnio) {
        String etapa = switch (fase) {
            case PRELIMINAR -> "Preliminares";
            case CUARTOS -> "Cuartos de Final";
            case SEMIFINAL -> "Semifinales";
            case FINAL -> "Gran Final";
        };
        int indice = 0;
        for (int n = 0; n < numeroSesiones; n++) {
            String nombre = numeroSesiones == 1 ? etapa : etapa + " · Sesión " + (n + 1);
            LocalDate fecha = LocalDate.ofYearDay(edicion.getAnio(), diaDelAnio + n);
            Sesion sesion = new Sesion(nombre, fase, fecha, edicion);
            sesion.setHora(LocalTime.of(20, n % 2 == 0 ? 0 : 30));
            sesion.setPublicada(true);
            sesiones.save(sesion);
            int cantidad = total / numeroSesiones + (n < total % numeroSesiones ? 1 : 0);
            for (int orden = 1; orden <= cantidad; orden++, indice++) {
                int grupo = (indice * (total == 20 ? 7 : 5)) % total;
                Actuacion a = actuaciones.save(new Actuacion(orden, sesion, participantes.get(grupo)));
                // Notas estables en cada instalación, con variación por fase, grupo y vocal.
                int faseN = fase.ordinal();
                double base = 89 + faseN - (grupo / 12) * 7
                        + ((grupo * 7 + faseN * 3 + edicion.getAnio()) % 13) * .50;
                int vocales = indice % 3 == 1 ? 2 : 3;
                for (int v = 0; v < vocales; v++) {
                    double puntos = Math.round((base + (v - 1) * 0.75) * 100.0) / 100.0;
                    votos.save(new Puntuacion(puntos, COMENTARIOS[(indice + v) % COMENTARIOS.length], a, tribunal.get(v)));
                }
            }
        }
    }

    private static final String[] CONCURSO = {
        "El atlas de la sal", "Los del último ferry", "La voz del muelle", "Cuatro en el alambre",
        "Las mareas nuevas", "Con la mochila a cuestas", "El recreo de las olas", "Aquí falta uno",
        "La pandilla del faro", "Los de la merienda", "Caracolas de papel", "Cuatro de guardia",
        "Los Escribanos", "Los que llegan tarde", "La marea", "El ascensor del Falla",
        "El taller del viento", "Los del examen sorpresa", "Al compás del patio", "Una de romanos",
        "Los grumetes", "Las del bocadillo", "La orilla de colores", "Se ha perdido el mapa",
        "La ciudad de los puentes", "Vengo a por el pan", "Faroles del sur", "La esquina del pregón"
    };
    private static final String[] ARCHIVO = {
        "Aires de la Caleta", "Los del tranvía", "La brújula", "Cuatro sin mapa",
        "La sal de enero", "De vuelta al muelle", "La plaza canta", "El último faro",
        "Las cometas del puerto", "Los recreos largos", "La caja de música", "Un patio para cuatro",
        "El mapa de los sueños", "Los del toldo verde", "Coplas del mercado", "Ni tú ni yo",
        "Plaza de las flores", "Los que madrugan", "La ronda de febrero", "Sin billete",
        "La isla de cartón", "Las mascotas del cole", "Voces de algodón", "El reloj de los duendes"
    };
    private static final String[] CONVOCATORIA = {
        "Las tejedoras", "Hay que ver la cola", "La casa del levante", "Cuatro bajo un paraguas",
        "Los aprendices de luna", "Las del primer banco", "La bahía en bicicleta", "Calle de ida y vuelta",
        "Los barcos de papel", "El ratón con gafas", "La luna del patio", "El misterio de la tiza"
    };
    private static final String[] LUGARES = {
        "Cádiz", "San Fernando", "Chiclana de la Frontera", "Puerto Real", "El Puerto de Santa María",
        "Sanlúcar de Barrameda", "Rota", "Jerez de la Frontera", "Barbate", "Conil de la Frontera", "Chipiona"
    };
    private static final String[] PENAS = {
        "Peña El Malecón", "Peña La Viña", "Peña Las Redes", "Peña El Candil", "Peña La Batea",
        "Peña Los Balcones", "Peña El Pasacalles", "Peña El Compás", "Peña La Escalera"
    };
    private static final String[] AUTORES = {
        "Lucía Mar", "Álex del Río", "Alba Cruz", "Julio Real", "Inés Alba", "Pablo Sol",
        "Clara León", "Mateo Vega", "Alicia Prado", "Luis Costa", "Nora Cano"
    };
    private static final String[] TIPOS = {
        "Relojeros", "Viajeros del tiempo", "Pintores de fachadas", "Fareros", "Marineros de papel",
        "Músicos ambulantes", "Guardianes del puerto", "Carteros", "Gente del mercado", "Exploradores", "Pregoneras"
    };
    private static final String[] COMENTARIOS = {
        "Buena afinación.", "Gran puesta en escena.", "Buen trabajo coral.", "Destaca el ritmo del repertorio."
    };
}
