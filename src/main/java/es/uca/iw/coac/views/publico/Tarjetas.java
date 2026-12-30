package es.uca.iw.coac.views.publico;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import es.uca.iw.coac.service.ConsultaService;
import es.uca.iw.coac.service.ConsultaService.*;
import static es.uca.iw.coac.views.Interfaz.*;

final class Tarjetas {
    private Tarjetas() {}

    static Div de(Resumen r, ConsultaService consulta) {
        Span categoria = new Span(etiqueta(r.modalidad()) + " · " + etiqueta(r.categoria()) + " · " + r.anio());
        categoria.addClassName("etiqueta");
        String autor = r.letra() == null || r.letra().isBlank() ? "Letra sin publicar" : "Letra de " + r.letra();
        Div tarjeta = new Div(categoria, new H3(r.nombre()), new Paragraph(autor));
        tarjeta.addClassName("tarjeta");
        if (r.premio() != null && !r.premio().isBlank()) {
            Span premio = new Span(r.premio());
            premio.addClassName("premio");
            tarjeta.add(premio);
        }
        Button boton = new Button("Ver ficha", e -> ejecutar(() -> mostrar(consulta.ficha(r.id()))));
        boton.getElement().setAttribute("aria-label", "Ver ficha de " + r.nombre());
        tarjeta.add(boton);
        return tarjeta;
    }

    static void mostrar(Ficha ficha) {
        Dialog d = new Dialog();
        Resumen r = ficha.grupo();
        d.setHeaderTitle(r.nombre());
        d.setWidth("34rem");
        d.add(new Paragraph(etiqueta(r.modalidad()) + " · " + etiqueta(r.categoria()) + " · COAC " + r.anio()),
                new Paragraph("Localidad · " + dato(r.localidad())),
                new Paragraph("Peña · " + dato(r.pena())),
                new H3("Autoría y tipo"),
                new Paragraph("Letra · " + dato(r.letra())),
                new Paragraph("Música · " + dato(r.musica())),
                new Paragraph("Tipo · " + dato(ficha.tipo())),
                new H3("Componentes"));
        if (ficha.componentes().isEmpty()) d.add(new Paragraph("Sin componentes publicados."));
        ficha.componentes().forEach(c -> d.add(new Paragraph(c)));
        Paragraph repertorio = new Paragraph(dato(ficha.repertorio()));
        repertorio.addClassName("multilinea");
        d.add(new H3("Repertorio"), repertorio);
        d.getFooter().add(new Button("Cerrar", ev -> d.close()));
        d.open();
    }

    private static String dato(String s) {
        return s == null || s.isBlank() ? "Sin publicar" : s;
    }
}
