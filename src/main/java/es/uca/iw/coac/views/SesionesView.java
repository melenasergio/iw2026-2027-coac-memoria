package es.uca.iw.coac.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.Fase;
import es.uca.iw.coac.domain.Sesion;
import es.uca.iw.coac.service.EdicionService;
import es.uca.iw.coac.service.SesionService;

import java.util.List;

@Route(value = "sesiones", layout = MainLayout.class)
@PageTitle("Sesiones | COAC Memoria")
public class SesionesView extends VerticalLayout {

    private final SesionService sesionService;
    private final EdicionService edicionService;
    private final Grid<Sesion> grid = new Grid<>(Sesion.class, false);
    private final Span contador = new Span();

    private Sesion sesionActual = new Sesion();

    private final TextField nombre = new TextField("Nombre de la sesión");
    private final ComboBox<Fase> fase = new ComboBox<>("Fase");
    private final DatePicker fecha = new DatePicker("Fecha");
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");

    private final Button guardar = new Button("Guardar");
    private final Button nuevo = new Button("Nueva");
    private final Button eliminar = new Button("Eliminar");

    public SesionesView(SesionService sesionService, EdicionService edicionService) {
        this.sesionService = sesionService;
        this.edicionService = edicionService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f1f5f9");

        H2 subtitulo = new H2("Gestión de Sesiones");
        subtitulo.getStyle().set("margin", "0").set("color", "#0f172a");
        contador.getElement().getThemeList().add("badge pill");

        HorizontalLayout topBar = new HorizontalLayout(subtitulo, contador);
        topBar.setAlignItems(Alignment.CENTER);
        topBar.setSpacing(true);

        VerticalLayout formCard = crearTarjetaBlanca();
        configurarFormulario();
        FormLayout form = new FormLayout(nombre, fase, fecha, edicion);
        HorizontalLayout botones = new HorizontalLayout(guardar, nuevo, eliminar);
        formCard.add(form, botones);

        VerticalLayout gridCard = crearTarjetaBlanca();
        gridCard.setSizeFull();
        configurarGrid();
        gridCard.add(grid);

        add(topBar, formCard, gridCard);
        actualizarLista();
        limpiarFormulario();
    }

    private VerticalLayout crearTarjetaBlanca() {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.getStyle()
                .set("background-color", "white")
                .set("border-radius", "12px")
                .set("box-shadow", "0 4px 12px rgba(15, 23, 42, 0.06)");
        return card;
    }

    private void configurarGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.addColumn(Sesion::getNombre).setHeader("Nombre").setSortable(true).setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(sesion -> {
            Span badge = new Span(sesion.getFase().name());
            badge.getElement().getThemeList().add("badge pill");
            switch (sesion.getFase()) {
                case PRELIMINAR -> badge.getElement().getThemeList().add("contrast");
                case CUARTOS -> badge.getElement().getThemeList().add("primary");
                case SEMIFINAL -> badge.getElement().getThemeList().add("success");
                case FINAL -> badge.getElement().getThemeList().add("error");
            }
            return badge;
        })).setHeader("Fase").setSortable(true).setAutoWidth(true);

        grid.addColumn(Sesion::getFecha).setHeader("Fecha").setSortable(true).setAutoWidth(true);
        grid.addColumn(s -> s.getEdicion() != null ? s.getEdicion().getNombre() : "")
                .setHeader("Edición").setAutoWidth(true);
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
        fase.setItems(Fase.values());
        edicion.setItems(edicionService.findAll());
        edicion.setItemLabelGenerator(Edicion::getNombre);

        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        eliminar.addThemeVariants(ButtonVariant.LUMO_ERROR);

        guardar.addClickListener(e -> guardarSesion());
        nuevo.addClickListener(e -> limpiarFormulario());
        eliminar.addClickListener(e -> eliminarSesion());
    }

    private void cargarEnFormulario(Sesion sesion) {
        sesionActual = sesion;
        nombre.setValue(sesion.getNombre() != null ? sesion.getNombre() : "");
        fase.setValue(sesion.getFase());
        fecha.setValue(sesion.getFecha());
        edicion.setValue(sesion.getEdicion());
        eliminar.setEnabled(sesion.getId() != null);
    }

    private void limpiarFormulario() {
        grid.asSingleSelect().clear();
        sesionActual = new Sesion();
        nombre.clear();
        fase.setValue(Fase.PRELIMINAR);
        fecha.clear();
        edicion.clear();
        eliminar.setEnabled(false);
    }

    private void guardarSesion() {
        if (nombre.isEmpty() || fase.getValue() == null || edicion.getValue() == null) {
            Notification.show("Nombre, fase y edición son obligatorios.");
            return;
        }
        sesionActual.setNombre(nombre.getValue());
        sesionActual.setFase(fase.getValue());
        sesionActual.setFecha(fecha.getValue());
        sesionActual.setEdicion(edicion.getValue());

        sesionService.save(sesionActual);
        Notification.show("Sesión guardada correctamente.");
        actualizarLista();
        limpiarFormulario();
    }

    private void eliminarSesion() {
        if (sesionActual != null && sesionActual.getId() != null) {
            try {
                sesionService.delete(sesionActual);
                Notification.show("Sesión eliminada.");
                actualizarLista();
                limpiarFormulario();
            } catch (Exception ex) {
                Notification.show("No se puede eliminar: tiene actuaciones asociadas.");
            }
        }
    }

    private void actualizarLista() {
        List<Sesion> lista = sesionService.findAll();
        grid.setItems(lista);
        contador.setText(lista.size() + " sesiones");
    }
}