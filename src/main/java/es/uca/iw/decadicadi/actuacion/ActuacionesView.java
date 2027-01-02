
package es.uca.iw.decadicadi.actuacion;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import org.springframework.security.core.context.SecurityContextHolder;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.fase.Sesion;
import es.uca.iw.decadicadi.repertorio.Composicion;
import es.uca.iw.decadicadi.repertorio.RepertorioService;
import es.uca.iw.decadicadi.repertorio.VersionComposicion;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "actuaciones", layout = MainLayout.class)
@PageTitle("Actuaciones | DeCadiCadi")
@RolesAllowed({ "ADMINISTRADOR", "JURADO" })
public class ActuacionesView extends VerticalLayout {

    private final ActuacionService servicio;
    private final RepertorioService repertorios;
    private final boolean administrador;

    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Fase> fase = new ComboBox<>("Fase");
    private final ComboBox<Sesion> sesion = new ComboBox<>("Sesión");
    private final Grid<Actuacion> tabla = new Grid<>(Actuacion.class, false);

    public ActuacionesView(ActuacionService servicio, EdicionService ediciones,
            FaseService fases, RepertorioService repertorios) {
        this.servicio = servicio;
        this.repertorios = repertorios;

        administrador = SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        fase.setItemLabelGenerator(Fase::getNombre);
        sesion.setItemLabelGenerator(Sesion::getNombre);

        edicion.addValueChangeListener(e -> {
            fase.clear();
            sesion.clear();
            fase.setItems(e.getValue() == null
                    ? List.of() : fases.listarFases(e.getValue().getAnio()));
        });

        fase.addValueChangeListener(e -> {
            sesion.clear();
            sesion.setItems(e.getValue() == null
                    ? List.of() : fases.listarSesiones(e.getValue().getId()));
        });

        sesion.addValueChangeListener(e -> actualizar());

        tabla.addColumn(Actuacion::getOrden).setHeader("Orden");
        tabla.addColumn(a -> a.getAgrupacion().getNombre()).setHeader("Agrupación");
        tabla.addColumn(Actuacion::getHoraPrevista).setHeader("Prevista");
        tabla.addColumn(Actuacion::getHoraReal).setHeader("Real");
        tabla.addColumn(Actuacion::getEstado).setHeader("Estado");

        tabla.addComponentColumn(a -> {
            Button boton = new Button("Composiciones", e -> composiciones(a));
            return boton;
        });

        if (administrador) {
            tabla.addComponentColumn(a -> new Button("Editar", e -> editar(a)));
        }

        tabla.setEmptyStateText("Elige una sesión para consultar sus actuaciones.");

        setSizeFull();

        if (administrador) {
            add(new H1("Actuaciones"), edicion, fase, sesion,
                    new Button("Nueva actuación", e -> nueva()), tabla);
        } else {
            add(new H1("Actuaciones"), edicion, fase, sesion, tabla);
        }
    }

    private void nueva() {
        if (sesion.getValue() == null) {
            Notification.show("Selecciona una sesión");
            return;
        }

        ComboBox<Agrupacion> agrupacion = new ComboBox<>("Agrupación");
        agrupacion.setItems(servicio.agrupacionesDe(edicion.getValue().getAnio()));
        agrupacion.setItemLabelGenerator(Agrupacion::getNombre);

        IntegerField orden = new IntegerField("Orden");
        TimePicker prevista = new TimePicker("Hora prevista (opcional)");

        dialogo("Nueva actuación", new FormLayout(agrupacion, orden, prevista), () ->
                servicio.registrar(sesion.getValue().getId(),
                        agrupacion.getValue() == null ? null : agrupacion.getValue().getId(),
                        orden.getValue(), prevista.getValue()));
    }

    private void editar(Actuacion actuacion) {
        IntegerField orden = new IntegerField("Orden");
        orden.setValue(actuacion.getOrden());

        TimePicker prevista = new TimePicker("Hora prevista");
        prevista.setValue(actuacion.getHoraPrevista());

        TimePicker real = new TimePicker("Hora real");
        real.setValue(actuacion.getHoraReal());

        ComboBox<EstadoActuacion> estado = new ComboBox<>("Estado");
        estado.setItems(EstadoActuacion.values());
        estado.setValue(actuacion.getEstado());

        dialogo("Editar actuación", new FormLayout(orden, prevista, real, estado), () ->
                servicio.modificar(actuacion.getId(), orden.getValue(), prevista.getValue(),
                        real.getValue(), estado.getValue()));
    }

    private void composiciones(Actuacion actuacion) {
        Grid<Interpretacion> lista = new Grid<>(Interpretacion.class, false);

        lista.addColumn(Interpretacion::getOrden).setHeader("Orden");
        lista.addColumn(i -> i.getComposicion().getNombre()).setHeader("Composición");
        lista.addColumn(i -> i.getVersion().getNumero()).setHeader("Versión");
        lista.addColumn(Interpretacion::getObservaciones).setHeader("Observaciones");

        if (administrador) {
            lista.addComponentColumn(i -> new Button("Retirar", e -> {
                ConfirmDialog confirmacion = new ConfirmDialog();
                confirmacion.setHeader("Retirar composición");
                confirmacion.setText("Se quitará «" + i.getComposicion().getNombre()
                        + "» de esta actuación.");
                confirmacion.setCancelable(true);
                confirmacion.setCancelText("Cancelar");
                confirmacion.setConfirmText("Retirar");

                confirmacion.addConfirmListener(ok -> {
                    try {
                        servicio.retirar(actuacion.getId(), i.getComposicion().getId());
                        lista.setItems(servicio.interpretaciones(actuacion.getId()));
                    } catch (ActuacionException ex) {
                        Notification.show(ex.getMessage());
                    }
                });

                confirmacion.open();
            }));
        }

        lista.setAllRowsVisible(true);
        lista.setItems(servicio.interpretaciones(actuacion.getId()));

        Dialog ventana = new Dialog();
        ventana.setHeaderTitle("Composiciones de " + actuacion.getAgrupacion().getNombre());
        ventana.setWidth("40rem");
        ventana.add(lista);

        if (administrador) {
            ComboBox<Composicion> composicion = new ComboBox<>("Composición");
            composicion.setItems(
                    repertorios.listarComposiciones(actuacion.getAgrupacion().getId()));
            composicion.setItemLabelGenerator(Composicion::getNombre);

            ComboBox<VersionComposicion> version = new ComboBox<>("Versión");
            version.setItemLabelGenerator(v -> "Versión " + v.getNumero());

            composicion.addValueChangeListener(e -> {
                version.clear();
                version.setItems(e.getValue() == null
                        ? List.of() : repertorios.listarVersiones(e.getValue().getId()));
            });

            IntegerField orden = new IntegerField("Orden");
            TextField observaciones = new TextField("Observaciones");

            ventana.add(new FormLayout(composicion, version, orden, observaciones));

            Button guardar = new Button("Guardar composición", e -> {
                try {
                    servicio.interpretar(actuacion.getId(),
                            composicion.getValue() == null
                                    ? null : composicion.getValue().getId(),
                            version.getValue() == null ? null : version.getValue().getId(),
                            orden.getValue(), observaciones.getValue());

                    lista.setItems(servicio.interpretaciones(actuacion.getId()));
                    Notification.show("Composición guardada");
                } catch (ActuacionException ex) {
                    Notification.show(ex.getMessage());
                }
            });

            ventana.getFooter().add(guardar);
        }

        ventana.getFooter().add(new Button("Cerrar", e -> ventana.close()));
        ventana.open();
    }

    private void dialogo(String titulo, FormLayout formulario, Runnable accion) {
        Dialog ventana = new Dialog();
        ventana.setHeaderTitle(titulo);
        ventana.add(formulario);

        Button guardar = new Button("Guardar", e -> {
            try {
                accion.run();
                ventana.close();
                actualizar();
            } catch (ActuacionException ex) {
                Notification.show(ex.getMessage());
            }
        });

        ventana.getFooter().add(new Button("Cancelar", e -> ventana.close()), guardar);
        ventana.open();
    }

    private void actualizar() {
        tabla.setItems(sesion.getValue() == null
                ? List.of() : servicio.listar(sesion.getValue().getId()));
    }
}
