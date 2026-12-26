package es.uca.iw.decadicadi.modalidad;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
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
        tabla.addColumn(ReglaModalidad::getMinComponentes).setHeader("Mínimo");
        tabla.addColumn(ReglaModalidad::getMaxComponentes).setHeader("Máximo");
        tabla.addColumn(ReglaModalidad::getMaxFigurantes).setHeader("Figurantes");
        tabla.addColumn(r -> r.isConCuartos() ? "Sí" : "No").setHeader("Cuartos");
        tabla.addComponentColumn(r -> new Button("Editar", e -> abrir(r)));
        tabla.setEmptyStateText("Elige una edición y configura sus modalidades.");

        setSizeFull();
        add(new H1("Modalidades y reglas"), edicion,
                new Button("Configurar modalidad", e -> abrir(null)), tabla);
    }

    private void abrir(ReglaModalidad regla) {
        if (edicion.getValue() == null) {
            Notification.show("Selecciona una edición");
            return;
        }
        ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);
        IntegerField min = new IntegerField("Mínimo de componentes");
        IntegerField max = new IntegerField("Máximo de componentes");
        IntegerField figurantes = new IntegerField("Máximo de figurantes");
        figurantes.setValue(0);
        Checkbox cuartos = new Checkbox("Pasa por cuartos");

        if (regla != null) {
            modalidad.setValue(regla.getModalidad());
            modalidad.setReadOnly(true);
            min.setValue(regla.getMinComponentes());
            max.setValue(regla.getMaxComponentes());
            figurantes.setValue(regla.getMaxFigurantes());
            cuartos.setValue(regla.isConCuartos());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Reglas de la modalidad");
        dialogo.add(new FormLayout(modalidad, min, max, figurantes, cuartos));

        Button guardar = new Button("Guardar", event -> {
            // En un alta no se debe sobrescribir una regla ya configurada
            boolean repetida = regla == null && servicio.listar(edicion.getValue().getAnio())
                    .stream().anyMatch(r -> r.getModalidad() == modalidad.getValue());
            if (repetida) {
                Notification.show("Esa modalidad ya está configurada: usa Editar");
                return;
            }
            try {
                servicio.configurar(edicion.getValue().getAnio(), modalidad.getValue(),
                        min.getValue(), max.getValue(), figurantes.getValue(), cuartos.getValue());
                dialogo.close();
                actualizarTabla();
                Notification.show("Reglas guardadas");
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
