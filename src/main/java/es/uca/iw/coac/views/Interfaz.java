package es.uca.iw.coac.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import org.springframework.dao.DataAccessException;
import java.util.Locale;

public final class Interfaz {
    private Interfaz() {}

    public static String etiqueta(Enum<?> valor) {
        String texto = valor.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return switch (texto) {
            case "agrupacion" -> "Agrupación";
            case "admin" -> "Administración";
            case "preliminar" -> "Preliminares";
            case "cuartos" -> "Cuartos de Final";
            case "semifinal" -> "Semifinales";
            case "final" -> "Gran Final";
            default -> Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
        };
    }

    public static TextField campo(String titulo) {
        TextField campo = new TextField(titulo);
        campo.setMaxLength(120);
        return campo;
    }

    public static Button principal(String texto, Runnable accion) {
        Button b = new Button(texto, e -> ejecutar(accion));
        b.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return b;
    }

    public static Div fila(Component... hijos) {
        Div div = new Div(hijos);
        div.addClassName("fila");
        return div;
    }

    public static void confirmar(String mensaje, Runnable accion) {
        ConfirmDialog d = new ConfirmDialog();
        d.setHeader("Confirmar operación");
        d.setText(mensaje);
        d.setCancelable(true);
        d.setCancelText("Cancelar");
        d.setConfirmText("Confirmar");
        d.addConfirmListener(e -> ejecutar(accion));
        d.open();
    }

    public static void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE);
        } catch (DataAccessException ex) {
            Notification.show("No se guardaron los cambios. Revisa los datos y actualiza la página.",
                    5000, Notification.Position.MIDDLE);
        }
    }
}
