package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static es.uca.iw.coac.service.Reglas.*;

@Service
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class ActuacionService {
    private final Programacion programa;
    private final ActuacionRepository actuaciones;
    private final AgrupacionRepository grupos;
    private final PuntuacionRepository votos;

    public ActuacionService(Programacion programa, ActuacionRepository actuaciones,
                            AgrupacionRepository grupos, PuntuacionRepository votos) {
        this.programa = programa;
        this.actuaciones = actuaciones;
        this.grupos = grupos;
        this.votos = votos;
    }

    public List<Actuacion> pendientes(Long sesion) {
        return actuaciones.programa(sesion, null, false);
    }

    @Transactional
    public Actuacion programar(Long sesion, Long grupo, Integer orden) {
        Sesion s = modificable(sesion);
        exigir(orden != null && orden > 0, "El orden debe ser un entero positivo.");
        exigir(grupo != null, "Selecciona una agrupación.");
        Agrupacion a = grupos.findById(grupo).orElseThrow(Reglas::ausente);
        exigir(a.getEdicion().getId().equals(s.getEdicion().getId()), "La agrupación pertenece a otra edición.");
        exigir(!actuaciones.existsBySesionIdAndOrden(sesion, orden), "Ese puesto ya está ocupado.");
        exigir(!actuaciones.existsBySesionIdAndAgrupacionId(sesion, grupo), "La agrupación ya está en esta sesión.");
        return actuaciones.save(new Actuacion(orden, s, a));
    }

    @Transactional
    public void sortear(Long sesion) {
        Sesion s = modificable(sesion);
        exigir(!actuaciones.existsBySesionId(sesion), "El sorteo necesita una sesión vacía.");
        List<Agrupacion> lista = new ArrayList<>(grupos.findByEdicionIdOrderByNombre(s.getEdicion().getId()));
        exigir(!lista.isEmpty(), "La edición no tiene inscripciones.");
        Collections.shuffle(lista);
        for (int i = 0; i < lista.size(); i++) actuaciones.save(new Actuacion(i + 1, s, lista.get(i)));
    }

    @Transactional
    public void eliminar(Long id) {
        modificable(actuaciones.sesionDe(id));
        actuaciones.deleteById(id);
    }

    private Sesion modificable(Long sesion) {
        Sesion s = programa.editable(sesion);
        exigir(!votos.existsByActuacionSesionId(sesion), "Ya hay puntuaciones. El orden está bloqueado.");
        return s;
    }
}
