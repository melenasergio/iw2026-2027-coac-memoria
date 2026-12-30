package es.uca.iw.coac;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.service.AgrupacionService.Solicitud;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CoacMemoriaApplicationTests {
    @Autowired EdicionService ediciones;
    @Autowired AgrupacionService grupos;
    @Autowired ConsultaService consulta;
    @Autowired SesionService sesiones;
    @Autowired ActuacionService actuaciones;
    @Autowired PuntuacionService jurado;
    @Autowired UsuarioService cuentas;
    @Autowired EdicionRepository edicionRepo;
    @Autowired AgrupacionRepository grupoRepo;
    @Autowired ActuacionRepository actuacionRepo;
    @Autowired SesionRepository sesionRepo;
    @Autowired PuntuacionRepository votoRepo;
    @Autowired UsuarioRepository usuarioRepo;
    @Autowired EntityManager em;

    private Edicion edicion(int anio) { return edicionRepo.findByAnio(anio).orElseThrow(); }

    private List<Sesion> programa() {
        return sesionRepo.findByEdicionIdOrderByFechaAscHoraAscIdAsc(edicion(2027).getId());
    }

    private List<Actuacion> turnos() {
        return actuacionRepo.findBySesionIdOrderByOrdenAsc(programa().getLast().getId());
    }

    private Solicitud solicitud(Long id, int anio, String nombre, boolean publicar) {
        return new Solicitud(id, edicion(anio).getId(), nombre, Modalidad.CORO, "Luz", "Paz", "Mar",
                "Presentación", "Ana | Voz\nRaúl | Caja", publicar, "Premio falso", "otro",
                Categoria.JUVENILES, "Puerto Real", "Peña del Río");
    }

    private void como(String login, Rol rol) {
        var token = new UsernamePasswordAuthenticationToken(login, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
        SecurityContextHolder.getContext().setAuthentication(token);
    }

    @Test
    void archivoPaginadoFiltraPorAutorPremioAnioYModalidad() {
        var primera = consulta.archivo(null, null, null, "", "", 0);
        var segunda = consulta.archivo(2026, null, null, "", "", 1);
        assertEquals(6, primera.getNumberOfElements());
        assertEquals(6, segunda.getNumberOfElements());
        assertEquals(4, segunda.getTotalPages());
        assertTrue(Collections.disjoint(primera.getContent(), segunda.getContent()));
        assertEquals(1, consulta.archivo(2026, Categoria.ADULTOS, Modalidad.COMPARSA, "alba", "primer", 0).getTotalElements());
        assertTrue(consulta.archivo(2027, null, null, "", "", 0).isEmpty());
    }

    @Test
    void laFichaRespetaElPermisoDePublicacion() {
        var datos = consulta.inscritos(edicion(2027).getId());
        var primera = datos.stream().filter(a -> a.nombre().equals("Los Escribanos")).findFirst().orElseThrow();
        var privada = datos.stream().filter(a -> a.nombre().contains("tarde")).findFirst().orElseThrow();
        assertEquals(2, consulta.ficha(primera.id()).componentes().size());
        assertTrue(consulta.ficha(privada.id()).componentes().isEmpty());
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    void representanteGestionaSoloSuInscripcionSinAutoconcedersePremios() {
        Agrupacion a = grupos.guardar(solicitud(null, 2028, "Las campanas", false));
        em.flush();
        em.clear();
        assertEquals(2, grupos.listar().size());
        assertEquals("agrupacion", a.getRepresentante());
        assertNull(a.getPremio());
        assertTrue(consulta.ficha(a.getId()).componentes().isEmpty());
        grupos.guardar(solicitud(a.getId(), 2028, "Las campanas", true));
        em.flush();
        em.clear();
        assertEquals(2, consulta.ficha(a.getId()).componentes().size());
        grupos.eliminar(a.getId());
        em.flush();
        assertFalse(grupoRepo.existsById(a.getId()));
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    void bloqueaInscripcionDuplicada() {
        grupos.guardar(solicitud(null, 2028, "Voces", false));
        assertThrows(IllegalArgumentException.class, () -> grupos.guardar(solicitud(null, 2028, "Dúo", false)));
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    void bloqueaInscripcionFueraDePlazo() {
        edicion(2028).setFechaFinInscripcion(LocalDate.now().minusDays(2));
        assertThrows(IllegalArgumentException.class, () -> grupos.guardar(solicitud(null, 2028, "Voces", false)));
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    void noPuedeModificarInscripcionAjena() {
        var ajena = grupoRepo.save(new Agrupacion("Ajena", Modalidad.CORO, "", "", "", edicion(2028)));
        assertThrows(IllegalArgumentException.class, () -> grupos.guardar(solicitud(ajena.getId(), 2028, "Otra", true)));
        assertThrows(IllegalArgumentException.class, () -> grupos.eliminar(ajena.getId()));
        assertThrows(IllegalArgumentException.class, () -> grupos.integrantes(ajena.getId()));
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    void losServiciosRechazanRolesAjenos() {
        assertThrows(AccessDeniedException.class, () -> ediciones.eliminar(edicion(2028).getId()));
        assertThrows(AccessDeniedException.class, () -> jurado.puntuar(1L, 70d, ""));
        assertThrows(AccessDeniedException.class, cuentas::listar);
        assertThrows(AccessDeniedException.class, sesiones::listar);
        assertThrows(AccessDeniedException.class, () -> actuaciones.pendientes(null));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void rechazaAnioRepetidoYPlazoInverso() {
        LocalDate hoy = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () ->
                ediciones.guardar(null, 2027, "Duplicada", hoy, hoy, EstadoEdicion.ABIERTA, ""));
        assertThrows(IllegalArgumentException.class, () ->
                ediciones.guardar(null, 2030, "Inversa", hoy, hoy.minusDays(1), EstadoEdicion.ABIERTA, ""));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void unaEdicionCerradaNoSeReabreNiSeBorra() {
        Long id = edicion(2026).getId();
        assertThrows(IllegalArgumentException.class, () -> ediciones.eliminar(id));
        assertThrows(IllegalArgumentException.class, () -> ediciones.guardar(id, 2026, "Cambio", LocalDate.now(),
                LocalDate.now(), EstadoEdicion.ABIERTA, ""));
        assertThrows(IllegalArgumentException.class, () -> sesiones.guardar(null, id, "Extra", Fase.FINAL, LocalDate.now(), LocalTime.NOON));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void noSeCierraConVotosSinPublicar() {
        Edicion e = edicion(2027);
        assertThrows(IllegalArgumentException.class, () -> ediciones.guardar(e.getId(), 2027, "Cierre",
                e.getFechaInicioInscripcion(), e.getFechaFinInscripcion(), EstadoEdicion.CERRADA, ""));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void sorteoSinRepeticionesYConOrdenConsecutivo() {
        var id = consulta.calendario(edicion(2028).getId()).getFirst().sesion().getId();
        actuaciones.sortear(id);
        var lista = actuacionRepo.findBySesionIdOrderByOrdenAsc(id);
        assertEquals(java.util.stream.IntStream.rangeClosed(1,12).boxed().toList(), lista.stream().map(Actuacion::getOrden).toList());
        assertEquals(12L, lista.stream().map(a -> a.getAgrupacion().getId()).distinct().count());
        assertThrows(IllegalArgumentException.class, () -> actuaciones.sortear(id));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void programacionValidaEdicionGrupoYOrden() {
        Long s = sesiones.guardar(null, edicion(2027).getId(), "Extra", Fase.FINAL,
                LocalDate.of(2027, 2, 15), LocalTime.NOON).getId();
        var inscritos = consulta.inscritos(edicion(2027).getId());
        Long grupo = inscritos.getFirst().id();
        Long antiguo = consulta.inscritos(edicion(2026).getId()).getFirst().id();
        actuaciones.programar(s, grupo, 1);
        assertThrows(IllegalArgumentException.class, () -> actuaciones.programar(s, antiguo, 2));
        assertThrows(IllegalArgumentException.class, () -> actuaciones.programar(s, grupo, 2));
        assertThrows(IllegalArgumentException.class, () -> actuaciones.programar(s, inscritos.getLast().id(), 1));
        assertThrows(IllegalArgumentException.class, () -> actuaciones.programar(s, inscritos.getLast().id(), 0));
    }

    @Test @WithMockUser(username = "jurado", roles = "JURADO")
    void validarRangoDePuntos() {
        Long id = turnos().getFirst().getId();
        for (double p : new double[]{-1d, 100.1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> jurado.puntuar(id, p, ""));
        }
    }

    @Test @WithMockUser(username = "jurado", roles = "JURADO")
    void cambiarYRetirarVotoSinDuplicados() {
        Long id = turnos().getFirst().getId();
        long cantidad = votoRepo.count();
        jurado.puntuar(id, 0d, "");
        jurado.puntuar(id, 100d, "Revisión");
        assertEquals(cantidad, votoRepo.count());
        assertEquals(100d, jurado.miVoto(id).orElseThrow().puntos());
        jurado.retirar(id);
        assertTrue(jurado.miVoto(id).isEmpty());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void noSePublicaSiFaltanPuntuaciones() {
        assertThrows(IllegalArgumentException.class, () -> sesiones.publicar(programa().getLast().getId()));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void dosVocalesPublicacionMediaYBloqueo() {
        var turnos = turnos();
        Long id = turnos.getFirst().getId();
        Long edicion = edicion(2027).getId();
        String clave = UUID.randomUUID().toString();
        cuentas.crear("vocal2", "Vocal de prueba", Rol.JURADO, clave);
        assertNotEquals(clave, usuarioRepo.findByUsername("vocal2").orElseThrow().getPasswordHash());
        como("vocal2", Rol.JURADO);
        assertTrue(jurado.miVoto(id).isEmpty());
        turnos.forEach(t -> jurado.puntuar(t.getId(), 87.5, "Comentario privado"));
        assertNull(consulta.calendario(edicion).getLast().turnos().getFirst().media());
        como("admin", Rol.ADMIN);
        sesiones.publicar(programa().getLast().getId());
        em.flush();
        em.clear();
        assertEquals(15, consulta.clasificacion(edicion, Fase.FINAL, null, null).size());
        var publicado = consulta.clasificacion(edicion, Fase.FINAL, Categoria.ADULTOS, Modalidad.COMPARSA).stream()
                .filter(r -> r.nombre().equals("Los Escribanos")).findFirst().orElseThrow();
        assertEquals(2, publicado.jurados());
        assertEquals(90d, publicado.media());
        assertEquals(90d, consulta.calendario(edicion).getLast().turnos().getFirst().media());
        como("jurado", Rol.JURADO);
        assertThrows(IllegalArgumentException.class, () -> jurado.puntuar(id, 50d, ""));
        assertThrows(IllegalArgumentException.class, () -> jurado.retirar(id));
    }

    @Test
    void unaPaginaCompletaDelArchivoUsaDosConsultas() {
        var estadisticas = em.getEntityManagerFactory().unwrap(org.hibernate.SessionFactory.class).getStatistics();
        boolean anterior = estadisticas.isStatisticsEnabled();
        try {
            em.clear();
            estadisticas.setStatisticsEnabled(true);
            estadisticas.clear();
            var pagina = consulta.archivo(null, null, null, "", "", 0);
            assertEquals(24, pagina.getTotalElements());
            assertEquals(2L, estadisticas.getPrepareStatementCount());
        } finally {
            estadisticas.setStatisticsEnabled(anterior);
        }
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void errorEnComponenteRevierteElCambioDeNombre() {
        var alta = grupos.guardar(solicitud(null, 2028, "Nombre previo", false));
        try {
            var invalida = new Solicitud(alta.getId(), alta.getEdicion().getId(), "Nombre nuevo",
                    Modalidad.CORO, "", "", "", "", "Sin separador", false, "", "", Categoria.JUVENILES, "", "");
            assertThrows(IllegalArgumentException.class, () -> grupos.guardar(invalida));
            assertEquals("Nombre previo", consulta.ficha(alta.getId()).grupo().nombre());
            assertEquals(2, grupos.integrantes(alta.getId()).size());
        } finally {
            grupos.eliminar(alta.getId());
        }
    }

    @Test
    void hayResultadosDeLasCuatroFasesYDeCadaCombinacion() {
        var ed = edicion(2027).getId();
        assertEquals(28, consulta.inscritos(ed).size());
        var totales = Map.of(Fase.PRELIMINAR, 28, Fase.CUARTOS, 24, Fase.SEMIFINAL, 18, Fase.FINAL, 12);
        for (var fase : Fase.values()) {
            var filas = consulta.clasificacion(ed, fase, null, null);
            assertEquals(totales.get(fase), filas.size());
            double anterior = 100;
            for (var fila : filas) {
                assertTrue(fila.media() <= anterior);
                assertTrue(fila.jurados() >= 2 && fila.jurados() <= 3);
                anterior = fila.media();
            }
            for (Categoria categoria : Categoria.values()) {
                for (Modalidad modalidad : Modalidad.values()) {
                    var filtrado = consulta.clasificacion(ed, fase, categoria, modalidad);
                    assertFalse(filtrado.isEmpty());
                    assertEquals(1, filtrado.getFirst().puesto());
                    assertTrue(filtrado.stream().allMatch(r -> r.categoria() == categoria && r.modalidad() == modalidad));
                }
            }
        }
    }

    @Test
    void clasificacionAislaEdicionesYNoFiltraVotosPrivados() {
        assertTrue(consulta.clasificacion(edicion(2028).getId(), Fase.PRELIMINAR, null, null).isEmpty());
        assertEquals(24, consulta.clasificacion(edicion(2026).getId(), Fase.PRELIMINAR, null, null).size());
        assertTrue(consulta.clasificacion(edicion(2027).getId(), Fase.FINAL, null, null).stream()
                .noneMatch(f -> f.nombre().equals("Los Escribanos")));
        assertTrue(consulta.clasificacion(edicion(2027).getId(), Fase.PRELIMINAR, null, null).stream()
                .anyMatch(f -> f.nombre().equals("Los Escribanos")));
    }

    @Test
    void calendarioConservaHoraTurnoYDatosDeInscripcion() {
        var primera = consulta.calendario(edicion(2027).getId()).getFirst();
        assertEquals(LocalTime.of(20, 0), primera.sesion().getHora());
        assertEquals(7, primera.turnos().size());
        var juvenil = primera.turnos().get(1);
        assertEquals(2, juvenil.orden());
        assertEquals(Categoria.JUVENILES, juvenil.categoria());
        assertEquals(Modalidad.CHIRIGOTA, juvenil.modalidad());
        assertFalse(juvenil.localidad().isBlank());
        assertFalse(juvenil.pena().isBlank());
    }

    @Test @WithMockUser(username = "agrupacion", roles = "AGRUPACION")
    void fichaDeAltaMuestraCategoriaLocalidadYPena() {
        var grupo = grupos.guardar(solicitud(null, 2028, "Las campanas", false));
        em.flush();
        em.clear();
        var ficha = consulta.ficha(grupo.getId()).grupo();
        assertEquals(Categoria.JUVENILES, ficha.categoria());
        assertEquals("Puerto Real", ficha.localidad());
        assertEquals("Peña del Río", ficha.pena());
    }

    @Test @WithMockUser(username = "jurado", roles = "JURADO")
    void laDemoDistingueElArchivoElConcursoYElSorteo() {
        assertEquals(64, grupoRepo.count());
        assertEquals(22, sesionRepo.count());
        assertEquals(157, actuacionRepo.count());
        assertEquals(412, votoRepo.count());
        assertEquals(3, jurado.actuaciones(false).size());
        assertEquals(85, jurado.actuaciones(true).size());
        assertTrue(jurado.actuaciones(false).stream().allMatch(a ->
                a.getSesion().getFase() == Fase.FINAL && !a.getSesion().isPublicada()));
        como("admin", Rol.ADMIN);
        var vacia = consulta.calendario(edicion(2028).getId()).getFirst().sesion();
        assertTrue(actuaciones.pendientes(vacia.getId()).isEmpty());
        actuaciones.sortear(vacia.getId());
        assertEquals(12, actuaciones.pendientes(vacia.getId()).size());
        como("jurado", Rol.JURADO);
        assertEquals(3, jurado.actuaciones(false).size());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void unaSegundaActuacionSoloEntraEnLaMediaCuandoSePublica() {
        var ed = edicion(2027).getId();
        var resultado = consulta.clasificacion(ed, Fase.FINAL, Categoria.ADULTOS, Modalidad.COMPARSA).getFirst();
        assertEquals(3, resultado.jurados());
        var sesion = sesiones.guardar(null, ed, "Prueba de media", Fase.FINAL,
                LocalDate.of(2027, 2, 15), LocalTime.of(21, 0));
        var nueva = actuaciones.programar(sesion.getId(), resultado.grupo(), 1);
        como("jurado", Rol.JURADO);
        jurado.puntuar(nueva.getId(), 75d, "Voto adicional");
        assertEquals(resultado, consulta.clasificacion(ed, Fase.FINAL, Categoria.ADULTOS, Modalidad.COMPARSA).getFirst());
        como("admin", Rol.ADMIN);
        sesiones.publicar(sesion.getId());
        var finalistas = consulta.clasificacion(ed, Fase.FINAL, Categoria.ADULTOS, Modalidad.COMPARSA);
        assertEquals(1, finalistas.size());
        assertEquals(3, finalistas.getFirst().jurados());
        assertEquals(Math.round((resultado.media() * 3 + 75) * 25) / 100.0, finalistas.getFirst().media());
    }
}
