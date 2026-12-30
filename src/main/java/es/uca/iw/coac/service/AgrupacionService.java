package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static es.uca.iw.coac.service.Reglas.*;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('ADMIN','AGRUPACION')")
public class AgrupacionService {
    public record Solicitud(Long id, Long edicion, String nombre, Modalidad modalidad,
                            String letra, String musica, String tipo, String repertorio,
                            String componentes, boolean publicar, String premio, String representante,
                            Categoria categoria, String localidad, String pena) {}

    private final AgrupacionRepository grupos;
    private final ComponenteRepository componentes;
    private final EdicionRepository ediciones;
    private final ActuacionRepository actuaciones;
    private final UsuarioRepository usuarios;

    public AgrupacionService(AgrupacionRepository grupos, ComponenteRepository componentes,
                            EdicionRepository ediciones, ActuacionRepository actuaciones, UsuarioRepository usuarios) {
        this.grupos = grupos;
        this.componentes = componentes;
        this.ediciones = ediciones;
        this.actuaciones = actuaciones;
        this.usuarios = usuarios;
    }

    public List<Agrupacion> listar() {
        return admin() ? grupos.findAllByOrderByEdicionAnioDescNombreAsc()
                       : grupos.findByRepresentanteOrderByEdicionAnioDesc(usuario());
    }

    public List<String> integrantes(Long id) {
        return componentes.findByAgrupacionOrderByIdAsc(propia(id)).stream()
                .map(c -> c.getNombre() + " | " + c.getRol()).toList();
    }

    @Transactional
    public Agrupacion guardar(Solicitud datos) {
        Edicion e = editable(datos.edicion());
        Agrupacion a = datos.id() == null ? new Agrupacion() : propia(datos.id());
        exigir(a.getId() == null || a.getEdicion().getId().equals(e.getId()), "No se puede cambiar de edición.");
        String nombre = nombre(datos.nombre());
        exigir(datos.categoria() != null, "Selecciona una categoría.");
        exigir(datos.modalidad() != null, "Selecciona una modalidad.");
        exigir(grupos.findByEdicionIdAndNombreIgnoreCase(e.getId(), nombre)
                .map(g -> g.getId().equals(a.getId())).orElse(true), "Ese nombre ya está inscrito.");
        String responsable = admin() ? texto(datos.representante(), 50) : usuario();
        if (!responsable.isEmpty()) {
            exigir(usuarios.findByUsername(responsable).filter(u -> u.getRol() == Rol.AGRUPACION).isPresent(),
                    "El representante debe ser una cuenta de agrupación.");
            exigir(grupos.findByEdicionIdAndRepresentante(e.getId(), responsable)
                    .map(g -> g.getId().equals(a.getId())).orElse(true),
                    "Ya hay una inscripción para este representante y edición. Selecciónala para editarla.");
        }
        if (a.getId() != null && actuaciones.existsByAgrupacionId(a.getId())) {
            exigir(a.getNombre().equals(nombre) && a.getModalidad() == datos.modalidad()
                            && a.getCategoria() == datos.categoria(),
                    "Una agrupación programada conserva su nombre, categoría y modalidad.");
        }
        a.setEdicion(e);
        a.setRepresentante(responsable.isEmpty() ? null : responsable);
        a.setNombre(nombre);
        a.setModalidad(datos.modalidad());
        a.setCategoria(datos.categoria());
        a.setLocalidad(texto(datos.localidad(), 120));
        a.setPena(texto(datos.pena(), 120));
        a.setAutorLetra(texto(datos.letra(), 120));
        a.setAutorMusica(texto(datos.musica(), 120));
        a.setTipo(texto(datos.tipo(), 120));
        a.setRepertorio(texto(datos.repertorio(), 4000));
        a.setPublicarComponentes(datos.publicar());
        if (admin()) a.setPremio(texto(datos.premio(), 120));
        List<Componente> nuevos = texto(datos.componentes(), 6000).lines().filter(l -> !l.isBlank()).map(l -> {
            String[] partes = l.split("[|]", -1);
            exigir(partes.length == 2 && !partes[1].isBlank(), "Usa una línea por componente con nombre | función.");
            return new Componente(nombre(partes[0]), texto(partes[1], 60), a);
        }).toList();
        if (a.getId() != null) componentes.deleteAll(componentes.findByAgrupacionOrderByIdAsc(a));
        grupos.save(a);
        componentes.saveAll(nuevos);
        return a;
    }

    @Transactional
    public void eliminar(Long id) {
        Long edicion = grupos.edicionDe(id);
        editable(edicion);
        Agrupacion a = propia(id);
        exigir(!actuaciones.existsByAgrupacionId(id), "Hay actuaciones asociadas a esta agrupación.");
        componentes.deleteAll(componentes.findByAgrupacionOrderByIdAsc(a));
        grupos.delete(a);
    }

    private Agrupacion propia(Long id) {
        Agrupacion a = grupos.findById(id).orElseThrow(Reglas::ausente);
        exigir(admin() || usuario().equals(a.getRepresentante()), "Solo puedes gestionar tu inscripción.");
        return a;
    }

    private Edicion editable(Long id) {
        exigir(id != null, "Selecciona una edición.");
        Edicion e = ediciones.bloquear(id).orElseThrow(Reglas::ausente);
        exigir(e.getEstado() != EstadoEdicion.CERRADA, "La edición está cerrada.");
        exigir(admin() || admiteInscripciones(e), "La inscripción está fuera de plazo.");
        return e;
    }
}
