package es.uca.iw.coac.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.Modalidad;
import es.uca.iw.coac.service.AgrupacionService;
import es.uca.iw.coac.service.EdicionService;

import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Agrupaciones | COAC Memoria")
public class MainView extends VerticalLayout {

    private final AgrupacionService agrupacionService;
    private final EdicionService edicionService;
    private final Grid<Agrupacion> grid = new Grid<>(Agrupacion.class, false);
    private final Span contador = new Span();

    private Agrupacion agrupacionActual = new Agrupacion();

    private final TextField nombre = new TextField("Nombre");
    private final ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
    private final TextField autorLetra = new TextField("Autor de letra");
    private final TextField autorMusica = new TextField("Autor de música");
    private final TextField tipo = new TextField("Tipo / Fantasía");
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");

    private final Button guardar = new Button("Guardar");
    private final Button nuevo = new Button("Nueva");
    private final Button eliminar = new Button("Eliminar");

    public MainView(AgrupacionService agrupacionService, EdicionService edicionService) {
        this.agrupacionService = agrupacionService;
        this.edicionService = edicionService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f1f5f9");

        // Cabecera de la vista
        H2 subtitulo = new H2("Agrupaciones registradas");
        subtitulo.getStyle().set("margin", "0").set("color", "#0f172a");

        contador.getElement().getThemeList().add("badge pill");

        HorizontalLayout topBar = new HorizontalLayout(subtitulo, contador);
        topBar.setAlignItems(Alignment.CENTER);
        topBar.setSpacing(true);

        // Tarjeta del formulario CRUD
        VerticalLayout formCard = crearTarjetaBlanca();
        configurarFormulario();
        FormLayout form = new FormLayout(nombre, modalidad, autorLetra, autorMusica, tipo, edicion);
        HorizontalLayout botones = new HorizontalLayout(guardar, nuevo, eliminar);
        formCard.add(form, botones);

        // Tarjeta de la tabla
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
        grid.addColumn(Agrupacion::getNombre).setHeader("Nombre").setSortable(true).setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(agrupacion -> {
            Span badge = new Span(agrupacion.getModalidad().name());
            badge.getElement().getThemeList().add("badge pill");
            switch (agrupacion.getModalidad()) {
                case COMPARSA -> badge.getElement().getThemeList().add("primary");
                case CHIRIGOTA -> badge.getElement().getThemeList().add("success");
                case CORO -> badge.getElement().getThemeList().add("contrast");
                case CUARTETO -> badge.getElement().getThemeList().add("error");
            }
            return badge;
        })).setHeader("Modalidad").setSortable(true).setAutoWidth(true);

        grid.addColumn(Agrupacion::getAutorLetra).setHeader("Autor Letra").setAutoWidth(true);
        grid.addColumn(Agrupacion::getAutorMusica).setHeader("Autor Música").setAutoWidth(true);
        grid.addColumn(Agrupacion::getTipo).setHeader("Tipo").setAutoWidth(true);
        grid.addColumn(a -> a.getEdicion() != null ? a.getEdicion().getNombre() : "")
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
        modalidad.setItems(Modalidad.values());
        edicion.setItems(edicionService.findAll());
        edicion.setItemLabelGenerator(Edicion::getNombre);

        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        eliminar.addThemeVariants(ButtonVariant.LUMO_ERROR);

        guardar.addClickListener(e -> guardarAgrupacion());
        nuevo.addClickListener(e -> limpiarFormulario());
        eliminar.addClickListener(e -> eliminarAgrupacion());
    }

    private void cargarEnFormulario(Agrupacion agrupacion) {
        agrupacionActual = agrupacion;
        nombre.setValue(agrupacion.getNombre() != null ? agrupacion.getNombre() : "");
        modalidad.setValue(agrupacion.getModalidad());
        autorLetra.setValue(agrupacion.getAutorLetra() != null ? agrupacion.getAutorLetra() : "");
        autorMusica.setValue(agrupacion.getAutorMusica() != null ? agrupacion.getAutorMusica() : "");
        tipo.setValue(agrupacion.getTipo() != null ? agrupacion.getTipo() : "");
        edicion.setValue(agrupacion.getEdicion());
        eliminar.setEnabled(agrupacion.getId() != null);
    }

    private void limpiarFormulario() {
        grid.asSingleSelect().clear();
        agrupacionActual = new Agrupacion();
        nombre.clear();
        modalidad.setValue(Modalidad.COMPARSA);
        autorLetra.clear();
        autorMusica.clear();
        tipo.clear();
        edicion.clear();
        eliminar.setEnabled(false);
    }

    private void guardarAgrupacion() {
        if (nombre.isEmpty() || modalidad.getValue() == null || edicion.getValue() == null) {
            Notification.show("Nombre, modalidad y edición son obligatorios.");
            return;
        }
        agrupacionActual.setNombre(nombre.getValue());
        agrupacionActual.setModalidad(modalidad.getValue());
        agrupacionActual.setAutorLetra(autorLetra.getValue());
        agrupacionActual.setAutorMusica(autorMusica.getValue());
        agrupacionActual.setTipo(tipo.getValue());
        agrupacionActual.setEdicion(edicion.getValue());

        agrupacionService.save(agrupacionActual);
        Notification.show("Agrupación guardada correctamente.");
        actualizarLista();
        limpiarFormulario();
    }

    private void eliminarAgrupacion() {
        if (agrupacionActual != null && agrupacionActual.getId() != null) {
            try {
                agrupacionService.delete(agrupacionActual);
                Notification.show("Agrupación eliminada.");
                actualizarLista();
                limpiarFormulario();
            } catch (Exception ex) {
                Notification.show("No se puede eliminar: tiene componentes o actuaciones asociadas.");
            }
        }
    }

    private void actualizarLista() {
        List<Agrupacion> lista = agrupacionService.findAll();
        grid.setItems(lista);
        contador.setText(lista.size() + " agrupaciones");
    }
}