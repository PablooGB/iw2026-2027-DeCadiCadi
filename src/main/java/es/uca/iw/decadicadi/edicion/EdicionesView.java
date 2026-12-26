package es.uca.iw.decadicadi.edicion;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "ediciones", layout = MainLayout.class)
@PageTitle("Ediciones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class EdicionesView extends VerticalLayout {

    private final EdicionService servicio;
    private final Grid<Edicion> tabla = new Grid<>(Edicion.class, false);

    public EdicionesView(EdicionService servicio) {
        this.servicio = servicio;

        tabla.addColumn(Edicion::getAnio).setHeader("Año");
        tabla.addColumn(Edicion::getDenominacion).setHeader("Denominación").setAutoWidth(true);
        tabla.addColumn(edicion -> texto(edicion.getEstado())).setHeader("Estado");
        tabla.addComponentColumn(edicion -> new Button("Editar", e -> abrir(edicion)));
        tabla.setEmptyStateText("Todavía no hay ediciones. Crea la primera con «Nueva edición».");

        setSizeFull();
        add(new H1("Ediciones"), new Button("Nueva edición", e -> abrir(null)), tabla);
        actualizarTabla();
    }

    // edicion == null significa alta
    private void abrir(Edicion edicion) {
        IntegerField anio = new IntegerField("Año");
        TextField denominacion = new TextField("Denominación");
        ComboBox<EstadoEdicion> estado = new ComboBox<>("Estado");
        estado.setItems(EstadoEdicion.values());
        estado.setItemLabelGenerator(EdicionesView::texto);
        estado.setValue(EstadoEdicion.EN_PREPARACION);

        if (edicion != null) {
            anio.setValue(edicion.getAnio());
            anio.setReadOnly(true);
            denominacion.setValue(edicion.getDenominacion());
            estado.setValue(edicion.getEstado());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(edicion == null ? "Nueva edición" : "Editar edición");
        dialogo.add(new FormLayout(anio, denominacion, estado));

        Button guardar = new Button("Guardar", event -> {
            try {
                if (edicion == null) {
                    servicio.crear(anio.getValue(), denominacion.getValue(), estado.getValue());
                } else {
                    servicio.actualizar(edicion.getAnio(), denominacion.getValue(),
                            estado.getValue());
                }
                dialogo.close();
                actualizarTabla();
                Notification.show("Edición guardada");
            } catch (EdicionException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private static String texto(EstadoEdicion estado) {
        return switch (estado) {
            case EN_PREPARACION -> "En preparación";
            case INSCRIPCION_ABIERTA -> "Inscripción abierta";
            case EN_CURSO -> "En curso";
            case FINALIZADA -> "Finalizada";
        };
    }

    private void actualizarTabla() {
        tabla.setItems(servicio.listar());
    }
}
