package es.uca.iw.decadicadi.sancion;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "sanciones", layout = MainLayout.class)
@PageTitle("Gestión de sanciones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class SancionesView extends VerticalLayout {

    private final SancionService servicio;
    private final Grid<Sancion> tabla = new Grid<>(Sancion.class, false);

    public SancionesView(SancionService servicio) {
        this.servicio = servicio;

        tabla.addColumn(s -> etiqueta(s.getAgrupacion())).setHeader("Agrupación")
                .setAutoWidth(true);
        tabla.addColumn(Sancion::getTipo).setHeader("Tipo");
        tabla.addColumn(Sancion::getDescripcion).setHeader("Motivo").setAutoWidth(true);
        tabla.addColumn(Sancion::getPuntosPenalizacion).setHeader("Puntos");
        tabla.addColumn(Sancion::getFechaImposicion).setHeader("Fecha");
        tabla.addColumn(Sancion::getEstado).setHeader("Estado");
        tabla.addComponentColumn(s -> new Button("Editar", click -> editar(s)));
        tabla.setEmptyStateText("No hay sanciones.");

        setSizeFull();
        add(new H1("Gestión de sanciones"),
                new Button("Nueva sanción", e -> editar(null)), tabla);
        actualizar();
    }

    // sancion == null significa alta
    private void editar(Sancion sancion) {
        ComboBox<Agrupacion> agrupacion = new ComboBox<>("Agrupación");
        agrupacion.setItems(servicio.listarAgrupaciones());
        agrupacion.setItemLabelGenerator(SancionesView::etiqueta);
        TextField tipo = new TextField("Tipo de sanción");
        TextArea descripcion = new TextArea("Motivo");
        BigDecimalField puntos = new BigDecimalField("Puntos de penalización (opcional)");
        DateTimePicker fecha = new DateTimePicker("Fecha de imposición");
        ComboBox<EstadoSancion> estado = new ComboBox<>("Estado");
        estado.setItems(EstadoSancion.values());
        estado.setValue(EstadoSancion.PENDIENTE);

        if (sancion != null) {
            agrupacion.getListDataView().getItems()
                    .filter(a -> a.getId().equals(sancion.getAgrupacion().getId()))
                    .findFirst().ifPresent(agrupacion::setValue);
            tipo.setValue(sancion.getTipo());
            descripcion.setValue(sancion.getDescripcion());
            puntos.setValue(sancion.getPuntosPenalizacion());
            fecha.setValue(sancion.getFechaImposicion());
            estado.setValue(sancion.getEstado());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(sancion == null ? "Nueva sanción" : "Editar sanción");
        dialogo.add(new FormLayout(agrupacion, tipo, descripcion, puntos, fecha, estado));
        Button guardar = new Button("Guardar", event -> {
            try {
                servicio.guardar(sancion == null ? null : sancion.getId(),
                        agrupacion.getValue() == null ? null : agrupacion.getValue().getId(),
                        tipo.getValue(), descripcion.getValue(), puntos.getValue(),
                        fecha.getValue(), estado.getValue());
                dialogo.close();
                actualizar();
                Notification.show("Guardado");
            } catch (SancionException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    static String etiqueta(Agrupacion agrupacion) {
        return agrupacion.getNombre() + " (" + agrupacion.getEdicion().getAnio() + ")";
    }

    private void actualizar() {
        tabla.setItems(servicio.listar());
    }
}
