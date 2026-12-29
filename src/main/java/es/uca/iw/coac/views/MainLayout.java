package es.uca.iw.coac.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

public class MainLayout extends AppLayout {

    public MainLayout() {
        crearCabecera();
        crearMenuLateral();
    }

    private void crearCabecera() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "white");

        Span icono = new Span(VaadinIcon.STAR.create());
        icono.getStyle().set("color", "#f5c518").set("margin-right", "8px");

        H1 logo = new H1("COAC Memoria");
        logo.getStyle()
                .set("font-size", "1.2rem")
                .set("font-weight", "700")
                .set("color", "white")
                .set("margin", "0");

        HorizontalLayout marca = new HorizontalLayout(icono, logo);
        marca.setAlignItems(FlexComponent.Alignment.CENTER);
        marca.setSpacing(false);

        Button logoutButton = new Button("Cerrar sesión", VaadinIcon.SIGN_OUT.create(), e ->
                getUI().ifPresent(ui -> ui.getPage().setLocation("/logout"))
        );
        logoutButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        logoutButton.getStyle().set("color", "white");

        HorizontalLayout header = new HorizontalLayout(toggle, marca, logoutButton);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(marca);
        header.setWidthFull();
        header.getStyle()
                .set("background", "linear-gradient(90deg, #0f172a 0%, #1e3a8a 100%)")
                .set("padding", "0.5rem 1rem")
                .set("box-shadow", "0 2px 8px rgba(0,0,0,0.15)");

        addToNavbar(header);
    }

    private void crearMenuLateral() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Agrupaciones", MainView.class, VaadinIcon.GROUP.create()));
        nav.addItem(new SideNavItem("Ediciones", EdicionesView.class, VaadinIcon.CALENDAR.create()));
        nav.addItem(new SideNavItem("Sesiones", SesionesView.class, VaadinIcon.CLOCK.create()));
        nav.addItem(new SideNavItem("Actuaciones", ActuacionesView.class, VaadinIcon.MUSIC.create()));
        nav.addItem(new SideNavItem("Puntuaciones", PuntuacionesView.class, VaadinIcon.STAR.create()));
        VerticalLayout drawerLayout = new VerticalLayout(nav);
        drawerLayout.setPadding(true);
        drawerLayout.setSizeFull();
        drawerLayout.getStyle()
                .set("background-color", "#f8fafc")
                .set("border-right", "1px solid #e2e8f0");

        addToDrawer(drawerLayout);
    }
}