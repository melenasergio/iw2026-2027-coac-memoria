package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.combobox.ComboBox;
import java.util.LinkedHashMap;
import java.util.Map;
import static es.uca.iw.coac.views.Interfaz.etiqueta;

/** El valor «Todas» anula únicamente este criterio de la búsqueda. */
final class Filtro<T extends Enum<T>> extends ComboBox<String> {
    private static final String TODAS = "Todas";
    private final Map<String, T> opciones = new LinkedHashMap<>();

    Filtro(String titulo, T[] valores) {
        super(titulo);
        opciones.put(TODAS, null);
        for (T valor : valores) opciones.put(etiqueta(valor), valor);
        setItems(opciones.keySet());
        setValue(TODAS);
        setAllowCustomValue(false);
        addValueChangeListener(e -> {
            if (e.getValue() == null) setValue(TODAS);
        });
    }

    T criterio() {
        return opciones.get(getValue());
    }

    void restablecer() {
        setValue(TODAS);
    }
}
