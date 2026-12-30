package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.EdicionService;
import es.uca.iw.coac.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import java.util.*;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "ediciones", layout = MainLayout.class)
@PageTitle("Ediciones | COAC Memoria")
@RolesAllowed("ADMIN")
public class EdicionesView extends Editor<Edicion> {
    private final EdicionService servicio;
    private final IntegerField anio = new IntegerField("Año");
    private final TextField nombre = campo("Nombre");
    private final DatePicker inicio = new DatePicker("Inicio de inscripción");
    private final DatePicker fin = new DatePicker("Fin de inscripción");
    private final ComboBox<EstadoEdicion> estado = new ComboBox<>("Estado");
    private final TextArea bases = new TextArea("Bases de la convocatoria");

    public EdicionesView(EdicionService servicio) {
        super("Ediciones", Edicion.class);
        this.servicio = servicio;
        tabla.addColumn(Edicion::getAnio).setHeader("Año").setAutoWidth(true);
        tabla.addColumn(Edicion::getNombre).setHeader("Edición").setAutoWidth(true);
        tabla.addColumn(e -> etiqueta(e.getEstado())).setHeader("Estado").setAutoWidth(true);
        tabla.addColumn(Edicion::getFechaInicioInscripcion).setHeader("Desde").setAutoWidth(true);
        tabla.addColumn(Edicion::getFechaFinInscripcion).setHeader("Hasta").setAutoWidth(true);
        estado.setItems(EstadoEdicion.values());
        estado.setItemLabelGenerator(v -> etiqueta(v));
        bases.setMaxLength(2000);
        campos.add(anio, nombre, inicio, fin, estado, bases);
        iniciar();
    }

    protected List<Edicion> listar() { return servicio.listar(); }

    protected void cargar(Edicion e) {
        anio.setValue(e == null ? null : e.getAnio());
        nombre.setValue(e == null ? "" : e.getNombre());
        inicio.setValue(e == null ? null : e.getFechaInicioInscripcion());
        fin.setValue(e == null ? null : e.getFechaFinInscripcion());
        estado.setValue(e == null ? EstadoEdicion.ABIERTA : e.getEstado());
        bases.setValue(e == null ? "" : Objects.toString(e.getBases(), ""));
        if (e != null && e.getEstado() == EstadoEdicion.CERRADA) soloLectura();
    }

    protected void guardarCambios() {
        Runnable accion = () -> {
            servicio.guardar(seleccion == null ? null : seleccion.getId(), anio.getValue(), nombre.getValue(),
                    inicio.getValue(), fin.getValue(), estado.getValue(), bases.getValue());
            reiniciar("Edición guardada.");
        };
        if (estado.getValue() == EstadoEdicion.CERRADA) {
            confirmar("La edición pasará al archivo histórico. Ya no podrás editarla ni modificar sus premios.", accion);
        } else accion.run();
    }

    protected void eliminarSeleccion() { servicio.eliminar(seleccion.getId()); }
}
