package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static es.uca.iw.coac.service.Reglas.*;

@Service
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class SesionService {
    private final Programacion programa;
    private final SesionRepository sesiones;
    private final ActuacionRepository actuaciones;
    private final PuntuacionRepository votos;

    public SesionService(Programacion programa, SesionRepository sesiones,
                         ActuacionRepository actuaciones, PuntuacionRepository votos) {
        this.programa = programa;
        this.sesiones = sesiones;
        this.actuaciones = actuaciones;
        this.votos = votos;
    }

    public List<Sesion> listar() {
        return sesiones.findAllByOrderByFechaAscHoraAscIdAsc();
    }

    @Transactional
    public Sesion guardar(Long id, Long edicion, String titulo, Fase fase, LocalDate fecha, LocalTime hora) {
        exigir(fase != null && fecha != null && hora != null, "Selecciona fase, fecha y hora.");
        Edicion e = programa.bloquear(edicion);
        Sesion s = id == null ? new Sesion() : sesiones.findById(id).orElseThrow(Reglas::ausente);
        if (id != null) {
            exigir(s.getEdicion().getId().equals(edicion), "La edición no se puede cambiar.");
            exigir(!s.isPublicada() && !votos.existsByActuacionSesionId(id), "La sesión ya tiene puntuaciones.");
        }
        s.setNombre(nombre(titulo));
        s.setEdicion(e);
        s.setFase(fase);
        s.setFecha(fecha);
        s.setHora(hora.withSecond(0).withNano(0));
        return sesiones.save(s);
    }

    @Transactional
    public void publicar(Long id) {
        Sesion s = programa.editable(id);
        exigir(s.getEdicion().getEstado() == EstadoEdicion.EN_CURSO, "La edición debe estar en curso.");
        long total = actuaciones.countBySesionId(id);
        exigir(total > 0 && total == votos.actuacionesPuntuadas(id),
                "Cada actuación necesita al menos una puntuación.");
        s.setPublicada(true);
    }

    @Transactional
    public void eliminar(Long id) {
        Sesion s = programa.editable(id);
        exigir(!actuaciones.existsBySesionId(id), "La sesión tiene actuaciones.");
        sesiones.delete(s);
    }
}
