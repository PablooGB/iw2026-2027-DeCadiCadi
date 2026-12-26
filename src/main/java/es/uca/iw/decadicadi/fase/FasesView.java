package es.uca.iw.decadicadi.fase;

import java.time.format.DateTimeFormatter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "fases", layout = MainLayout.class)
@PageTitle("Fases y sesiones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class FasesView extends VerticalLayout {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final FaseService servicio;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final Grid<Fase> fases = new Grid<>(Fase.class, false);
    private final Grid<Sesion> sesiones = new Grid<>(Sesion.class, false);
    private Fase seleccionada;

    public FasesView(FaseService servicio, EdicionService ediciones) {
        this.servicio = servicio;

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        edicion.addValueChangeListener(e -> actualizarFases());

        fases.addColumn(fase -> fase.getTipo().texto()).setHeader("Fase");
        fases.addComponentColumn(fase -> new Button("Editar", e -> abrirFase(fase)));
        fases.setEmptyStateText("Elige una edición y añade sus fases.");
        fases.setAllRowsVisible(true);
        fases.asSingleSelect().addValueChangeListener(e -> {
            seleccionada = e.getValue();
            actualizarSesiones();
        });

        sesiones.addColumn(sesion -> FECHA.format(sesion.getInicio())).setHeader("Fecha y hora");
        sesiones.addColumn(Sesion::getLugar).setHeader("Lugar");
        sesiones.addComponentColumn(sesion -> new Button("Editar", e -> abrirSesion(sesion)));
        sesiones.setEmptyStateText("Selecciona una fase para ver sus sesiones.");
        sesiones.setAllRowsVisible(true);

        add(new H1("Fases y sesiones"), edicion,
                new Button("Nueva fase", e -> abrirFase(null)), fases,
                new H2("Sesiones"),
                new Button("Nueva sesión", e -> abrirSesion(null)), sesiones);
    }

    // fase == null significa alta
    private void abrirFase(Fase fase) {
        if (edicion.getValue() == null) {
            Notification.show("Selecciona una edición");
            return;
        }
        ComboBox<TipoFase> tipo = new ComboBox<>("Tipo de fase");
        tipo.setItems(TipoFase.values());
        tipo.setItemLabelGenerator(TipoFase::texto);
        if (fase != null) {
            tipo.setValue(fase.getTipo());
        }

        abrirDialogo(fase == null ? "Nueva fase" : "Editar fase", new FormLayout(tipo), () -> {
            if (fase == null) {
                servicio.crearFase(edicion.getValue().getAnio(), tipo.getValue());
            } else {
                servicio.cambiarTipo(fase.getId(), tipo.getValue());
            }
            actualizarFases();
        });
    }

    // sesion == null significa alta
    private void abrirSesion(Sesion sesion) {
        if (seleccionada == null) {
            Notification.show("Selecciona una fase");
            return;
        }
        DateTimePicker inicio = new DateTimePicker("Fecha y hora");
        TextField lugar = new TextField("Lugar");
        lugar.setValue("Gran Teatro Falla");
        if (sesion != null) {
            inicio.setValue(sesion.getInicio());
            lugar.setValue(sesion.getLugar());
        }

        abrirDialogo(sesion == null ? "Nueva sesión" : "Editar sesión",
                new FormLayout(inicio, lugar), () -> {
                    if (sesion == null) {
                        servicio.crearSesion(seleccionada.getId(), inicio.getValue(),
                                lugar.getValue());
                    } else {
                        servicio.actualizarSesion(sesion.getId(), inicio.getValue(),
                                lugar.getValue());
                    }
                    actualizarSesiones();
                });
    }

    private void abrirDialogo(String titulo, FormLayout formulario, Runnable accion) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(titulo);
        dialogo.add(formulario);
        Button guardar = new Button("Guardar", event -> {
            try {
                accion.run();
                dialogo.close();
                Notification.show("Guardado");
            } catch (FaseException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void actualizarFases() {
        seleccionada = null;
        fases.deselectAll();
        Edicion actual = edicion.getValue();
        fases.setItems(actual == null ? java.util.List.of() : servicio.listarFases(actual.getAnio()));
        actualizarSesiones();
    }

    private void actualizarSesiones() {
        sesiones.setItems(seleccionada == null
                ? java.util.List.of()
                : servicio.listarSesiones(seleccionada.getId()));
    }
}
