package es.uca.iw.decadicadi.usuario;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("registro")
@PageTitle("Registro | DeCadiCadi")
@AnonymousAllowed
public class RegistroView extends VerticalLayout {

    public RegistroView(UsuarioService servicio) {
        TextField nombre = new TextField("Nombre");
        EmailField email = new EmailField("Correo electrónico");
        PasswordField password = new PasswordField("Contraseña");
        password.setHelperText("Mínimo 8 caracteres");
        PasswordField repetida = new PasswordField("Repite la contraseña");

        Button crear = new Button("Crear cuenta", event -> {
            if (!password.getValue().equals(repetida.getValue())) {
                Notification.show("Las contraseñas no coinciden");
                return;
            }
            try {
                servicio.registrar(nombre.getValue(), email.getValue(), password.getValue());
                Notification.show("Cuenta creada. Ya puedes iniciar sesión.");
                getUI().ifPresent(ui -> ui.navigate("login"));
            } catch (UsuarioException e) {
                Notification.show(e.getMessage());
            }
        });

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        add(new H1("Crear cuenta"), nombre, email, password, repetida, crear,
                new Anchor("login", "Ya tengo cuenta"));
    }
}
