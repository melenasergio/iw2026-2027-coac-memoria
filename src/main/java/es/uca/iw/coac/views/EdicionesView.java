package es.uca.iw.coac.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.EstadoEdicion;
import es.uca.iw.coac.service.EdicionService;

@Route(value = "ediciones", layout = MainLayout.class)
@PageTitle("Ediciones | COAC Memoria")
public class EdicionesView extends VerticalLayout {

    private final EdicionService edicionService;
    private final Grid<Edicion> grid = new Grid<>(Edicion.class, false);

    private Edicion edicionActual = new Edicion();

    private final IntegerField anio = new IntegerField("Año");
    private final TextField nombre = new TextField("Nombre");
    private final DatePicker fechaInicio = new DatePicker("Inicio inscripción");
    private final DatePicker fechaFin = new DatePicker("Fin inscripción");
    private final ComboBox<EstadoEdicion> estado = new ComboBox<>("Estado");

    private final Button guardar = new Button("Guardar");
    private final Button nuevo = new Button("Nueva");
    private final Button eliminar = new Button("Eliminar");

    public EdicionesView(EdicionService edicionService) {
        this.edicionService = edicionService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 titulo = new H2("Gestión de Ediciones");

        configurarGrid();
        configurarFormulario();

        FormLayout form = new FormLayout(anio, nombre, fechaInicio, fechaFin, estado);
        HorizontalLayout botones = new HorizontalLayout(guardar, nuevo, eliminar);

        add(titulo, form, botones, grid);
        actualizarLista();
        limpiarFormulario();
    }

    private void configurarGrid() {
        grid.addColumn(Edicion::getAnio).setHeader("Año").setSortable(true);
        grid.addColumn(Edicion::getNombre).setHeader("Nombre").setSortable(true);
        grid.addColumn(Edicion::getFechaInicioInscripcion).setHeader("Inicio inscripción");
        grid.addColumn(Edicion::getFechaFinInscripcion).setHeader("Fin inscripción");
        grid.addColumn(Edicion::getEstado).setHeader("Estado").setSortable(true);
        grid.setSizeFull();

        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                cargarEnFormulario(e.getValue());
            } else {
                limpiarFormulario();
            }
        });
    }

    private void configurarFormulario() {
        estado.setItems(EstadoEdicion.values());
        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        eliminar.addThemeVariants(ButtonVariant.LUMO_ERROR);

        guardar.addClickListener(e -> guardarEdicion());
        nuevo.addClickListener(e -> limpiarFormulario());
        eliminar.addClickListener(e -> eliminarEdicion());
    }

    private void cargarEnFormulario(Edicion edicion) {
        edicionActual = edicion;
        anio.setValue(edicion.getAnio());
        nombre.setValue(edicion.getNombre() != null ? edicion.getNombre() : "");
        fechaInicio.setValue(edicion.getFechaInicioInscripcion());
        fechaFin.setValue(edicion.getFechaFinInscripcion());
        estado.setValue(edicion.getEstado());
        eliminar.setEnabled(edicion.getId() != null);
    }

    private void limpiarFormulario() {
        grid.asSingleSelect().clear();
        edicionActual = new Edicion();
        anio.clear();
        nombre.clear();
        fechaInicio.clear();
        fechaFin.clear();
        estado.setValue(EstadoEdicion.ABIERTA);
        eliminar.setEnabled(false);
    }

    private void guardarEdicion() {
        if (anio.getValue() == null || nombre.isEmpty() || estado.getValue() == null) {
            Notification.show("Año, nombre y estado son obligatorios.");
            return;
        }
        edicionActual.setAnio(anio.getValue());
        edicionActual.setNombre(nombre.getValue());
        edicionActual.setFechaInicioInscripcion(fechaInicio.getValue());
        edicionActual.setFechaFinInscripcion(fechaFin.getValue());
        edicionActual.setEstado(estado.getValue());

        edicionService.save(edicionActual);
        Notification.show("Edición guardada correctamente.");
        actualizarLista();
        limpiarFormulario();
    }

    private void eliminarEdicion() {
        if (edicionActual != null && edicionActual.getId() != null) {
            try {
                edicionService.delete(edicionActual);
                Notification.show("Edición eliminada.");
                actualizarLista();
                limpiarFormulario();
            } catch (Exception ex) {
                Notification.show("No se puede eliminar: tiene agrupaciones o sesiones asociadas.");
            }
        }
    }

    private void actualizarLista() {
        grid.setItems(edicionService.findAll());
    }
}