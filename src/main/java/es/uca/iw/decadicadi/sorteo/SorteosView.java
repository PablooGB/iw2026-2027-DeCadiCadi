package es.uca.iw.decadicadi.sorteo;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "sorteos", layout = MainLayout.class)
@PageTitle("Sorteos | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class SorteosView extends VerticalLayout {

    private final SorteoService servicio;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Fase> fase = new ComboBox<>("Fase");
    private final ComboBox<Agrupacion> agrupacion = new ComboBox<>("Agrupación");
    private final Grid<Sorteo> sorteos = new Grid<>(Sorteo.class, false);
    private final Grid<AgrupacionSorteo> participantes =
            new Grid<>(AgrupacionSorteo.class, false);
    private final Grid<CabezaSerie> cabezas = new Grid<>(CabezaSerie.class, false);

    public SorteosView(SorteoService servicio, EdicionService ediciones, FaseService fases) {
        this.servicio = servicio;
        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        fase.setItemLabelGenerator(Fase::getNombre);
        agrupacion.setItemLabelGenerator(Agrupacion::getNombre);
        edicion.addValueChangeListener(e -> {
            fase.clear();
            fase.setItems(e.getValue() == null
                    ? List.of() : fases.listarFases(e.getValue().getAnio()));
            agrupacion.setItems(e.getValue() == null
                    ? List.of() : servicio.agrupacionesDe(e.getValue().getAnio()));
        });
        fase.addValueChangeListener(e -> actualizar());

        sorteos.addColumn(Sorteo::getFecha).setHeader("Fecha");
        sorteos.addColumn(Sorteo::getDescripcion).setHeader("Descripción");
        sorteos.addColumn(Sorteo::getEstado).setHeader("Estado");
        sorteos.addComponentColumn(s -> new Button("Editar", e -> editar(s)));
        sorteos.setAllRowsVisible(true);
        sorteos.asSingleSelect().addValueChangeListener(e -> actualizarParticipantes());

        participantes.addColumn(AgrupacionSorteo::getOrden).setHeader("Orden");
        participantes.addColumn(p -> p.getAgrupacion().getNombre()).setHeader("Agrupación");
        participantes.addComponentColumn(p -> new Button("Retirar", e -> intentar(() ->
                servicio.retirar(elegido().getId(), p.getAgrupacion().getId()))));
        participantes.setAllRowsVisible(true);

        cabezas.addColumn(c -> c.getAgrupacion().getNombre()).setHeader("Cabeza de serie");
        cabezas.addColumn(c -> c.isRenuncia() ? "RENUNCIA" : c.getEstado().name())
                .setHeader("Estado");
        cabezas.addColumn(c -> c.getValidador() == null ? "" : c.getValidador().getEmail())
                .setHeader("Resuelta por");
        cabezas.addColumn(CabezaSerie::getFechaValidacion).setHeader("Cuándo");
        cabezas.addComponentColumn(c -> new HorizontalLayout(
                new Button("Validar", e -> intentar(() -> servicio.resolver(c.getId(), true))),
                new Button("Rechazar", e -> intentar(() -> servicio.resolver(c.getId(), false))),
                new Button("Renuncia", e -> intentar(() -> servicio.renunciar(c.getId())))))
                .setAutoWidth(true);
        cabezas.setAllRowsVisible(true);

        add(new H1("Sorteos"), new HorizontalLayout(edicion, fase, agrupacion),
                new Button("Nuevo sorteo", e -> editar(null)), sorteos,
                new HorizontalLayout(
                        new Button("Añadir al sorteo", e -> intentar(() ->
                                servicio.incorporar(elegido().getId(), agrupacionId()))),
                        new Button("Sortear orden", e -> intentar(() ->
                                servicio.realizar(elegido().getId()))),
                        new Button("Anular sorteo", e -> intentar(() ->
                                servicio.anular(elegido().getId())))),
                participantes, new H2("Cabezas de serie"),
                new Button("Proponer agrupación", e -> intentar(() -> {
                    if (fase.getValue() == null) {
                        throw new SorteoException("Selecciona una fase");
                    }
                    servicio.proponer(fase.getValue().getId(), agrupacionId());
                })), cabezas);
    }

    private Long agrupacionId() {
        return agrupacion.getValue() == null ? null : agrupacion.getValue().getId();
    }

    private Sorteo elegido() {
        Sorteo sorteo = sorteos.asSingleSelect().getValue();
        if (sorteo == null) {
            throw new SorteoException("Selecciona un sorteo de la tabla");
        }
        return sorteo;
    }

    private void editar(Sorteo sorteo) {
        if (fase.getValue() == null) {
            Notification.show("Selecciona una fase");
            return;
        }
        DateTimePicker fecha = new DateTimePicker("Fecha del sorteo");
        TextField descripcion = new TextField("Descripción");
        if (sorteo != null) {
            fecha.setValue(sorteo.getFecha());
            descripcion.setValue(
                    sorteo.getDescripcion() == null ? "" : sorteo.getDescripcion());
        }
        Dialog dialogo = new Dialog();
        dialogo.add(new FormLayout(fecha, descripcion));
        Button guardar = new Button("Guardar", e -> intentar(() -> {
            servicio.guardar(sorteo == null ? null : sorteo.getId(), fase.getValue().getId(),
                    fecha.getValue(), descripcion.getValue());
            dialogo.close();
        }));
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void intentar(Runnable accion) {
        try {
            accion.run();
            Sorteo sorteo = sorteos.asSingleSelect().getValue();
            actualizar();
            if (sorteo != null) {
                sorteos.getListDataView().getItems()
                        .filter(s -> s.getId().equals(sorteo.getId()))
                        .findFirst().ifPresent(sorteos::select);
            }
        } catch (SorteoException e) {
            Notification.show(e.getMessage());
        }
    }

    private void actualizar() {
        sorteos.deselectAll();
        Fase actual = fase.getValue();
        sorteos.setItems(actual == null ? List.of() : servicio.listar(actual.getId()));
        cabezas.setItems(actual == null ? List.of() : servicio.cabezas(actual.getId()));
        actualizarParticipantes();
    }

    private void actualizarParticipantes() {
        Sorteo sorteo = sorteos.asSingleSelect().getValue();
        participantes.setItems(sorteo == null
                ? List.of() : servicio.participantes(sorteo.getId()));
    }
}
