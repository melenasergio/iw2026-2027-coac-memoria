package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.views.MainLayout;
import java.util.Locale;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "clasificacion", layout = MainLayout.class)
@PageTitle("Clasificación | COAC Memoria")
@AnonymousAllowed
public class ClasificacionView extends Main implements BeforeEnterObserver {
    private final ConsultaService consulta;
    private final SelectorEdicion edicion;
    private final Filtro<Categoria> categoria = new Filtro<>("Categoría", Categoria.values());
    private final Filtro<Modalidad> modalidad = new Filtro<>("Modalidad", Modalidad.values());
    private final ComboBox<Fase> fase = new ComboBox<>("Fase");
    private final Span estado = new Span();
    private final TablaPublica tabla = new TablaPublica("Clasificación oficial",
            "Puesto", "Agrupación", "Categoría", "Modalidad", "Jurados", "Puntuación media");

    public ClasificacionView(ConsultaService consulta, EdicionService ediciones) {
        this.consulta = consulta;
        edicion = new SelectorEdicion(ediciones);
        addClassName("pagina");
        fase.setItems(Fase.values());
        fase.setItemLabelGenerator(f -> etiqueta(f));
        fase.setValue(Fase.PRELIMINAR);
        estado.getElement().setAttribute("role", "status");
        fase.addValueChangeListener(e -> {
            if (e.getValue() == null) fase.setValue(Fase.PRELIMINAR);
            else cargar();
        });
        edicion.addValueChangeListener(e -> cargar());
        categoria.addValueChangeListener(e -> cargar());
        modalidad.addValueChangeListener(e -> cargar());
        Button limpiar = new Button("Limpiar filtros", e -> {
            categoria.restablecer();
            modalidad.restablecer();
            fase.setValue(Fase.PRELIMINAR);
        });
        add(new H1("Clasificación oficial"), new Paragraph("Solo se incluyen sesiones con fallo publicado. "
                + "Las puntuaciones se muestran sobre 100 y corresponden a la fase elegida."),
                fila(edicion, categoria, modalidad, fase), fila(estado, limpiar, new Button("Actualizar", e -> cargar())), tabla);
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
        var datos = consulta.clasificacion(edicion.getValue().getId(), fase.getValue(),
                categoria.criterio(), modalidad.criterio());
        String etapa = etiqueta(fase.getValue());
        estado.setText(datos.isEmpty() ? "Sin resultados publicados para " + etapa + " con estos filtros."
                : etapa + " · " + datos.size() + (datos.size() == 1 ? " agrupación" : " agrupaciones"));
        for (var dato : datos) {
            Button ficha = new Button(dato.nombre(), e -> ejecutar(() -> Tarjetas.mostrar(consulta.ficha(dato.grupo()))));
            ficha.addClassName("enlace-ficha");
            tabla.fila(dato.puesto(), ficha, etiqueta(dato.categoria()), etiqueta(dato.modalidad()), dato.jurados(),
                    String.format(Locale.forLanguageTag("es-ES"), "%.2f", dato.media()));
        }
    }
}
