package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.views.MainLayout;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "archivo", layout = MainLayout.class)
@PageTitle("Archivo histórico | COAC Memoria")
@AnonymousAllowed
public class ArchivoView extends Main {
    private final ComboBox<Integer> anio = new ComboBox<>("Año");
    private final Filtro<Modalidad> modalidad = new Filtro<>("Modalidad", Modalidad.values());
    private final Filtro<Categoria> categoria = new Filtro<>("Categoría", Categoria.values());
    private final TextField texto = campo("Nombre o autor");
    private final TextField premio = campo("Premio");
    private final ConsultaService consulta;
    private final Div tarjetas = new Div();
    private final Span estado = new Span();
    private final Button anterior = new Button("Anterior", e -> cargar(-1));
    private final Button siguiente = new Button("Siguiente", e -> cargar(1));
    private int pagina;

    public ArchivoView(ConsultaService consulta, EdicionService ediciones) {
        this.consulta = consulta;
        addClassName("pagina");
        tarjetas.addClassName("tarjetas");
        estado.getElement().setAttribute("role", "status");
        anio.setItems(ediciones.listar().stream().filter(e -> e.getEstado() == EstadoEdicion.CERRADA)
                .map(Edicion::getAnio).toList());
        anio.setClearButtonVisible(true);
        categoria.addValueChangeListener(e -> cargar(0));
        texto.setClearButtonVisible(true);
        premio.setClearButtonVisible(true);
        anio.addValueChangeListener(e -> cargar(0));
        modalidad.addValueChangeListener(e -> cargar(0));
        texto.addValueChangeListener(e -> cargar(0));
        premio.addValueChangeListener(e -> cargar(0));
        add(new H1("Archivo histórico"), new Paragraph("Consulta las ediciones cerradas del concurso."),
            fila(anio, categoria, modalidad, texto, premio, principal("Buscar", () -> cargar(0)),
                    new Button("Limpiar filtros", e -> {
                        anio.clear();
                        categoria.restablecer();
                        modalidad.restablecer();
                        texto.clear();
                        premio.clear();
                    })),
            fila(anterior, estado, siguiente), tarjetas);
        cargar(0);
    }

    private void cargar(int cambio) {
        pagina = cambio == 0 ? 0 : Math.max(0, pagina + cambio);
        var datos = consulta.archivo(anio.getValue(), categoria.criterio(), modalidad.criterio(), texto.getValue(), premio.getValue(), pagina);
        estado.setText(datos.isEmpty() ? "Sin coincidencias" : datos.getTotalElements()
                + (datos.getTotalElements() == 1 ? " resultado" : " resultados")
                + " · página " + (pagina + 1) + " de " + datos.getTotalPages());
        anterior.setEnabled(datos.hasPrevious());
        siguiente.setEnabled(datos.hasNext());
        tarjetas.removeAll();
        datos.forEach(r -> tarjetas.add(Tarjetas.de(r, consulta)));
    }
}
