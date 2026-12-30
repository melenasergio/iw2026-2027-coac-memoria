package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.service.PuntuacionService;
import es.uca.iw.coac.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "puntuaciones", layout = MainLayout.class)
@PageTitle("Mis puntuaciones | COAC Memoria")
@RolesAllowed("JURADO")
public class PuntuacionesView extends Main {
    private final ComboBox<Actuacion> actuacion = new ComboBox<>("Actuación");
    private final NumberField puntos = new NumberField("Puntos de 0 a 100");
    private final TextArea comentario = new TextArea("Comentario privado");
    private final Paragraph estado = new Paragraph();
    private final Button guardar = principal("Guardar puntuación", this::guardar);
    private final Button retirar = new Button("Retirar puntuación");
    private final PuntuacionService servicio;

    public PuntuacionesView(PuntuacionService servicio) {
        this.servicio = servicio;
        addClassName("pagina");
        actuacion.setWidthFull();
        actuacion.setItemLabelGenerator(a -> a.getSesion().getEdicion().getAnio() + " · "
                + a.getSesion().getNombre() + " · " + a.getOrden() + ". " + a.getAgrupacion().getNombre());
        Checkbox publicadas = new Checkbox("Incluir actuaciones con fallo publicado");
        publicadas.addValueChangeListener(e -> listar(e.getValue()));
        listar(false);
        actuacion.addValueChangeListener(e -> cargar());
        puntos.setMin(0);
        puntos.setMax(100);
        puntos.setStep(0.01);
        comentario.setMaxLength(500);
        comentario.setWidthFull();
        retirar.addClickListener(e -> confirmar("¿Retirar tu puntuación?", () -> {
            servicio.retirar(actuacion.getValue().getId());
            cargar();
            Notification.show("Puntuación retirada.");
        }));
        add(new H1("Mis puntuaciones"), new Paragraph("Puedes revisar tu voto hasta la publicación del fallo."),
                publicadas, actuacion, estado, puntos, comentario, fila(guardar, retirar));
        cargar();
    }

    private void listar(boolean incluirPublicadas) {
        actuacion.clear();
        actuacion.setItems(servicio.actuaciones(incluirPublicadas));
    }

    private void cargar() {
        var a = actuacion.getValue();
        puntos.clear();
        comentario.clear();
        retirar.setEnabled(false);
        boolean editable = a != null && !a.getSesion().isPublicada();
        guardar.setEnabled(editable);
        puntos.setReadOnly(!editable);
        comentario.setReadOnly(!editable);
        estado.setText(a == null ? "Selecciona una actuación." : editable ? "Sin puntuar" : "Fallo publicado.");
        if (a != null) servicio.miVoto(a.getId()).ifPresent(v -> {
            puntos.setValue(v.puntos());
            comentario.setValue(v.comentario());
            retirar.setEnabled(editable);
            if (editable) estado.setText("Voto registrado. Si guardas, se actualizará.");
        });
    }

    private void guardar() {
        servicio.puntuar(actuacion.getValue().getId(), puntos.getValue(), comentario.getValue());
        cargar();
        Notification.show("Puntuación guardada.");
    }
}
