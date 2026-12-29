package es.uca.iw.coac.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout() {
        crearCabecera();
        crearMenuLateral();
    }

    private void crearCabecera() {
        H1 logo = new H1("COAC Memoria");
        logo.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        Button logoutButton = new Button("Cerrar sesión", e ->
                getUI().ifPresent(ui -> ui.getPage().setLocation("/logout"))
        );
        logoutButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, logoutButton);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.getStyle().set("padding", "0 var(--lumo-space-m)");

        addToNavbar(header);
    }

    private void crearMenuLateral() {
        VerticalLayout menu = new VerticalLayout();
        menu.add(
                new RouterLink("Agrupaciones", MainView.class),
                new RouterLink("Ediciones", EdicionesView.class)
        );
        addToDrawer(menu);
    }
}