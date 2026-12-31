package es.uca.iw.decadicadi.jurado;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.persona.Persona;
import es.uca.iw.decadicadi.persona.PersonaService;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "jurado", layout = MainLayout.class)
@PageTitle("Jurado | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class JuradoView extends VerticalLayout {

    private final JuradoService servicio;
    private final PersonaService personas;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<EstadoJurado> estado = new ComboBox<>("Estado del jurado");
    private final DatePicker constitucion = new DatePicker("Fecha de constitución");
    private final Grid<MiembroJurado> tabla = new Grid<>(MiembroJurado.class, false);

    public JuradoView(JuradoService servicio, EdicionService ediciones,
            PersonaService personas) {
        this.servicio = servicio;
        this.personas = personas;

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        edicion.addValueChangeListener(e -> actualizar());
        estado.setItems(EstadoJurado.values());

        tabla.addColumn(m -> nombre(m.getPersona())).setHeader("Persona").setAutoWidth(true);
        tabla.addColumn(MiembroJurado::getCargo).setHeader("Cargo").setAutoWidth(true);
        tabla.addColumn(MiembroJurado::getFechaInicio).setHeader("Desde");
        tabla.addColumn(MiembroJurado::getFechaFin).setHeader("Hasta");
        tabla.addComponentColumn(m -> new Button("Editar", e -> abrir(m)));
        tabla.setEmptyStateText("Elige una edición y añade los miembros del jurado.");

        Button guardar = new Button("Guardar jurado", e -> intentar(() -> {
            servicio.actualizar(edicion.getValue().getAnio(), constitucion.getValue(),
                    estado.getValue());
            Notification.show("Jurado guardado");
        }));

        setSizeFull();
        add(new H1("Jurado"), edicion, estado, constitucion, guardar,
                new Button("Añadir miembro", e -> abrir(null)), tabla);
    }

    // miembro == null significa alta
    private void abrir(MiembroJurado miembro) {
        if (edicion.getValue() == null) {
            Notification.show("Selecciona una edición");
            return;
        }
        ComboBox<Persona> persona = new ComboBox<>("Persona");
        persona.setItemLabelGenerator(JuradoView::nombre);
        ComboBox<Cargo> cargo = new ComboBox<>("Cargo");
        cargo.setItems(Cargo.values());
        DatePicker inicio = new DatePicker("Desde");
        DatePicker fin = new DatePicker("Hasta (baja)");

        if (miembro == null) {
            persona.setItems(personas.listar());
        } else {
            persona.setItems(miembro.getPersona());
            persona.setValue(miembro.getPersona());
            persona.setReadOnly(true);
            cargo.setValue(miembro.getCargo());
            inicio.setValue(miembro.getFechaInicio());
            fin.setValue(miembro.getFechaFin());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(miembro == null ? "Nuevo miembro" : "Editar miembro");
        dialogo.add(new FormLayout(persona, cargo, inicio, fin));
        Button guardar = new Button("Guardar", e -> intentar(() -> {
            if (miembro == null) {
                servicio.incorporar(edicion.getValue().getAnio(),
                        persona.getValue() == null ? null : persona.getValue().getId(),
                        cargo.getValue(), inicio.getValue(), fin.getValue());
            } else {
                servicio.modificar(miembro.getId(), cargo.getValue(), inicio.getValue(),
                        fin.getValue());
            }
            dialogo.close();
            actualizar();
        }));
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void intentar(Runnable accion) {
        if (edicion.getValue() == null) {
            Notification.show("Selecciona una edición");
            return;
        }
        try {
            accion.run();
        } catch (JuradoException e) {
            Notification.show(e.getMessage());
        }
    }

    private void actualizar() {
        if (edicion.getValue() == null) {
            tabla.setItems(List.of());
            return;
        }
        Jurado jurado = servicio.obtener(edicion.getValue().getAnio());
        estado.setValue(jurado.getEstado());
        constitucion.setValue(jurado.getFechaConstitucion());
        tabla.setItems(servicio.listarMiembros(jurado.getId()));
    }

    private static String nombre(Persona persona) {
        return persona.getApellidos() + ", " + persona.getNombre();
    }
}
