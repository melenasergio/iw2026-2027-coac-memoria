package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.service.ConsultaService.Programa;
import es.uca.iw.coac.views.MainLayout;

import java.time.format.DateTimeFormatter;
import java.util.*;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "calendario", layout = MainLayout.class)
@PageTitle("Calendario de sesiones | COAC Memoria")
@AnonymousAllowed
public class CalendarioView extends Main implements BeforeEnterObserver {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("es"));
    private final SelectorEdicion edicion;
    private final Filtro<Fase> fase = new Filtro<>("Fase", Fase.values());
    private final ConsultaService consulta;
    private final TablaPublica tabla = new TablaPublica("Calendario oficial",
            "Sesión", "Fecha", "Hora", "Actuaciones", "Fallo", "Detalle");
    private final Span estado = new Span();

    public CalendarioView(ConsultaService consulta, EdicionService ediciones) {
        this.consulta = consulta;
        edicion = new SelectorEdicion(ediciones);
        addClassName("pagina");
        estado.getElement().setAttribute("role", "status");
        edicion.addValueChangeListener(e -> cargar());
        fase.addValueChangeListener(e -> cargar());
        add(new H1("Calendario oficial"), new Paragraph("Consulta las fechas, los horarios y el orden de cada sesión."),
                fila(edicion, fase), estado, tabla);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent evento) {
        edicion.seleccionar(evento.getLocation().getQueryParameters());
        cargar();
    }

    private void cargar() {
        tabla.vaciar();
        if (edicion.isEmpty()) {
            estado.setText("Selecciona una edición.");
            return;
        }
        int total = 0;
        for (Programa programa : consulta.calendario(edicion.getValue().getId())) {
            Sesion s = programa.sesion();
            if (fase.criterio() != null && s.getFase() != fase.criterio()) continue;
            total++;
            Button detalle = new Button("Ver orden de actuación", e -> abrir(programa));
            detalle.setEnabled(!programa.turnos().isEmpty());
            detalle.getElement().setAttribute("aria-label", "Ver orden de actuación de " + s.getNombre());
            Span fallo = new Span(programa.turnos().isEmpty() ? "Sin sorteo" : s.isPublicada() ? "Publicado" : "Pendiente");
            fallo.addClassName(s.isPublicada() ? "publicado" : "pendiente");
            Div nombre = new Div(new Span(s.getNombre()));
            if (!s.getNombre().toLowerCase(Locale.ROOT).startsWith(etiqueta(s.getFase()).toLowerCase(Locale.ROOT))) {
                nombre.getElement().appendChild(new com.vaadin.flow.dom.Element("small").setText(etiqueta(s.getFase())));
            }
            tabla.fila(nombre, FECHA.format(s.getFecha()), s.getHora(), programa.turnos().size(), fallo, detalle);
        }
        estado.setText(total == 0 ? "Sin sesiones para esta selección." : total == 1 ? "1 sesión" : total + " sesiones");
    }

    private void abrir(Programa programa) {
        Sesion s = programa.sesion();
        Dialog detalle = new Dialog();
        detalle.setWidth("68rem");
        detalle.setHeight("min(47rem, 92dvh)");
        detalle.setHeaderTitle(s.getNombre() + " · " + FECHA.format(s.getFecha()) + " · " + s.getHora());
        var categoria = new Filtro<>("Filtrar categoría", Categoria.values());
        var modalidad = new Filtro<>("Filtrar modalidad", Modalidad.values());
        Span cuenta = new Span();
        cuenta.getElement().setAttribute("role", "status");
        TablaPublica orden = new TablaPublica("Orden de actuación", "Orden", "Agrupación", "Localidad",
                "Categoría", "Modalidad", "Peña");
        Runnable filtrar = () -> {
            orden.vaciar();
            int cantidad = 0;
            for (var t : programa.turnos()) {
                if (categoria.criterio() != null && t.categoria() != categoria.criterio()) continue;
                if (modalidad.criterio() != null && t.modalidad() != modalidad.criterio()) continue;
                orden.fila(t.orden(), t.nombre(), t.localidad(), etiqueta(t.categoria()), etiqueta(t.modalidad()), t.pena());
                cantidad++;
            }
            cuenta.setText(cantidad == 0 ? "No hay actuaciones con estos filtros."
                    : "Actuaciones visibles · " + cantidad + " de " + programa.turnos().size());
        };
        categoria.addValueChangeListener(e -> filtrar.run());
        modalidad.addValueChangeListener(e -> filtrar.run());
        Button limpiar = new Button("Limpiar filtros", e -> {
            categoria.restablecer();
            modalidad.restablecer();
        });
        detalle.add(fila(categoria, modalidad, limpiar), cuenta, orden);
        detalle.getFooter().add(new Button("Cerrar", e -> detalle.close()));
        filtrar.run();
        detalle.open();
    }
}
