package es.uca.iw.decadicadi.inscripcion;

import java.time.format.DateTimeFormatter;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;

import es.uca.iw.decadicadi.entidad.Entidad;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "inscripciones", layout = MainLayout.class)
@PageTitle("Inscripciones | DeCadiCadi")
@RolesAllowed({ "ADMINISTRADOR", "REPRESENTANTE" })
public class InscripcionesView extends VerticalLayout {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final InscripcionService servicio;
    private final boolean admin;
    private final Grid<Inscripcion> tabla = new Grid<>(Inscripcion.class, false);

    public InscripcionesView(InscripcionService servicio,
            AuthenticationContext autenticacion) {
        this.servicio = servicio;
        this.admin = autenticacion.hasRole("ADMINISTRADOR");

        tabla.addColumn(i -> i.getAgrupacion().getNombre())
                .setHeader("Agrupación").setAutoWidth(true);
        tabla.addColumn(i -> i.getAgrupacion().getModalidad().texto()).setHeader("Modalidad");
        tabla.addColumn(i -> i.getAgrupacion().getEdicion().getAnio()).setHeader("Año");
        tabla.addColumn(i -> i.getEntidad().getNombre()).setHeader("Entidad").setAutoWidth(true);
        tabla.addColumn(i -> i.getEstado().texto()).setHeader("Estado");
        tabla.addComponentColumn(i -> new Button("Ver", e -> ver(i)));
        tabla.setEmptyStateText("No hay inscripciones.");

        setSizeFull();
        add(new H1("Inscripciones"));
        if (!admin) {
            add(new Button("Nueva inscripción", e -> nueva()));
        }
        add(tabla);
        actualizar();
    }

    private void nueva() {
        ComboBox<Entidad> entidad = new ComboBox<>("Entidad");
        entidad.setItems(servicio.misEntidades());
        entidad.setItemLabelGenerator(Entidad::getNombre);
        ComboBox<Integer> anio = new ComboBox<>("Edición");
        anio.setItems(servicio.edicionesAbiertas());
        anio.setHelperText("Solo ediciones con la inscripción abierta");
        TextField nombre = new TextField("Nombre de la agrupación");
        ComboBox<Modalidad> modalidad = modalidades();

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Nueva inscripción");
        dialogo.add(new VerticalLayout(entidad, anio, nombre, modalidad));
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()),
                new Button("Presentar", e -> ejecutar(dialogo, () -> servicio.presentar(
                        entidad.getValue() == null ? null : entidad.getValue().getId(),
                        anio.getValue(), nombre.getValue(), modalidad.getValue()))));
        dialogo.open();
    }

    private void ver(Inscripcion inscripcion) {
        Long id = inscripcion.getId();
        Grid<HistorialInscripcion> pasos = new Grid<>(HistorialInscripcion.class, false);
        pasos.addColumn(h -> FECHA.format(h.getFecha())).setHeader("Fecha");
        pasos.addColumn(h -> h.getUsuario().getNombre()).setHeader("Quién");
        pasos.addColumn(HistorialInscripcion::getAccion).setHeader("Acción").setAutoWidth(true);
        pasos.addColumn(HistorialInscripcion::getDatosAnteriores).setHeader("Antes");
        pasos.addColumn(HistorialInscripcion::getDatosNuevos).setHeader("Después")
                .setAutoWidth(true);
        pasos.setItems(servicio.historial(id));

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(inscripcion.getAgrupacion().getNombre());
        dialogo.setWidth("900px");
        if (inscripcion.getMotivoRechazo() != null) {
            dialogo.add(new Paragraph("Motivo del rechazo: " + inscripcion.getMotivoRechazo()));
        }
        dialogo.add(pasos);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));

        EstadoInscripcion estado = inscripcion.getEstado();
        if (admin) {
            if (estado == EstadoInscripcion.PENDIENTE) {
                TextArea motivo = new TextArea("Motivo (solo para rechazar)");
                motivo.setWidthFull();
                dialogo.add(motivo);
                dialogo.getFooter().add(
                        new Button("Validar",
                                e -> ejecutar(dialogo, () -> servicio.validar(id))),
                        new Button("Rechazar", e -> ejecutar(dialogo,
                                () -> servicio.rechazar(id, motivo.getValue()))));
            }
            if (estado != EstadoInscripcion.EN_CORRECCION) {
                dialogo.getFooter().add(new Button("Permitir corrección",
                        e -> ejecutar(dialogo, () -> servicio.habilitarCorreccion(id))));
            }
        } else if (estado == EstadoInscripcion.EN_CORRECCION) {
            TextField nombre = new TextField("Nombre de la agrupación");
            nombre.setValue(inscripcion.getAgrupacion().getNombre());
            ComboBox<Modalidad> modalidad = modalidades();
            modalidad.setValue(inscripcion.getAgrupacion().getModalidad());
            dialogo.add(new VerticalLayout(nombre, modalidad));
            dialogo.getFooter().add(new Button("Reenviar", e -> ejecutar(dialogo,
                    () -> servicio.corregir(id, nombre.getValue(), modalidad.getValue()))));
        }
        dialogo.open();
    }

    private static ComboBox<Modalidad> modalidades() {
        ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);
        return modalidad;
    }

    private void ejecutar(Dialog dialogo, Runnable accion) {
        try {
            accion.run();
            dialogo.close();
            actualizar();
            Notification.show("Guardado");
        } catch (InscripcionException e) {
            Notification.show(e.getMessage());
        }
    }

    private void actualizar() {
        tabla.setItems(admin ? servicio.listar() : servicio.mias());
    }
}
