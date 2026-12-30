package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.spring.security.AuthenticationContext;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import java.util.*;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "inscripciones", layout = MainLayout.class)
@PageTitle("Inscripciones | COAC Memoria")
@RolesAllowed({"AGRUPACION", "ADMIN"})
public class InscripcionesView extends Editor<Agrupacion> {
    private final AgrupacionService servicio;
    private final EdicionService ediciones;
    private final boolean admin;
    private final Paragraph aviso = new Paragraph();
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
    private final ComboBox<Categoria> categoria = new ComboBox<>("Categoría");
    private final TextField localidad = campo("Localidad");
    private final TextField pena = campo("Peña");
    private final TextField nombre = campo("Agrupación");
    private final TextField letra = campo("Autoría de letra");
    private final TextField musica = campo("Autoría de música");
    private final TextField tipo = campo("Tipo o fantasía");
    private final TextField representante = campo("Usuario representante (opcional)");
    private final TextField premio = campo("Premio al cerrar la edición");
    private final TextArea miembros = new TextArea("Componentes");
    private final TextArea repertorio = new TextArea("Repertorio público");
    private final Checkbox publicar = new Checkbox("Autorizo publicar los componentes");

    public InscripcionesView(AgrupacionService servicio, EdicionService ediciones, AuthenticationContext auth) {
        super(auth.hasRole("ADMIN") ? "Inscripciones" : "Mi inscripción", Agrupacion.class);
        this.servicio = servicio;
        this.ediciones = ediciones;
        admin = auth.hasRole("ADMIN");
        tabla.addColumn(a -> a.getEdicion().getNombre()).setHeader("Edición").setAutoWidth(true);
        tabla.addColumn(Agrupacion::getNombre).setHeader("Agrupación").setAutoWidth(true);
        tabla.addColumn(a -> etiqueta(a.getCategoria())).setHeader("Categoría").setAutoWidth(true);
        tabla.addColumn(a -> etiqueta(a.getModalidad())).setHeader("Modalidad").setAutoWidth(true);
        tabla.addColumn(a -> etiqueta(a.getEdicion().getEstado())).setHeader("Estado").setAutoWidth(true);
        categoria.setItems(Categoria.values());
        categoria.setItemLabelGenerator(v -> etiqueta(v));
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(v -> etiqueta(v));
        edicion.setItemLabelGenerator(Edicion::getNombre);
        miembros.setHelperText("Una línea por persona. Ejemplo → Ana Mar | Voz");
        miembros.setMaxLength(6000);
        repertorio.setMaxLength(4000);
        campos.add(edicion, nombre, modalidad, categoria, localidad, pena, letra, musica, tipo, miembros, repertorio, publicar);
        if (admin) campos.add(representante, premio);
        addComponentAtIndex(3, aviso);
        iniciar();
    }

    protected List<Agrupacion> listar() { return servicio.listar(); }

    protected void cargar(Agrupacion a) {
        var opciones = admin ? ediciones.listar().stream().filter(e -> e.getEstado() != EstadoEdicion.CERRADA).toList()
                             : ediciones.enPlazo();
        edicion.setReadOnly(false);
        edicion.setItems(a == null ? opciones : List.of(a.getEdicion()));
        edicion.setValue(a == null ? (opciones.size() == 1 ? opciones.getFirst() : null) : a.getEdicion());
        edicion.setReadOnly(a != null);
        aviso.setText("");
        if (opciones.isEmpty() || (a != null && opciones.stream().noneMatch(e -> e.getId().equals(a.getEdicion().getId())))) {
            soloLectura();
            aviso.setText(a == null ? "No hay ediciones disponibles para inscribirse." : "Inscripción de solo lectura. El plazo ha finalizado.");
        }
        nombre.setValue(a == null ? "" : a.getNombre());
        categoria.setValue(a == null ? Categoria.ADULTOS : a.getCategoria());
        localidad.setValue(a == null ? "" : Objects.toString(a.getLocalidad(), ""));
        pena.setValue(a == null ? "" : Objects.toString(a.getPena(), ""));
        modalidad.setValue(a == null ? null : a.getModalidad());
        letra.setValue(a == null ? "" : Objects.toString(a.getAutorLetra(), ""));
        musica.setValue(a == null ? "" : Objects.toString(a.getAutorMusica(), ""));
        tipo.setValue(a == null ? "" : Objects.toString(a.getTipo(), ""));
        miembros.setValue(a == null ? "" : String.join("\n", servicio.integrantes(a.getId())));
        repertorio.setValue(a == null ? "" : Objects.toString(a.getRepertorio(), ""));
        publicar.setValue(a != null && a.isPublicarComponentes());
        representante.setValue(a == null ? "" : Objects.toString(a.getRepresentante(), ""));
        premio.setValue(a == null ? "" : Objects.toString(a.getPremio(), ""));
    }

    protected void guardarCambios() {
        servicio.guardar(new AgrupacionService.Solicitud(seleccion == null ? null : seleccion.getId(),
                edicion.isEmpty() ? null : edicion.getValue().getId(), nombre.getValue(), modalidad.getValue(),
                letra.getValue(), musica.getValue(), tipo.getValue(), repertorio.getValue(), miembros.getValue(),
                publicar.getValue(), premio.getValue(), representante.getValue(),
                categoria.getValue(), localidad.getValue(), pena.getValue()));
        reiniciar("Inscripción guardada.");
    }

    protected void eliminarSeleccion() { servicio.eliminar(seleccion.getId()); }
}
