
package es.uca.iw.decadicadi.agrupacion;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "gestion-agrupaciones", layout = MainLayout.class)
@PageTitle("Agrupaciones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class AgrupacionesView extends VerticalLayout {

    private final AgrupacionService servicio;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final Grid<Agrupacion> tabla = new Grid<>(Agrupacion.class, false);

    public AgrupacionesView(AgrupacionService servicio, EdicionService ediciones) {
        this.servicio = servicio;

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        edicion.addValueChangeListener(e -> actualizarTabla());

        tabla.addColumn(Agrupacion::getNombre)
                .setHeader("Nombre")
                .setAutoWidth(true);

        tabla.addColumn(a -> a.getModalidad().texto())
                .setHeader("Modalidad")
                .setAutoWidth(true);

        tabla.addComponentColumn(a -> new Button("Editar", e -> abrir(a)));

        tabla.setEmptyStateText("Elige una edición para consultar sus agrupaciones.");

        setSizeFull();

        add(
                new H1("Gestión de agrupaciones"),
                edicion,
                new Button("Nueva agrupación", e -> abrir(null)),
                tabla
        );
    }

    private void abrir(Agrupacion agrupacion) {
        if (edicion.getValue() == null) {
            Notification.show("Selecciona una edición");
            return;
        }

        TextField nombre = new TextField("Nombre de la agrupación");
        nombre.setMaxLength(150);

        ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);

        if (agrupacion != null) {
            nombre.setValue(agrupacion.getNombre());
            modalidad.setValue(agrupacion.getModalidad());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(
                agrupacion == null ? "Nueva agrupación" : "Editar agrupación"
        );

        dialogo.add(new FormLayout(nombre, modalidad));

        Button guardar = new Button("Guardar", event -> {
            try {
                servicio.guardar(
                        agrupacion == null ? null : agrupacion.getId(),
                        edicion.getValue().getAnio(),
                        nombre.getValue(),
                        modalidad.getValue()
                );

                dialogo.close();
                actualizarTabla();
                Notification.show("Agrupación guardada correctamente");

            } catch (AgrupacionException e) {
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
        Edicion actual = edicion.getValue();

        tabla.setItems(
                actual == null ? List.of() : servicio.listar(actual.getAnio())
        );
    }
}
