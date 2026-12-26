package es.uca.iw.decadicadi.clasificacion;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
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

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.modalidad.TipoValor;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "parametros", layout = MainLayout.class)
@PageTitle("Parámetros de clasificación | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class ParametrosView extends VerticalLayout {

    private final ParametroService servicio;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Fase> fase = new ComboBox<>("Fase");
    private final Grid<ParametroClasificacion> tabla =
            new Grid<>(ParametroClasificacion.class, false);

    public ParametrosView(ParametroService servicio, EdicionService ediciones,
            FaseService fases) {
        this.servicio = servicio;

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        fase.setItemLabelGenerator(Fase::getNombre);
        edicion.addValueChangeListener(e -> {
            fase.clear();
            fase.setItems(e.getValue() == null
                    ? List.of() : fases.listarFases(e.getValue().getAnio()));
        });
        fase.addValueChangeListener(e -> actualizarTabla());

        tabla.addColumn(ParametroClasificacion::getNombre).setHeader("Parámetro");
        tabla.addColumn(ParametroClasificacion::getValor).setHeader("Valor");
        tabla.addColumn(ParametroClasificacion::getTipoValor).setHeader("Tipo");
        tabla.addColumn(ParametroClasificacion::getDescripcion).setHeader("Descripción");
        tabla.addComponentColumn(p -> new Button("Editar", e -> abrir(p)));
        tabla.setEmptyStateText("Elige una fase y añade sus parámetros.");

        setSizeFull();
        add(new H1("Parámetros de clasificación"), edicion, fase,
                new Button("Nuevo parámetro", e -> abrir(null)), tabla);
    }

    private void abrir(ParametroClasificacion parametro) {
        if (fase.getValue() == null) {
            Notification.show("Selecciona una fase");
            return;
        }
        TextField nombre = new TextField("Nombre");
        TextField descripcion = new TextField("Descripción (opcional)");
        BigDecimalField valor = new BigDecimalField("Valor");
        valor.setHelperText("Booleano: 0 es no y 1 es sí");
        ComboBox<TipoValor> tipo = new ComboBox<>("Tipo de valor");
        tipo.setItems(TipoValor.NUMERICO, TipoValor.PORCENTAJE, TipoValor.BOOLEANO);
        tipo.setValue(TipoValor.NUMERICO);

        if (parametro != null) {
            nombre.setValue(parametro.getNombre());
            descripcion.setValue(
                    parametro.getDescripcion() == null ? "" : parametro.getDescripcion());
            valor.setValue(parametro.getValor());
            tipo.setValue(parametro.getTipoValor());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(parametro == null ? "Nuevo parámetro" : "Editar parámetro");
        dialogo.add(new FormLayout(nombre, descripcion, valor, tipo));

        Button guardar = new Button("Guardar", event -> {
            try {
                servicio.guardar(parametro == null ? null : parametro.getId(),
                        fase.getValue().getId(), nombre.getValue(), descripcion.getValue(),
                        valor.getValue(), tipo.getValue());
                dialogo.close();
                actualizarTabla();
                Notification.show("Parámetro guardado");
            } catch (ParametroException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void actualizarTabla() {
        tabla.setItems(fase.getValue() == null
                ? List.of() : servicio.listar(fase.getValue().getId()));
    }
}
