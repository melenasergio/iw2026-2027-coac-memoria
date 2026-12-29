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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.Puntuacion;
import es.uca.iw.coac.domain.Usuario;
import es.uca.iw.coac.repository.UsuarioRepository;
import es.uca.iw.coac.service.ActuacionService;
import es.uca.iw.coac.service.PuntuacionService;

import java.util.List;

@Route(value = "puntuaciones", layout = MainLayout.class)
@PageTitle("Puntuaciones | COAC Memoria")
public class PuntuacionesView extends VerticalLayout {

    private final PuntuacionService puntuacionService;
    private final ActuacionService actuacionService;
    private final UsuarioRepository usuarioRepository;

    private final Grid<Puntuacion> grid = new Grid<>(Puntuacion.class, false);
    private final Span contador = new Span();

    private Puntuacion puntuacionActual = new Puntuacion();

    private final ComboBox<Actuacion> actuacion = new ComboBox<>("Actuación");
    private final ComboBox<Usuario> jurado = new ComboBox<>("Miembro del jurado");
    private final NumberField puntos = new NumberField("Puntos");
    private final TextField comentario = new TextField("Comentario");

    private final Button guardar = new Button("Guardar");
    private final Button nuevo = new Button("Nueva");
    private final Button eliminar = new Button("Eliminar");

    public PuntuacionesView(PuntuacionService puntuacionService,
                            ActuacionService actuacionService,
                            UsuarioRepository usuarioRepository) {
        this.puntuacionService = puntuacionService;
        this.actuacionService = actuacionService;
        this.usuarioRepository = usuarioRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f1f5f9");

        H2 subtitulo = new H2("Puntuaciones del Jurado");
        subtitulo.getStyle().set("margin", "0").set("color", "#0f172a");
        contador.getElement().getThemeList().add("badge pill");

        HorizontalLayout topBar = new HorizontalLayout(subtitulo, contador);
        topBar.setAlignItems(Alignment.CENTER);
        topBar.setSpacing(true);

        VerticalLayout formCard = crearTarjetaBlanca();
        configurarFormulario();
        FormLayout form = new FormLayout(actuacion, jurado, puntos, comentario);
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
        grid.addColumn(p -> p.getActuacion() != null && p.getActuacion().getAgrupacion() != null
                        ? p.getActuacion().getAgrupacion().getNombre()
                        : "")
                .setHeader("Agrupación").setSortable(true).setAutoWidth(true);
        grid.addColumn(p -> p.getActuacion() != null && p.getActuacion().getSesion() != null
                        ? p.getActuacion().getSesion().getNombre()
                        : "")
                .setHeader("Sesión").setAutoWidth(true);
        grid.addColumn(p -> p.getJurado() != null ? p.getJurado().getUsername() : "")
                .setHeader("Jurado").setSortable(true).setAutoWidth(true);

        grid.addColumn(new ComponentRenderer<>(p -> {
            Span badge = new Span(p.getPuntos() != null ? String.valueOf(p.getPuntos()) : "0");
            badge.getElement().getThemeList().add("badge pill primary");
            return badge;
        })).setHeader("Puntos").setSortable(true).setAutoWidth(true);

        grid.addColumn(Puntuacion::getComentario).setHeader("Comentario").setAutoWidth(true);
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
        actuacion.setItems(actuacionService.findAll());
        actuacion.setItemLabelGenerator(a -> {
            String nombreAgrupacion = a.getAgrupacion() != null ? a.getAgrupacion().getNombre() : "Sin agrupación";
            String nombreSesion = a.getSesion() != null ? a.getSesion().getNombre() : "Sin sesión";
            return nombreAgrupacion + " (" + nombreSesion + ")";
        });

        jurado.setItems(usuarioRepository.findAll());
        jurado.setItemLabelGenerator(Usuario::getUsername);

        puntos.setMin(0);
        puntos.setStep(0.5);

        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        eliminar.addThemeVariants(ButtonVariant.LUMO_ERROR);

        guardar.addClickListener(e -> guardarPuntuacion());
        nuevo.addClickListener(e -> limpiarFormulario());
        eliminar.addClickListener(e -> eliminarPuntuacion());
    }

    private void cargarEnFormulario(Puntuacion p) {
        puntuacionActual = p;
        actuacion.setValue(p.getActuacion());
        jurado.setValue(p.getJurado());
        puntos.setValue(p.getPuntos());
        comentario.setValue(p.getComentario() != null ? p.getComentario() : "");
        eliminar.setEnabled(p.getId() != null);
    }

    private void limpiarFormulario() {
        grid.asSingleSelect().clear();
        puntuacionActual = new Puntuacion();
        actuacion.clear();
        jurado.clear();
        puntos.clear();
        comentario.clear();
        eliminar.setEnabled(false);
    }

    private void guardarPuntuacion() {
        if (actuacion.getValue() == null || jurado.getValue() == null || puntos.getValue() == null) {
            Notification.show("Actuación, jurado y puntos son obligatorios.");
            return;
        }
        puntuacionActual.setActuacion(actuacion.getValue());
        puntuacionActual.setJurado(jurado.getValue());
        puntuacionActual.setPuntos(puntos.getValue());
        puntuacionActual.setComentario(comentario.getValue());

        puntuacionService.save(puntuacionActual);
        Notification.show("Puntuación guardada correctamente.");
        actualizarLista();
        limpiarFormulario();
    }

    private void eliminarPuntuacion() {
        if (puntuacionActual != null && puntuacionActual.getId() != null) {
            puntuacionService.delete(puntuacionActual);
            Notification.show("Puntuación eliminada.");
            actualizarLista();
            limpiarFormulario();
        }
    }

    private void actualizarLista() {
        List<Puntuacion> lista = puntuacionService.findAll();
        grid.setItems(lista);
        contador.setText(lista.size() + " puntuaciones");
    }
}