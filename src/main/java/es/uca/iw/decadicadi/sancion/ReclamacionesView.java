package es.uca.iw.decadicadi.sancion;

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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;

import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "reclamaciones", layout = MainLayout.class)
@PageTitle("Reclamaciones | DeCadiCadi")
@RolesAllowed({ "ADMINISTRADOR", "REPRESENTANTE" })
public class ReclamacionesView extends VerticalLayout {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ReclamacionService servicio;
    private final boolean admin;
    private final Grid<Reclamacion> tabla = new Grid<>(Reclamacion.class, false);

    public ReclamacionesView(ReclamacionService servicio,
            AuthenticationContext autenticacion) {
        this.servicio = servicio;
        this.admin = autenticacion.hasRole("ADMINISTRADOR");

        tabla.addColumn(r -> SancionesView.etiqueta(r.getSancion().getAgrupacion()))
                .setHeader("Agrupación").setAutoWidth(true);
        tabla.addColumn(r -> r.getSancion().getTipo()).setHeader("Sanción");
        tabla.addColumn(r -> FECHA.format(r.getFechaPresentacion())).setHeader("Presentada");
        tabla.addColumn(Reclamacion::getEstado).setHeader("Estado");
        if (admin) {
            tabla.addColumn(r -> r.getReclamante().getEmail()).setHeader("Reclamante")
                    .setAutoWidth(true);
        }
        tabla.addComponentColumn(r -> new Button("Ver", e -> ver(r)));
        tabla.setEmptyStateText("No hay reclamaciones.");

        setSizeFull();
        add(new H1("Reclamaciones"));
        if (!admin) {
            add(new Button("Nueva reclamación", e -> nueva()));
        }
        add(tabla);
        actualizar();
    }

    private void nueva() {
        ComboBox<Sancion> sancion = new ComboBox<>("Sanción");
        sancion.setItems(servicio.reclamables());
        sancion.setItemLabelGenerator(s -> SancionesView.etiqueta(s.getAgrupacion())
                + " - " + s.getTipo());
        sancion.setHelperText("Hace falta estar autorizado en una entidad");
        TextArea motivo = new TextArea("Motivo");

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Nueva reclamación");
        dialogo.add(new VerticalLayout(sancion, motivo));
        Button presentar = new Button("Presentar", e -> ejecutar(dialogo,
                () -> servicio.presentar(
                        sancion.getValue() == null ? null : sancion.getValue().getId(),
                        motivo.getValue())));
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), presentar);
        dialogo.open();
    }

    private void ver(Reclamacion reclamacion) {
        Grid<HistorialReclamacion> pasos = new Grid<>(HistorialReclamacion.class, false);
        pasos.addColumn(h -> FECHA.format(h.getFecha())).setHeader("Fecha");
        pasos.addColumn(h -> h.getUsuario().getNombre()).setHeader("Quién");
        pasos.addColumn(HistorialReclamacion::getAccion).setHeader("Acción").setAutoWidth(true);
        pasos.addColumn(HistorialReclamacion::getEstadoNuevo).setHeader("Estado");
        pasos.addColumn(HistorialReclamacion::getObservaciones).setHeader("Texto")
                .setAutoWidth(true);
        pasos.setItems(servicio.historial(reclamacion.getId()));

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Reclamación");
        dialogo.setWidth("900px");
        dialogo.add(new Paragraph("Motivo: " + reclamacion.getMotivo()), pasos);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));

        if (!reclamacion.getEstado().resuelta()) {
            TextArea texto = new TextArea(admin ? "Mensaje o resolución" : "Mensaje");
            texto.setWidthFull();
            dialogo.add(texto);
            Long id = reclamacion.getId();
            dialogo.getFooter().add(new Button("Enviar mensaje",
                    e -> ejecutar(dialogo, () -> servicio.comunicar(id, texto.getValue()))));
            if (admin) {
                dialogo.getFooter().add(
                        new Button("En revisión",
                                e -> ejecutar(dialogo, () -> servicio.revisar(id))),
                        new Button("Aceptar", e -> ejecutar(dialogo,
                                () -> servicio.resolver(id, true, texto.getValue()))),
                        new Button("Rechazar", e -> ejecutar(dialogo,
                                () -> servicio.resolver(id, false, texto.getValue()))));
            }
        }
        dialogo.open();
    }

    private void ejecutar(Dialog dialogo, Runnable accion) {
        try {
            accion.run();
            dialogo.close();
            actualizar();
            Notification.show("Guardado");
        } catch (SancionException e) {
            Notification.show(e.getMessage());
        }
    }

    private void actualizar() {
        tabla.setItems(admin ? servicio.listar() : servicio.mias());
    }
}
