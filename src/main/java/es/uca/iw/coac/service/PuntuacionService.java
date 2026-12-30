package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static es.uca.iw.coac.service.Reglas.*;

@Service
@PreAuthorize("hasRole('JURADO')")
@Transactional(readOnly = true)
public class PuntuacionService {
    public record Voto(Double puntos, String comentario) {}
    private final Programacion programa;
    private final PuntuacionRepository votos;
    private final UsuarioRepository usuarios;
    private final ActuacionRepository actuaciones;

    public PuntuacionService(Programacion programa, PuntuacionRepository votos,
                            UsuarioRepository usuarios, ActuacionRepository actuaciones) {
        this.programa = programa;
        this.votos = votos;
        this.usuarios = usuarios;
        this.actuaciones = actuaciones;
    }

    public List<Actuacion> actuaciones(boolean incluirPublicadas) {
        return actuaciones.programa(null, EstadoEdicion.EN_CURSO, incluirPublicadas);
    }

    public Optional<Voto> miVoto(Long id) {
        return votos.findByActuacionIdAndJuradoUsername(id, usuario())
                .map(p -> new Voto(p.getPuntos(), p.getComentario()));
    }

    @Transactional
    public void puntuar(Long id, Double puntos, String comentario) {
        exigir(puntos != null && Double.isFinite(puntos) && puntos >= 0 && puntos <= 100,
                "La puntuación debe estar entre 0 y 100.");
        Actuacion a = editable(id);
        Usuario vocal = usuarios.findByUsername(usuario()).filter(u -> u.getRol() == Rol.JURADO)
                .orElseThrow(Reglas::ausente);
        Puntuacion voto = votos.findByActuacionIdAndJuradoUsername(id, usuario()).orElseGet(Puntuacion::new);
        voto.setActuacion(a);
        voto.setJurado(vocal);
        voto.setPuntos(puntos);
        voto.setComentario(texto(comentario, 500));
        votos.save(voto);
    }

    @Transactional
    public void retirar(Long id) {
        editable(id);
        votos.delete(votos.findByActuacionIdAndJuradoUsername(id, usuario()).orElseThrow(Reglas::ausente));
    }

    private Actuacion editable(Long id) {
        exigir(id != null, "Elige la actuación.");
        Sesion s = programa.editable(actuaciones.sesionDe(id));
        exigir(s.getEdicion().getEstado() == EstadoEdicion.EN_CURSO, "La edición debe estar en curso.");
        return actuaciones.findById(id).orElseThrow(Reglas::ausente);
    }
}
