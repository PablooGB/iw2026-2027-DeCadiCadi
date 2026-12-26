package es.uca.iw.decadicadi.fase;

import java.time.format.DateTimeFormatter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.component.textfield.IntegerField;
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

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

        fases.addColumn(Fase::getOrden).setHeader("Orden");
        fases.addColumn(Fase::getNombre).setHeader("Fase");
        fases.addColumn(Fase::getFechaInicio).setHeader("Desde");
        fases.addColumn(Fase::getFechaFin).setHeader("Hasta");
        fases.addComponentColumn(fase -> new Button("Editar", e -> abrirFase(fase)));
        fases.setEmptyStateText("Elige una edición y añade sus fases.");
        fases.setAllRowsVisible(true);
        fases.asSingleSelect().addValueChangeListener(e -> {
            seleccionada = e.getValue();
            actualizarSesiones();
        });

        sesiones.addColumn(Sesion::getNombre).setHeader("Sesión");
        sesiones.addColumn(sesion -> FECHA.format(sesion.getFecha())).setHeader("Fecha");
        sesiones.addColumn(Sesion::getHoraInicio).setHeader("Inicio");
        sesiones.addColumn(Sesion::getHoraFin).setHeader("Fin");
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
        TextField nombre = new TextField("Nombre");
        IntegerField orden = new IntegerField("Orden");
        DatePicker desde = new DatePicker("Desde (opcional)");
        DatePicker hasta = new DatePicker("Hasta (opcional)");
        if (fase != null) {
            nombre.setValue(fase.getNombre());
            orden.setValue(fase.getOrden());
            desde.setValue(fase.getFechaInicio());
            hasta.setValue(fase.getFechaFin());
        }

        abrirDialogo(fase == null ? "Nueva fase" : "Editar fase",
                new FormLayout(nombre, orden, desde, hasta), () -> {
                    servicio.guardarFase(fase == null ? null : fase.getId(),
                            edicion.getValue().getAnio(), nombre.getValue(), orden.getValue(),
                            desde.getValue(), hasta.getValue());
                    actualizarFases();
                });
    }

    // sesion == null significa alta
    private void abrirSesion(Sesion sesion) {
        if (seleccionada == null) {
            Notification.show("Selecciona una fase");
            return;
        }
        TextField nombre = new TextField("Nombre");
        DatePicker fecha = new DatePicker("Fecha");
        TimePicker inicio = new TimePicker("Hora de inicio");
        TimePicker fin = new TimePicker("Hora de fin");
        TextField lugar = new TextField("Lugar (opcional)");
        lugar.setValue("Gran Teatro Falla");
        if (sesion != null) {
            nombre.setValue(sesion.getNombre());
            fecha.setValue(sesion.getFecha());
            inicio.setValue(sesion.getHoraInicio());
            fin.setValue(sesion.getHoraFin());
            lugar.setValue(sesion.getLugar() == null ? "" : sesion.getLugar());
        }

        abrirDialogo(sesion == null ? "Nueva sesión" : "Editar sesión",
                new FormLayout(nombre, fecha, inicio, fin, lugar), () -> {
                    servicio.guardarSesion(sesion == null ? null : sesion.getId(),
                            seleccionada.getId(), nombre.getValue(), fecha.getValue(),
                            inicio.getValue(), fin.getValue(), lugar.getValue());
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
