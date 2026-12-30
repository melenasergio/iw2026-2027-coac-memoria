package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ConsultaService {
    public record Resumen(Long id, Integer anio, String nombre, Modalidad modalidad,
                          String letra, String musica, String premio, Categoria categoria,
                          String localidad, String pena) {}
    public record Ficha(Resumen grupo, String tipo, String repertorio, List<String> componentes) {}
    public record Turno(int orden, String nombre, Double media, Categoria categoria, Modalidad modalidad,
                        String localidad, String pena) {}
    public record Posicion(int puesto, Long grupo, String nombre, Categoria categoria, Modalidad modalidad,
                           long jurados, double media) {}
    public record Programa(Sesion sesion, List<Turno> turnos) {}

    private final AgrupacionRepository grupos;
    private final ComponenteRepository componentes;
    private final SesionRepository sesiones;
    private final ActuacionRepository actuaciones;
    private final PuntuacionRepository votos;

    public ConsultaService(AgrupacionRepository grupos, ComponenteRepository componentes,
                           SesionRepository sesiones, ActuacionRepository actuaciones, PuntuacionRepository votos) {
        this.grupos = grupos;
        this.componentes = componentes;
        this.sesiones = sesiones;
        this.actuaciones = actuaciones;
        this.votos = votos;
    }

    public Page<Resumen> archivo(Integer anio, Categoria categoria, Modalidad modalidad, String texto, String premio, int pagina) {
        return grupos.buscar(EstadoEdicion.CERRADA, anio, categoria, modalidad, Reglas.texto(texto, 120),
                Reglas.texto(premio, 120), PageRequest.of(pagina, 6)).map(this::resumen);
    }

    public List<Resumen> inscritos(Long edicion) {
        return grupos.findByEdicionIdOrderByNombre(edicion).stream().map(this::resumen).toList();
    }

    public Ficha ficha(Long id) {
        Agrupacion a = grupos.findById(id).orElseThrow(Reglas::ausente);
        List<String> nombres = a.isPublicarComponentes()
                ? componentes.findByAgrupacionOrderByIdAsc(a).stream()
                    .map(c -> c.getNombre() + " · " + c.getRol()).toList()
                : List.of();
        return new Ficha(resumen(a), a.getTipo(), a.getRepertorio(), nombres);
    }

    public List<Posicion> clasificacion(Long edicion, Fase fase, Categoria categoria, Modalidad modalidad) {
        if (edicion == null || fase == null) return List.of();
        List<Posicion> tabla = new ArrayList<>();
        long anterior = -1;
        int puesto = 0;
        for (var r : votos.clasificacion(edicion, fase, categoria, modalidad)) {
            long centesimas = Math.round(r.getMedia() * 100);
            if (centesimas != anterior) puesto = tabla.size() + 1;
            anterior = centesimas;
            tabla.add(new Posicion(puesto, r.getGrupoId(), r.getNombre(), r.getCategoria(),
                    r.getModalidad(), r.getJurados(), centesimas / 100.0));
        }
        return tabla;
    }

    public List<Programa> calendario(Long edicion) {
        Map<Long, Double> medias = votos.mediasPublicadas(edicion).stream()
                .collect(Collectors.toMap(PuntuacionRepository.Media::getActuacionId,
                        PuntuacionRepository.Media::getPuntos));
        Map<Long, List<Turno>> turnos = new HashMap<>();
        for (Actuacion a : actuaciones.findBySesionEdicionIdOrderBySesionIdAscOrdenAsc(edicion)) {
            Agrupacion g = a.getAgrupacion();
            turnos.computeIfAbsent(a.getSesion().getId(), k -> new ArrayList<>())
                    .add(new Turno(a.getOrden(), g.getNombre(), medias.get(a.getId()), g.getCategoria(),
                            g.getModalidad(), g.getLocalidad(), g.getPena()));
        }
        return sesiones.findByEdicionIdOrderByFechaAscHoraAscIdAsc(edicion).stream()
                .map(s -> new Programa(s, turnos.getOrDefault(s.getId(), List.of()))).toList();
    }

    private Resumen resumen(Agrupacion a) {
        return new Resumen(a.getId(), a.getEdicion().getAnio(), a.getNombre(), a.getModalidad(),
                a.getAutorLetra(), a.getAutorMusica(),
                a.getEdicion().getEstado() == EstadoEdicion.CERRADA ? a.getPremio() : null, a.getCategoria(),
                a.getLocalidad(), a.getPena());
    }
}
