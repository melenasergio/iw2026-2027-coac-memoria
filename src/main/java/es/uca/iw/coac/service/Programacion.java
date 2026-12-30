package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.stereotype.Component;
import static es.uca.iw.coac.service.Reglas.*;

// Reservar primero la edición evita que dos operaciones de cierre, sorteo o voto se crucen.
@Component
class Programacion {
    private final EdicionRepository ediciones;
    private final SesionRepository sesiones;

    Programacion(EdicionRepository ediciones, SesionRepository sesiones) {
        this.ediciones = ediciones;
        this.sesiones = sesiones;
    }

    Edicion bloquear(Long id) {
        exigir(id != null, "Selecciona una edición válida.");
        Edicion e = ediciones.bloquear(id).orElseThrow(Reglas::ausente);
        exigir(e.getEstado() != EstadoEdicion.CERRADA, "La edición está cerrada.");
        return e;
    }

    Sesion editable(Long id) {
        exigir(id != null, "Selecciona una sesión.");
        bloquear(sesiones.edicionDe(id));
        Sesion s = sesiones.findById(id).orElseThrow(Reglas::ausente);
        exigir(!s.isPublicada(), "La sesión ya tiene resultados públicos.");
        return s;
    }
}
