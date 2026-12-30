package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.service.*;
import es.uca.iw.coac.views.MainLayout;
import java.time.format.DateTimeFormatter;
import java.util.*;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Concurso | COAC Memoria")
@AnonymousAllowed
public class PortadaView extends Main {
    private static final Locale ES = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d MMM yyyy", ES);
    private final ConsultaService consulta;
    private final Filtro<Categoria> categoria = new Filtro<>("Categoría", Categoria.values());
    private final Filtro<Modalidad> modalidad = new Filtro<>("Modalidad", Modalidad.values());
    private final TextField buscar = campo("Buscar agrupación");
    private final Paragraph bases = new Paragraph();
    private final Div tarjetas = new Div();
    private final Span indicador = new Span();
    private final Button anterior = new Button("Anterior", e -> mostrar(-1));
    private final Button siguiente = new Button("Siguiente", e -> mostrar(1));
    private final RouterLink programa = new RouterLink("Calendario de sesiones", CalendarioView.class);
    private final RouterLink resultados = new RouterLink("Clasificación por fase", ClasificacionView.class);
    private List<ConsultaService.Resumen> grupos = List.of();
    private static final int TAMANO = 8;
    private int pagina;

    public PortadaView(ConsultaService consulta, EdicionService ediciones) {
        this.consulta = consulta;
        addClassName("pagina");
        Span sello = new Span("CÁDIZ   /   CONCURSO OFICIAL");
        sello.addClassName("etiqueta");
        Div cabecera = new Div(sello, new H1("Carnaval de Cádiz"),
                new Paragraph("Agrupaciones, orden de actuación y fallos del jurado."));
        cabecera.addClassName("portada");
        SelectorEdicion selector = new SelectorEdicion(ediciones);
        selector.addValueChangeListener(e -> cambiar(e.getValue()));
        RouterLink archivo = new RouterLink("Archivo histórico", ArchivoView.class);
        bases.addClassName("multilinea");
        tarjetas.addClassName("tarjetas");
        buscar.setValueChangeMode(ValueChangeMode.LAZY);
        buscar.setClearButtonVisible(true);
        buscar.addValueChangeListener(e -> mostrar(0));
        categoria.addValueChangeListener(e -> mostrar(0));
        modalidad.addValueChangeListener(e -> mostrar(0));
        indicador.getElement().setAttribute("role", "status");
        Button limpiar = new Button("Limpiar filtros", e -> {
            buscar.clear();
            categoria.restablecer();
            modalidad.restablecer();
        });
        add(cabecera, fila(selector, programa, resultados, archivo), bases,
                new H2("Agrupaciones inscritas"), fila(categoria, modalidad, buscar, limpiar),
                fila(indicador, anterior, siguiente), tarjetas);
        cambiar(selector.getValue());
    }

    private void cambiar(Edicion e) {
        bases.setText("");
        if (e == null) {
            grupos = List.of();
        } else {
            var destino = QueryParameters.simple(Map.of("edicion", e.getAnio().toString()));
            programa.setQueryParameters(destino);
            resultados.setQueryParameters(destino);
            String plazo = e.getEstado() == EstadoEdicion.ABIERTA
                    ? "Inscripciones del " + FECHA.format(e.getFechaInicioInscripcion()) + " al "
                        + FECHA.format(e.getFechaFinInscripcion()) + ". " : "";
            bases.setText(plazo + Objects.toString(e.getBases(), ""));
            grupos = consulta.inscritos(e.getId());
        }
        bases.setVisible(!bases.getText().isBlank());
        mostrar(0);
    }

    private void mostrar(int cambio) {
        String nombre = buscar.getValue().strip().toLowerCase(ES);
        var visibles = grupos.stream()
                .filter(g -> categoria.criterio() == null || categoria.criterio() == g.categoria())
                .filter(g -> modalidad.criterio() == null || modalidad.criterio() == g.modalidad())
                .filter(g -> g.nombre().toLowerCase(ES).contains(nombre)).toList();
        pagina = cambio == 0 ? 0 : Math.max(0, pagina + cambio);
        int paginas = (visibles.size() + TAMANO - 1) / TAMANO;
        indicador.setText(visibles.isEmpty() ? "Sin coincidencias para esta selección."
                : visibles.size() + (visibles.size() == 1 ? " agrupación" : " agrupaciones")
                    + " · página " + (pagina + 1) + " de " + paginas);
        anterior.setEnabled(pagina > 0);
        siguiente.setEnabled(pagina + 1 < paginas);
        anterior.setVisible(paginas > 1);
        siguiente.setVisible(paginas > 1);
        tarjetas.removeAll();
        visibles.stream().skip((long) pagina * TAMANO).limit(TAMANO)
                .forEach(r -> tarjetas.add(Tarjetas.de(r, consulta)));
    }
}
