package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.router.QueryParameters;
import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.EstadoEdicion;
import es.uca.iw.coac.service.EdicionService;
import java.util.List;
import static es.uca.iw.coac.views.Interfaz.etiqueta;

final class SelectorEdicion extends ComboBox<Edicion> {
    private final List<Edicion> todas;

    SelectorEdicion(EdicionService ediciones) {
        super("Edición");
        todas = ediciones.listar();
        setItems(todas);
        setItemLabelGenerator(e -> e.getNombre() + " · " + etiqueta(e.getEstado()));
        setWidth("17rem");
        setEnabled(!todas.isEmpty());
        seleccionar("");
    }

    void seleccionar(String anio) {
        if (!todas.isEmpty()) {
            var actual = todas.stream().filter(e -> e.getEstado() == EstadoEdicion.EN_CURSO)
                    .findFirst().orElse(todas.getFirst());
            setValue(todas.stream().filter(e -> e.getAnio().toString().equals(anio)).findFirst().orElse(actual));
        }
    }

    void seleccionar(QueryParameters parametros) {
        seleccionar(parametros.getSingleParameter("edicion").orElse(""));
    }
}
