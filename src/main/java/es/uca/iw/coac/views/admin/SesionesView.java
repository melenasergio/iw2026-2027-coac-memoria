package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import java.util.List;
import java.time.LocalTime;
import com.vaadin.flow.component.timepicker.TimePicker;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "sesiones", layout = MainLayout.class)
@PageTitle("Sesiones y fallos | COAC Memoria")
@RolesAllowed("ADMIN")
public class SesionesView extends Editor<Sesion> {
    private final SesionService servicio;
    private final EdicionService ediciones;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Fase> fase = new ComboBox<>("Fase");
    private final TextField nombre = campo("Sesión");
    private final DatePicker fecha = new DatePicker("Fecha");
    private final TimePicker hora = new TimePicker("Hora");
    private final Button publicar = new Button("Publicar fallo");

    public SesionesView(SesionService servicio, EdicionService ediciones) {
        super("Sesiones y fallos", Sesion.class);
        this.servicio = servicio;
        this.ediciones = ediciones;
        tabla.addColumn(s -> s.getEdicion().getNombre()).setHeader("Edición").setAutoWidth(true);
        tabla.addColumn(Sesion::getNombre).setHeader("Sesión").setAutoWidth(true);
        tabla.addColumn(s -> etiqueta(s.getFase())).setHeader("Fase").setAutoWidth(true);
        tabla.addColumn(Sesion::getFecha).setHeader("Fecha").setAutoWidth(true);
        tabla.addColumn(Sesion::getHora).setHeader("Hora").setAutoWidth(true);
        tabla.addColumn(s -> s.isPublicada() ? "Publicado" : "Pendiente").setHeader("Fallo").setAutoWidth(true);
        fase.setItems(Fase.values());
        fase.setItemLabelGenerator(v -> etiqueta(v));
        edicion.setItemLabelGenerator(Edicion::getNombre);
        campos.add(edicion, fase, nombre, fecha, hora);
        publicar.addClickListener(e -> confirmar("Se publicarán las medias y se bloquearán las puntuaciones. ¿Continuar?", () -> {
            servicio.publicar(seleccion.getId());
            reiniciar("Fallo publicado.");
        }));
        botones.add(publicar);
        iniciar();
    }

    protected List<Sesion> listar() {
        return servicio.listar().stream().sorted(java.util.Comparator.comparing(Sesion::isPublicada)).toList();
    }

    protected void cargar(Sesion s) {
        edicion.setReadOnly(false);
        edicion.setItems(s == null ? ediciones.listar().stream().filter(e -> e.getEstado() != EstadoEdicion.CERRADA).toList()
                                    : List.of(s.getEdicion()));
        edicion.setValue(s == null ? null : s.getEdicion());
        edicion.setReadOnly(s != null);
        nombre.setValue(s == null ? "" : s.getNombre());
        hora.setValue(s == null ? LocalTime.of(20, 0) : s.getHora());
        fecha.setValue(s == null ? null : s.getFecha());
        fase.setValue(s == null ? Fase.PRELIMINAR : s.getFase());
        publicar.setEnabled(s != null && !s.isPublicada() && s.getEdicion().getEstado() == EstadoEdicion.EN_CURSO);
        if (s != null && (s.isPublicada() || s.getEdicion().getEstado() == EstadoEdicion.CERRADA)) soloLectura();
    }

    protected void guardarCambios() {
        servicio.guardar(seleccion == null ? null : seleccion.getId(), edicion.isEmpty() ? null : edicion.getValue().getId(),
                nombre.getValue(), fase.getValue(), fecha.getValue(), hora.getValue());
        reiniciar("Sesión guardada.");
    }

    protected void eliminarSeleccion() { servicio.eliminar(seleccion.getId()); }
}
