package es.uca.iw.coac.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.sidenav.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;
import es.uca.iw.coac.views.admin.*;
import es.uca.iw.coac.views.publico.*;
import org.springframework.security.core.userdetails.UserDetails;

@AnonymousAllowed
public class MainLayout extends AppLayout {
    public MainLayout(AuthenticationContext auth) {
        DrawerToggle menu = new DrawerToggle();
        menu.getElement().setAttribute("aria-label", "Abrir o cerrar menú");
        Span marca = new Span("COAC Memoria");
        marca.addClassName("marca");
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Concurso", PortadaView.class),
                    new SideNavItem("Calendario", CalendarioView.class),
                    new SideNavItem("Clasificación", ClasificacionView.class),
                    new SideNavItem("Archivo histórico", ArchivoView.class));
        var usuario = auth.getAuthenticatedUser(UserDetails.class);
        if (usuario.isPresent()) {
            UserDetails perfil = usuario.get();
            if (auth.hasRole("ADMIN")) {
                nav.addItem(new SideNavItem("Ediciones", EdicionesView.class),
                        new SideNavItem("Inscripciones", InscripcionesView.class),
                        new SideNavItem("Sesiones y fallos", SesionesView.class),
                        new SideNavItem("Actuaciones", ActuacionesView.class),
                        new SideNavItem("Usuarios", UsuariosView.class));
            } else if (auth.hasRole("AGRUPACION")) {
                nav.addItem(new SideNavItem("Mi inscripción", InscripcionesView.class));
            } else if (auth.hasRole("JURADO")) {
                nav.addItem(new SideNavItem("Mis puntuaciones", PuntuacionesView.class));
            }
            addToNavbar(menu, marca, new Span(perfil.getUsername()), new Button("Salir", ev -> auth.logout()));
        } else {
            addToNavbar(menu, marca, new Button("Acceder", ev -> UI.getCurrent().navigate(LoginView.class)));
        }
        Span titulo = new Span("CARNAVAL DE CÁDIZ");
        titulo.addClassName("etiqueta");
        Div panel = new Div(titulo, nav);
        panel.addClassName("menu");
        addToDrawer(panel);
    }
}
