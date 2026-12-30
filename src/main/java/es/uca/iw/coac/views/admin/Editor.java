package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import java.util.List;
import static es.uca.iw.coac.views.Interfaz.*;

abstract class Editor<T> extends Main {
    protected final Grid<T> tabla;
    protected final FormLayout campos = new FormLayout();
    protected final Button guardar = principal("Guardar", this::guardarCambios);
    protected final Button eliminar = new Button("Eliminar", ev -> confirmar(
            "Se eliminará el registro seleccionado. Esta acción es irreversible.", () -> {
                eliminarSeleccion();
                reiniciar("Registro eliminado.");
            }));
    protected final Div botones = fila(guardar, new Button("Nuevo registro", ev -> limpiar()), eliminar);
    protected T seleccion;

    Editor(String titulo, Class<T> tipo) {
        addClassName("pagina");
        tabla = new Grid<>(tipo, false);
        tabla.setHeight("18rem");
        tabla.getElement().setAttribute("aria-label", titulo);
        tabla.asSingleSelect().addValueChangeListener(e -> seleccionar(e.getValue()));
        add(new H1(titulo), new Paragraph("Selecciona una fila para consultar o editar sus datos."), tabla, campos, botones);
    }

    protected void iniciar() {
        tabla.setItems(listar());
        limpiar();
    }

    protected void reiniciar(String aviso) {
        iniciar();
        Notification.show(aviso);
    }

    private void limpiar() {
        tabla.deselectAll();
        seleccionar(null);
    }

    private void seleccionar(T registro) {
        seleccion = registro;
        guardar.setEnabled(true);
        eliminar.setEnabled(registro != null);
        ejecutar(() -> cargar(registro));
    }

    protected void soloLectura() {
        guardar.setEnabled(false);
        eliminar.setEnabled(false);
    }

    protected abstract List<T> listar();
    protected abstract void cargar(T registro);
    protected abstract void guardarCambios();
    protected abstract void eliminarSeleccion();
}
