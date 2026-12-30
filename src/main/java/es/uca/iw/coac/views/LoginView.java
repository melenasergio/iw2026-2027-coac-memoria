package es.uca.iw.coac.views;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import es.uca.iw.coac.views.publico.PortadaView;

@Route(value = "login", autoLayout = false)
@AnonymousAllowed
@PageTitle("Acceso | COAC Memoria")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final LoginForm login = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        LoginI18n es = new LoginI18n();
        es.setForm(new LoginI18n.Form());
        es.setErrorMessage(new LoginI18n.ErrorMessage());
        es.getErrorMessage().setUsername("Escribe tu usuario.");
        es.getErrorMessage().setPassword("Escribe tu contraseña.");
        es.getForm().setTitle("Área privada");
        es.getForm().setUsername("Usuario");
        es.getForm().setPassword("Contraseña");
        es.getForm().setSubmit("Entrar");
        es.getErrorMessage().setTitle("No se pudo acceder");
        es.getErrorMessage().setMessage("Comprueba el usuario y la contraseña.");
        login.setI18n(es);
        login.setForgotPasswordButtonVisible(false);
        login.setAction("login");
        add(new H1("COAC Memoria"), login, new RouterLink("Volver al concurso", PortadaView.class));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        login.setError(event.getLocation().getQueryParameters().getParameters().containsKey("error"));
    }
}
