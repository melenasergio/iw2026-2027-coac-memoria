package es.uca.iw.coac.views;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class Idioma implements VaadinServiceInitListener {
    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(respuesta ->
                respuesta.getDocument().selectFirst("html").attr("lang", ESPANOL.getLanguage()));
        event.getSource().addUIInitListener(inicio -> inicio.getUI().setLocale(ESPANOL));
    }
}
