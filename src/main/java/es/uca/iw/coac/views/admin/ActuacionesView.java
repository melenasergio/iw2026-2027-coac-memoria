package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.*;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "actuaciones", layout = MainLayout.class)
@PageTitle("Actuaciones | COAC Memoria")
@RolesAllowed("ADMIN")
public class ActuacionesView extends Main {
    private final ComboBox<Sesion> sesion = new ComboBox<>("Sesión");
    private final ComboBox<Agrupacion> grupo = new ComboBox<>("Agrupación");
    private final IntegerField orden = new IntegerField("Orden");
    private final Grid<Actuacion> tabla = new Grid<>(Actuacion.class, false);
    private final ActuacionService servicio;

    public ActuacionesView(ActuacionService servicio, SesionService sesiones, AgrupacionService grupos) {
        this.servicio = servicio;
        addClassName("pagina");
        sesion.setItems(sesiones.listar().stream()
                .filter(s -> !s.isPublicada() && s.getEdicion().getEstado() != EstadoEdicion.CERRADA).toList());
        sesion.setItemLabelGenerator(s -> s.getEdicion().getAnio() + " · " + s.getNombre());
        grupo.setItemLabelGenerator(Agrupacion::getNombre);
        grupo.setEnabled(false);
        sesion.addValueChangeListener(e -> {
            cargarTabla();
            grupo.clear();
            grupo.setEnabled(e.getValue() != null);
            if (e.getValue() != null) grupo.setItems(grupos.listar().stream()
                    .filter(g -> g.getEdicion().getId().equals(e.getValue().getEdicion().getId())).toList());
        });
        orden.setMin(1);
        tabla.addColumn(a -> a.getSesion().getEdicion().getAnio()).setHeader("Año").setAutoWidth(true);
        tabla.addColumn(a -> a.getSesion().getNombre()).setHeader("Sesión").setAutoWidth(true);
        tabla.addColumn(Actuacion::getOrden).setHeader("Orden").setAutoWidth(true);
        tabla.addColumn(a -> a.getAgrupacion().getNombre()).setHeader("Agrupación").setAutoWidth(true);
        tabla.addComponentColumn(a -> new Button("Retirar", e -> confirmar("¿Retirar esta actuación?", () -> {
            servicio.eliminar(a.getId());
            actualizar();
        }))).setAutoWidth(true);
        add(new H1("Orden de actuación"), new Paragraph("Programa una agrupación o sortea toda la edición en una sesión vacía."),
                new FormLayout(sesion, grupo, orden), fila(principal("Programar", () -> {
                    servicio.programar(idSesion(), grupo.isEmpty() ? null : grupo.getValue().getId(), orden.getValue());
                    actualizar();
                }), new Button("Sortear sesión", e -> confirmar("Se asignarán todos los grupos en orden aleatorio.", () -> {
                    servicio.sortear(idSesion());
                    actualizar();
                }))), tabla);
        cargarTabla();
    }

    private Long idSesion() { return sesion.isEmpty() ? null : sesion.getValue().getId(); }

    private void cargarTabla() {
        tabla.setItems(servicio.pendientes(idSesion()));
    }

    private void actualizar() {
        cargarTabla();
        grupo.clear();
        orden.clear();
        Notification.show("Programa actualizado.");
    }
}
