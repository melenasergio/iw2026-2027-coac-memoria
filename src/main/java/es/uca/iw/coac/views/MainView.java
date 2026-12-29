package es.uca.iw.coac.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.service.AgrupacionService;

@Route("")
@PageTitle("COAC Memoria | Inicio")
public class MainView extends VerticalLayout {

    public MainView(AgrupacionService agrupacionService) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Cabecera con título y botón de cerrar sesión
        H1 titulo = new H1("COAC - Gestión y Archivo Histórico");
        Button logoutButton = new Button("Cerrar sesión", e ->
                getUI().ifPresent(ui -> ui.getPage().setLocation("/logout"))
        );

        HorizontalLayout header = new HorizontalLayout(titulo, logoutButton);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);

        H2 subtitulo = new H2("Agrupaciones registradas");

        // Tabla de agrupaciones
        Grid<Agrupacion> grid = new Grid<>(Agrupacion.class, false);
        grid.addColumn(Agrupacion::getNombre).setHeader("Nombre").setSortable(true);
        grid.addColumn(Agrupacion::getModalidad).setHeader("Modalidad").setSortable(true);
        grid.addColumn(Agrupacion::getAutorLetra).setHeader("Autor Letra");
        grid.addColumn(Agrupacion::getAutorMusica).setHeader("Autor Música");
        grid.addColumn(Agrupacion::getTipo).setHeader("Tipo");
        grid.addColumn(a -> a.getEdicion() != null ? a.getEdicion().getNombre() : "")
                .setHeader("Edición");

        grid.setItems(agrupacionService.findAll());
        grid.setSizeFull();

        add(header, subtitulo, grid);
    }
}