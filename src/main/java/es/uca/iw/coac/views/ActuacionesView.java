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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.domain.Sesion;
import es.uca.iw.coac.service.ActuacionService;
import es.uca.iw.coac.service.AgrupacionService;
import es.uca.iw.coac.service.SesionService;

import java.util.List;

@Route(value = "actuaciones", layout = MainLayout.class)
@PageTitle("Actuaciones | COAC Memoria")
public class ActuacionesView extends VerticalLayout {

    private final ActuacionService actuacionService;
    private final SesionService sesionService;
    private final AgrupacionService agrupacionService;

    private final Grid<Actuacion> grid = new Grid<>(Actuacion.class, false);
    private final Span contador = new Span();

    private Actuacion actuacionActual = new Actuacion();

    private final IntegerField orden = new IntegerField("Orden de actuación");
    private final ComboBox<Sesion> sesion = new ComboBox<>("Sesión");
    private final ComboBox<Agrupacion> agrupacion = new ComboBox<>("Agrupación");

    private final Button guardar = new Button("Guardar");
    private final Button nuevo = new Button("Nueva");
    private final Button eliminar = new Button("Eliminar");

    public ActuacionesView(ActuacionService actuacionService,
                           SesionService sesionService,
                           AgrupacionService agrupacionService) {
        this.actuacionService = actuacionService;
        this.sesionService = sesionService;
        this.agrupacionService = agrupacionService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f1f5f9");

        H2 subtitulo = new H2("Orden de Actuaciones");
        subtitulo.getStyle().set("margin", "0").set("color", "#0f172a");
        contador.getElement().getThemeList().add("badge pill");

        HorizontalLayout topBar = new HorizontalLayout(subtitulo, contador);
        topBar.setAlignItems(Alignment.CENTER);
        topBar.setSpacing(true);

        VerticalLayout formCard = crearTarjetaBlanca();
        configurarFormulario();
        FormLayout form = new FormLayout(orden, sesion, agrupacion);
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
        grid.addColumn(Actuacion::getOrden).setHeader("Orden").setSortable(true).setAutoWidth(true);
        grid.addColumn(a -> a.getAgrupacion() != null ? a.getAgrupacion().getNombre() : "")
                .setHeader("Agrupación").setSortable(true).setAutoWidth(true);
        grid.addColumn(a -> a.getAgrupacion() != null ? a.getAgrupacion().getModalidad().name() : "")
                .setHeader("Modalidad").setAutoWidth(true);
        grid.addColumn(a -> a.getSesion() != null ? a.getSesion().getNombre() : "")
                .setHeader("Sesión").setSortable(true).setAutoWidth(true);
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
        sesion.setItems(sesionService.findAll());
        sesion.setItemLabelGenerator(Sesion::getNombre);

        agrupacion.setItems(agrupacionService.findAll());
        agrupacion.setItemLabelGenerator(Agrupacion::getNombre);

        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        eliminar.addThemeVariants(ButtonVariant.LUMO_ERROR);

        guardar.addClickListener(e -> guardarActuacion());
        nuevo.addClickListener(e -> limpiarFormulario());
        eliminar.addClickListener(e -> eliminarActuacion());
    }

    private void cargarEnFormulario(Actuacion actuacion) {
        actuacionActual = actuacion;
        orden.setValue(actuacion.getOrden());
        sesion.setValue(actuacion.getSesion());
        agrupacion.setValue(actuacion.getAgrupacion());
        eliminar.setEnabled(actuacion.getId() != null);
    }

    private void limpiarFormulario() {
        grid.asSingleSelect().clear();
        actuacionActual = new Actuacion();
        orden.clear();
        sesion.clear();
        agrupacion.clear();
        eliminar.setEnabled(false);
    }

    private void guardarActuacion() {
        if (orden.getValue() == null || sesion.getValue() == null || agrupacion.getValue() == null) {
            Notification.show("Orden, sesión y agrupación son obligatorios.");
            return;
        }
        actuacionActual.setOrden(orden.getValue());
        actuacionActual.setSesion(sesion.getValue());
        actuacionActual.setAgrupacion(agrupacion.getValue());

        actuacionService.save(actuacionActual);
        Notification.show("Actuación guardada correctamente.");
        actualizarLista();
        limpiarFormulario();
    }

    private void eliminarActuacion() {
        if (actuacionActual != null && actuacionActual.getId() != null) {
            try {
                actuacionService.delete(actuacionActual);
                Notification.show("Actuación eliminada.");
                actualizarLista();
                limpiarFormulario();
            } catch (Exception ex) {
                Notification.show("No se puede eliminar: tiene puntuaciones asociadas.");
            }
        }
    }

    private void actualizarLista() {
        List<Actuacion> lista = actuacionService.findAll();
        grid.setItems(lista);
        contador.setText(lista.size() + " actuaciones");
    }
}