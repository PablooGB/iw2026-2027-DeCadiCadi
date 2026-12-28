package es.uca.iw.decadicadi.premio;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.entidad.Entidad;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "premios", layout = MainLayout.class)
@PageTitle("Premios | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class PremiosView extends VerticalLayout {

    private final PremioService servicio;
    private final Grid<Premio> tabla = new Grid<>(Premio.class, false);
    private final ComboBox<Agrupacion> filtro = new ComboBox<>("Filtrar por agrupación");

    public PremiosView(PremioService servicio) {
        this.servicio = servicio;

        filtro.setItems(servicio.listarAgrupaciones());
        filtro.setItemLabelGenerator(PremiosView::etiqueta);
        filtro.setClearButtonVisible(true);
        filtro.addValueChangeListener(e -> actualizar());

        tabla.addColumn(Premio::getNombre).setHeader("Nombre").setAutoWidth(true);
        tabla.addColumn(Premio::getTipo).setHeader("Tipo");
        tabla.addColumn(p -> etiqueta(p.getAgrupacion())).setHeader("Agrupación")
                .setAutoWidth(true);
        tabla.addColumn(p -> p.getEntidad() == null ? "" : p.getEntidad().getNombre())
                .setHeader("Entidad beneficiaria").setAutoWidth(true);
        tabla.addColumn(Premio::getFechaConcesion).setHeader("Fecha");
        tabla.addColumn(Premio::getImporte).setHeader("Importe (€)");
        tabla.addComponentColumn(p -> new Button("Editar", click -> editar(p)));
        tabla.setEmptyStateText("No hay premios.");

        setSizeFull();
        add(new H1("Premios"), new Button("Nuevo premio", e -> editar(null)), filtro, tabla);
        actualizar();
    }

    // premio == null significa alta
    private void editar(Premio premio) {
        ComboBox<Agrupacion> agrupacion = new ComboBox<>("Agrupación");
        agrupacion.setItems(servicio.listarAgrupaciones());
        agrupacion.setItemLabelGenerator(PremiosView::etiqueta);
        ComboBox<Entidad> entidad = new ComboBox<>("Entidad beneficiaria (opcional)");
        entidad.setItems(servicio.listarEntidades());
        entidad.setItemLabelGenerator(Entidad::getNombre);
        entidad.setClearButtonVisible(true);
        TextField nombre = new TextField("Nombre");
        TextField tipo = new TextField("Tipo de premio");
        TextField descripcion = new TextField("Descripción (opcional)");
        DatePicker fecha = new DatePicker("Fecha de concesión");
        BigDecimalField importe = new BigDecimalField("Importe en euros (opcional)");

        if (premio != null) {
            // Se busca por id: las listas traen otros objetos para los mismos datos
            agrupacion.getListDataView().getItems()
                    .filter(a -> a.getId().equals(premio.getAgrupacion().getId()))
                    .findFirst().ifPresent(agrupacion::setValue);
            if (premio.getEntidad() != null) {
                entidad.getListDataView().getItems()
                        .filter(e -> e.getId().equals(premio.getEntidad().getId()))
                        .findFirst().ifPresent(entidad::setValue);
            }
            nombre.setValue(premio.getNombre());
            tipo.setValue(premio.getTipo());
            descripcion.setValue(premio.getDescripcion() == null ? "" : premio.getDescripcion());
            fecha.setValue(premio.getFechaConcesion());
            importe.setValue(premio.getImporte());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(premio == null ? "Nuevo premio" : "Editar premio");
        dialogo.add(new FormLayout(agrupacion, entidad, nombre, tipo, descripcion, fecha,
                importe));
        Button guardar = new Button("Guardar", event -> {
            try {
                servicio.guardar(premio == null ? null : premio.getId(),
                        agrupacion.getValue() == null ? null : agrupacion.getValue().getId(),
                        entidad.getValue() == null ? null : entidad.getValue().getId(),
                        nombre.getValue(), descripcion.getValue(), tipo.getValue(),
                        fecha.getValue(), importe.getValue());
                dialogo.close();
                actualizar();
                Notification.show("Guardado");
            } catch (PremioException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private static String etiqueta(Agrupacion agrupacion) {
        return agrupacion.getNombre() + " (" + agrupacion.getEdicion().getAnio() + ")";
    }

    private void actualizar() {
        Agrupacion elegida = filtro.getValue();
        tabla.setItems(servicio.listar(elegida == null ? null : elegida.getId()));
    }
}
