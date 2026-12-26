package es.uca.iw.decadicadi.seguridad;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Iniciar sesión | DeCadiCadi")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm formulario = new LoginForm();

    public LoginView() {
        LoginI18n textos = new LoginI18n();
        textos.setForm(new LoginI18n.Form());
        textos.setErrorMessage(new LoginI18n.ErrorMessage());
        textos.getForm().setTitle("Iniciar sesión");
        textos.getForm().setUsername("Correo electrónico");
        textos.getForm().setPassword("Contraseña");
        textos.getForm().setSubmit("Entrar");
        textos.getErrorMessage().setTitle("No se ha podido iniciar sesión");
        textos.getErrorMessage().setMessage("Revisa el correo y la contraseña.");

        formulario.setI18n(textos);
        formulario.setAction("login");
        formulario.setForgotPasswordButtonVisible(false);

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        add(new H1("DeCadiCadi"), formulario, new Anchor("registro", "Crear una cuenta"));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        formulario.setError(
                event.getLocation().getQueryParameters().getParameters().containsKey("error"));
    }
}
