package es.uca.iw.decadicadi.modalidad;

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
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "modalidades", layout = MainLayout.class)
@PageTitle("Modalidades y reglas | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class ReglasView extends VerticalLayout {

    private final ReglaModalidadService servicio;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final Grid<ReglaModalidad> tabla = new Grid<>(ReglaModalidad.class, false);

    public ReglasView(ReglaModalidadService servicio, EdicionService ediciones) {
        this.servicio = servicio;

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        edicion.addValueChangeListener(e -> actualizarTabla());

        tabla.addColumn(r -> r.getModalidad().texto()).setHeader("Modalidad");
        tabla.addColumn(ReglaModalidad::getNombre).setHeader("Regla").setAutoWidth(true);
        tabla.addColumn(ReglaModalidad::getValor).setHeader("Valor");
        tabla.addColumn(ReglaModalidad::getTipoValor).setHeader("Tipo");
        tabla.addComponentColumn(r -> new Button("Editar", e -> abrir(r)));
        tabla.setEmptyStateText("Elige una edición y añade sus reglas.");

        setSizeFull();
        add(new H1("Modalidades y reglas"), edicion,
                new Button("Nueva regla", e -> abrir(null)), tabla);
    }

    private void abrir(ReglaModalidad regla) {
        if (edicion.getValue() == null) {
            Notification.show("Selecciona una edición");
            return;
        }
        ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);
        TextField nombre = new TextField("Nombre de la regla");
        TextField descripcion = new TextField("Descripción (opcional)");
        TextField valor = new TextField("Valor");
        valor.setHelperText("Booleano: true o false. Decimales con punto.");
        ComboBox<TipoValor> tipo = new ComboBox<>("Tipo de valor");
        tipo.setItems(TipoValor.values());
        tipo.setValue(TipoValor.NUMERICO);

        if (regla != null) {
            modalidad.setValue(regla.getModalidad());
            nombre.setValue(regla.getNombre());
            descripcion.setValue(
                    regla.getDescripcion() == null ? "" : regla.getDescripcion());
            valor.setValue(regla.getValor());
            tipo.setValue(regla.getTipoValor());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(regla == null ? "Nueva regla" : "Editar regla");
        dialogo.add(new FormLayout(modalidad, nombre, descripcion, valor, tipo));

        Button guardar = new Button("Guardar", event -> {
            try {
                servicio.guardar(regla == null ? null : regla.getId(),
                        edicion.getValue().getAnio(), modalidad.getValue(), nombre.getValue(),
                        descripcion.getValue(), valor.getValue(), tipo.getValue());
                dialogo.close();
                actualizarTabla();
                Notification.show("Regla guardada");
            } catch (ReglaException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void actualizarTabla() {
        Edicion actual = edicion.getValue();
        tabla.setItems(actual == null ? List.of() : servicio.listar(actual.getAnio()));
    }
}
