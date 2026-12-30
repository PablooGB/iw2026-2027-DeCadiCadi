
package es.uca.iw.decadicadi.persona;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "gestion-personas", layout = MainLayout.class)
@PageTitle("Personas | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class PersonasView extends VerticalLayout {

    private final PersonaService servicio;
    private final Grid<Persona> tabla = new Grid<>(Persona.class, false);

    public PersonasView(PersonaService servicio) {
        this.servicio = servicio;

        tabla.addColumn(Persona::getNombre)
                .setHeader("Nombre")
                .setAutoWidth(true);

        tabla.addColumn(Persona::getApellidos)
                .setHeader("Apellidos")
                .setAutoWidth(true);

        tabla.addColumn(p -> p.getDocumentoIdentidad() == null
                        ? "-" : p.getDocumentoIdentidad())
                .setHeader("Documento de identidad")
                .setAutoWidth(true);

        tabla.addColumn(p -> p.getEmail() == null
                        ? "-" : p.getEmail())
                .setHeader("Email")
                .setAutoWidth(true);

        tabla.addComponentColumn(p ->
                new Button("Editar", e -> abrir(p)));

        tabla.setEmptyStateText("No hay personas registradas.");

        setSizeFull();

        add(
                new H1("Gestión de personas"),
                new Button("Nueva persona", e -> abrir(null)),
                tabla
        );

        actualizarTabla();
    }

    private void abrir(Persona persona) {

        TextField nombre = new TextField("Nombre");
        nombre.setMaxLength(100);
        nombre.setRequired(true);

        TextField apellidos = new TextField("Apellidos");
        apellidos.setMaxLength(150);
        apellidos.setRequired(true);

        TextField documento = new TextField("Documento de identidad");
        documento.setMaxLength(20);

        EmailField email = new EmailField("Email");
        email.setMaxLength(150);

        if (persona != null) {
            nombre.setValue(persona.getNombre());
            apellidos.setValue(persona.getApellidos());

            if (persona.getDocumentoIdentidad() != null) {
                documento.setValue(persona.getDocumentoIdentidad());
            }

            if (persona.getEmail() != null) {
                email.setValue(persona.getEmail());
            }
        }

        Dialog dialogo = new Dialog();

        dialogo.setHeaderTitle(
                persona == null ? "Nueva persona" : "Editar persona"
        );

        dialogo.add(new FormLayout(
                nombre, apellidos, documento, email
        ));

        Button guardar = new Button("Guardar", event -> {

            if (nombre.isEmpty() || apellidos.isEmpty()
                    || email.isInvalid()) {
                Notification.show(
                        "Revisa los campos obligatorios y el email"
                );
                return;
            }

            try {
                servicio.guardar(
                        persona == null ? null : persona.getId(),
                        nombre.getValue(),
                        apellidos.getValue(),
                        documento.getValue(),
                        email.getValue()
                );

                dialogo.close();
                actualizarTabla();

                Notification.show("Persona guardada correctamente");

            } catch (PersonaException e) {
                Notification.show(e.getMessage());
            }
        });

        dialogo.getFooter().add(
                new Button("Cancelar", e -> dialogo.close()),
                guardar
        );

        dialogo.open();
    }

    private void actualizarTabla() {
        tabla.setItems(servicio.listar());
    }
}
