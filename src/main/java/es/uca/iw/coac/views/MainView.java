package es.uca.iw.coac.views;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.service.AgrupacionService;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Agrupaciones | COAC Memoria")
public class MainView extends VerticalLayout {

    public MainView(AgrupacionService agrupacionService) {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 subtitulo = new H2("Agrupaciones registradas");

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

        add(subtitulo, grid);
    }
}