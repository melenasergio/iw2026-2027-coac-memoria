package es.uca.iw.coac.views.admin;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.router.*;
import es.uca.iw.coac.domain.Rol;
import es.uca.iw.coac.service.UsuarioService;
import es.uca.iw.coac.service.UsuarioService.Cuenta;
import es.uca.iw.coac.views.MainLayout;
import jakarta.annotation.security.RolesAllowed;
import static es.uca.iw.coac.views.Interfaz.*;

@Route(value = "usuarios", layout = MainLayout.class)
@PageTitle("Usuarios | COAC Memoria")
@RolesAllowed("ADMIN")
public class UsuariosView extends Main {
    public UsuariosView(UsuarioService servicio) {
        addClassName("pagina");
        Grid<Cuenta> tabla = new Grid<>(Cuenta.class, false);
        tabla.addColumn(Cuenta::usuario).setHeader("Usuario").setAutoWidth(true);
        tabla.addColumn(Cuenta::nombre).setHeader("Nombre").setAutoWidth(true);
        tabla.addColumn(c -> etiqueta(c.rol())).setHeader("Perfil").setAutoWidth(true);
        tabla.setItems(servicio.listar());
        TextField login = campo("Usuario");
        login.setMaxLength(50);
        TextField nombre = campo("Nombre");
        PasswordField clave = new PasswordField("Contraseña inicial");
        clave.setHelperText("Mínimo 12 caracteres");
        ComboBox<Rol> rol = new ComboBox<>("Perfil");
        rol.setItems(Rol.values());
        rol.setItemLabelGenerator(r -> etiqueta(r));
        add(new H1("Cuentas de usuario"), new FormLayout(login, nombre, rol, clave),
                principal("Crear cuenta", () -> {
                    servicio.crear(login.getValue(), nombre.getValue(), rol.getValue(), clave.getValue());
                    tabla.setItems(servicio.listar());
                    login.clear();
                    nombre.clear();
                    clave.clear();
                    rol.clear();
                    Notification.show("Cuenta creada.");
                }), tabla);
    }
}
