package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.dom.Element;

/** Tabla HTML semántica. En pantallas pequeñas cada celda muestra también su encabezado. */
final class TablaPublica extends Div {
    private final String[] columnas;
    private final Element cuerpo = new Element("tbody");

    TablaPublica(String descripcion, String... columnas) {
        this.columnas = columnas;
        addClassName("tabla-publica");
        Element tabla = new Element("table");
        tabla.setAttribute("aria-label", descripcion);
        Element cabecera = new Element("tr");
        for (String columna : columnas) {
            cabecera.appendChild(new Element("th").setAttribute("scope", "col").setText(columna));
        }
        tabla.appendChild(new Element("thead").appendChild(cabecera), cuerpo);
        getElement().appendChild(tabla);
    }

    void fila(Object... valores) {
        if (valores.length != columnas.length) throw new IllegalArgumentException("Fila incompleta");
        Element fila = new Element("tr");
        for (int i = 0; i < valores.length; i++) {
            Element celda = new Element("td").setAttribute("data-campo", columnas[i]);
            Object valor = valores[i];
            if (valor instanceof Component componente) celda.appendChild(componente.getElement());
            else celda.setText(valor == null || valor.toString().isBlank() ? "—" : valor.toString());
            fila.appendChild(celda);
        }
        cuerpo.appendChild(fila);
    }

    void vaciar() { cuerpo.removeAllChildren(); }
}
