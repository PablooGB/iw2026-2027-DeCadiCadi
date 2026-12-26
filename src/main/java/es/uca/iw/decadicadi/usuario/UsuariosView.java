package es.uca.iw.decadicadi.usuario;

import java.util.stream.Collectors;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "usuarios", layout = MainLayout.class)
@PageTitle("Usuarios | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class UsuariosView extends VerticalLayout {

    private final UsuarioService servicio;
    private final Grid<Usuario> tabla = new Grid<>(Usuario.class, false);

    public UsuariosView(UsuarioService servicio) {
        this.servicio = servicio;

        tabla.addColumn(Usuario::getNombre).setHeader("Nombre");
        tabla.addColumn(Usuario::getEmail).setHeader("Correo").setAutoWidth(true);
        tabla.addColumn(usuario -> usuario.getRoles().stream()
                .map(rol -> rol.getNombre().name())
                .sorted()
                .collect(Collectors.joining(", ")))
                .setHeader("Roles").setAutoWidth(true);
        tabla.addColumn(usuario -> usuario.isActivo() ? "Activo" : "Desactivado")
                .setHeader("Estado");
        tabla.addComponentColumn(usuario -> new Button("Editar", e -> abrir(usuario)));

        setSizeFull();
        add(new H1("Usuarios"), new Button("Nuevo usuario", e -> abrir(null)), tabla);
        actualizarTabla();
    }

    // usuario == null significa alta
    private void abrir(Usuario usuario) {
        TextField nombre = new TextField("Nombre");
        EmailField email = new EmailField("Correo electrónico");
        PasswordField password = new PasswordField("Contraseña");
        CheckboxGroup<NombreRol> roles = new CheckboxGroup<>();
        roles.setLabel("Roles");
        roles.setItems(NombreRol.values());
        Checkbox activo = new Checkbox("Cuenta activa", true);

        if (usuario != null) {
            nombre.setValue(usuario.getNombre());
            email.setValue(usuario.getEmail());
            password.setHelperText("Déjala vacía para no cambiarla");
            roles.setValue(usuario.getRoles().stream()
                    .map(Rol::getNombre)
                    .collect(Collectors.toSet()));
            activo.setValue(usuario.isActivo());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(usuario == null ? "Nuevo usuario" : "Editar usuario");
        FormLayout formulario = new FormLayout(nombre, email, password, roles);
        if (usuario != null) {
            formulario.add(activo);
        }
        dialogo.add(formulario);

        Button guardar = new Button("Guardar", event -> {
            try {
                if (usuario == null) {
                    servicio.crear(nombre.getValue(), email.getValue(),
                            password.getValue(), roles.getValue());
                } else {
                    servicio.actualizar(usuario.getId(), nombre.getValue(), email.getValue(),
                            password.getValue(), roles.getValue(), activo.getValue());
                }
                dialogo.close();
                actualizarTabla();
                Notification.show("Usuario guardado");
            } catch (UsuarioException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void actualizarTabla() {
        tabla.setItems(servicio.listar());
    }
}
