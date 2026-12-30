package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.*;

final class Reglas {
    private Reglas() {}

    static void exigir(boolean condicion, String mensaje) {
        if (!condicion) throw new IllegalArgumentException(mensaje);
    }

    static String texto(String valor, int maximo) {
        String limpio = valor == null ? "" : valor.strip();
        exigir(limpio.length() <= maximo, "Se admite un máximo de " + maximo + " caracteres por campo.");
        return limpio;
    }

    static String nombre(String valor) {
        String limpio = texto(valor, 120);
        exigir(!limpio.isBlank(), "Escribe un nombre.");
        return limpio;
    }

    static String usuario() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    static boolean admin() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    static boolean admiteInscripciones(Edicion e) {
        LocalDate hoy = LocalDate.now(ZoneId.of("Europe/Madrid"));
        return e.getEstado() == EstadoEdicion.ABIERTA && !hoy.isBefore(e.getFechaInicioInscripcion())
                && !hoy.isAfter(e.getFechaFinInscripcion());
    }

    static IllegalArgumentException ausente() {
        return new IllegalArgumentException("El registro ya no está disponible. Actualiza la página.");
    }
}
