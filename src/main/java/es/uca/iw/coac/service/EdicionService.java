package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import static es.uca.iw.coac.service.Reglas.*;

@Service
@Transactional(readOnly = true)
public class EdicionService {
    private final EdicionRepository ediciones;
    private final SesionRepository sesiones;
    private final AgrupacionRepository grupos;
    private final ActuacionRepository actuaciones;

    public EdicionService(EdicionRepository ediciones, SesionRepository sesiones,
                          AgrupacionRepository grupos, ActuacionRepository actuaciones) {
        this.ediciones = ediciones;
        this.sesiones = sesiones;
        this.grupos = grupos;
        this.actuaciones = actuaciones;
    }

    public List<Edicion> listar() {
        return ediciones.findAllByOrderByAnioDesc();
    }

    public List<Edicion> enPlazo() {
        return listar().stream().filter(Reglas::admiteInscripciones).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Edicion guardar(Long id, Integer anio, String titulo, LocalDate inicio, LocalDate fin,
                           EstadoEdicion estado, String bases) {
        exigir(anio != null && anio >= 1800 && anio <= 2200, "Indica un año entre 1800 y 2200.");
        exigir(inicio != null && fin != null && !fin.isBefore(inicio), "Revisa las fechas de inscripción.");
        exigir(estado != null, "Selecciona un estado.");
        Edicion e = id == null ? new Edicion() : editable(id);
        exigir(ediciones.findByAnio(anio).map(otra -> otra.getId().equals(id)).orElse(true),
                "El año ya pertenece a otra edición.");
        if (id != null && e.getEstado() == EstadoEdicion.EN_CURSO) {
            exigir(estado != EstadoEdicion.ABIERTA, "Una edición en curso no puede volver a abrir inscripciones.");
        }
        if (estado == EstadoEdicion.CERRADA) {
            exigir(id != null, "Crea la edición antes de cerrarla.");
            for (Sesion s : sesiones.findByEdicionIdOrderByFechaAscHoraAscIdAsc(id)) {
                exigir(s.isPublicada() || !actuaciones.existsBySesionId(s.getId()),
                        "Antes de cerrar, publica los resultados de todas las sesiones con actuaciones.");
            }
        }
        e.setAnio(anio);
        e.setNombre(nombre(titulo));
        e.setFechaInicioInscripcion(inicio);
        e.setFechaFinInscripcion(fin);
        e.setEstado(estado);
        e.setBases(texto(bases, 2000));
        return ediciones.save(e);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(Long id) {
        Edicion e = editable(id);
        exigir(!grupos.existsByEdicionId(id) && !sesiones.existsByEdicionId(id),
                "La edición tiene agrupaciones o sesiones.");
        ediciones.delete(e);
    }

    private Edicion editable(Long id) {
        Edicion e = ediciones.bloquear(id).orElseThrow(Reglas::ausente);
        exigir(e.getEstado() != EstadoEdicion.CERRADA, "El archivo histórico es de solo lectura.");
        return e;
    }
}
