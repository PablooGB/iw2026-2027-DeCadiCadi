
package es.uca.iw.decadicadi.participacion;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import es.uca.iw.decadicadi.view.MainLayout;
import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionRepository;
import es.uca.iw.decadicadi.persona.Persona;
import es.uca.iw.decadicadi.persona.PersonaRepository;

@Route(value = "participaciones", layout = MainLayout.class)
@PageTitle("Gestión de participaciones")
@RolesAllowed("ADMINISTRADOR")
public class ParticipacionView extends VerticalLayout {

    private final ParticipacionService servicio;

    private final PersonaRepository personas;
    private final AgrupacionRepository agrupaciones;
    private final TipoParticipacionRepository tipos;

    private final ComboBox<Persona> persona = new ComboBox<>("Persona");
    private final ComboBox<Agrupacion> agrupacion =
            new ComboBox<>("Agrupación");
    private final ComboBox<TipoParticipacion> tipo =
            new ComboBox<>("Tipo de participación");

    private final Checkbox portavoz = new Checkbox("Portavoz");
    private final Checkbox titular = new Checkbox("Titular");
    private final Checkbox canta = new Checkbox("Canta");
    private final Checkbox habla = new Checkbox("Habla");
    private final Checkbox toca = new Checkbox("Toca instrumento");

    private final TextField instrumento = new TextField("Instrumento");

    private final Grid<DetalleParticipacion> grid = new Grid<>();
    private final Grid<HistorialParticipacion> gridHistorial = new Grid<>();

    public ParticipacionView(
            ParticipacionService servicio,
            PersonaRepository personas,
            AgrupacionRepository agrupaciones,
            TipoParticipacionRepository tipos) {

        this.servicio = servicio;
        this.personas = personas;
        this.agrupaciones = agrupaciones;
        this.tipos = tipos;

        setSizeFull();
        setPadding(true);

        configurarSelectores();
        configurarGrid();
        configurarGridHistorial();

        Button registrar = new Button("Registrar participación",
                event -> registrar());

        Button guardar = new Button("Guardar características",
                event -> guardarDetalle());

        Button consultar = new Button("Consultar integrantes",
                event -> consultar());

        Button baja = new Button("Dar de baja",
                event -> darDeBaja());

        Button verHistorial = new Button("Consultar historial",
                event -> consultarHistorial());

        HorizontalLayout selectores =
                new HorizontalLayout(persona, agrupacion, tipo);

        HorizontalLayout caracteristicas =
                new HorizontalLayout(
                        portavoz, titular, canta, habla, toca, instrumento);

        add(
                new H2("Gestión de participaciones"),
                selectores,
                new HorizontalLayout(registrar, consultar, baja, verHistorial),
                new H3("Características de participación"),
                caracteristicas,
                guardar,
                grid,
                new H3("Historial de cambios"),
                gridHistorial
        );
    }

    private void configurarSelectores() {
        persona.setItems(personas.findAll());
        persona.setItemLabelGenerator(p ->
                p.getNombre() + " " + p.getApellidos());

        agrupacion.setItems(agrupaciones.findAll());
        agrupacion.setItemLabelGenerator(Agrupacion::getNombre);

        tipo.setItems(tipos.findAll());
        tipo.setItemLabelGenerator(TipoParticipacion::getNombre);

        instrumento.setEnabled(false);
        toca.addValueChangeListener(event ->
                instrumento.setEnabled(event.getValue()));
    }

    private void configurarGrid() {
        grid.addColumn(d ->
                d.getParticipacion().getPersona().getNombre()
                        + " "
                        + d.getParticipacion().getPersona().getApellidos())
                .setHeader("Persona");

        grid.addColumn(d ->
                d.getTipoParticipacion().getNombre())
                .setHeader("Tipo");

        grid.addColumn(DetalleParticipacion::isPortavoz)
                .setHeader("Portavoz");

        grid.addColumn(DetalleParticipacion::isTitular)
                .setHeader("Titular");

        grid.addColumn(DetalleParticipacion::isCanta)
                .setHeader("Canta");

        grid.addColumn(DetalleParticipacion::isHabla)
                .setHeader("Habla");

        grid.addColumn(DetalleParticipacion::getInstrumento)
                .setHeader("Instrumento");

        grid.setSizeFull();

        grid.asSingleSelect().addValueChangeListener(event -> {
            DetalleParticipacion d = event.getValue();

            if (d != null) {
                persona.setValue(d.getParticipacion().getPersona());
                agrupacion.setValue(d.getParticipacion().getAgrupacion());
                tipo.setValue(d.getTipoParticipacion());

                portavoz.setValue(d.isPortavoz());
                titular.setValue(d.isTitular());
                canta.setValue(d.isCanta());
                habla.setValue(d.isHabla());
                toca.setValue(d.isTocaInstrumento());

                instrumento.setValue(
                        d.getInstrumento() == null
                                ? "" : d.getInstrumento());
            }
        });
    }

    private void configurarGridHistorial() {
        gridHistorial.addColumn(HistorialParticipacion::getAccion)
                .setHeader("Acción");

        gridHistorial.addColumn(HistorialParticipacion::getFecha)
                .setHeader("Fecha");

        gridHistorial.addColumn(h ->
                h.getUsuario().getEmail())
                .setHeader("Usuario responsable");

        gridHistorial.addColumn(HistorialParticipacion::getDatosAnteriores)
                .setHeader("Datos anteriores");

        gridHistorial.addColumn(HistorialParticipacion::getDatosNuevos)
                .setHeader("Datos nuevos");

        gridHistorial.setSizeFull();
    }

    private void registrar() {
        try {
            if (persona.isEmpty() || agrupacion.isEmpty()
                    || tipo.isEmpty()) {
                throw new ParticipacionException(
                        "Selecciona persona, agrupación y tipo");
            }

            servicio.registrar(
                    persona.getValue().getId(),
                    agrupacion.getValue().getId(),
                    tipo.getValue().getId());

            consultar();
            consultarHistorial();

            Notification.show("Participación registrada correctamente");

        } catch (ParticipacionException e) {
            Notification.show(e.getMessage());
        }
    }

    private void guardarDetalle() {
        try {
            if (persona.isEmpty() || agrupacion.isEmpty()
                    || tipo.isEmpty()) {
                throw new ParticipacionException(
                        "Selecciona persona, agrupación y tipo");
            }

            servicio.configurarDetalle(
                    persona.getValue().getId(),
                    agrupacion.getValue().getId(),
                    tipo.getValue().getId(),
                    portavoz.getValue(),
                    titular.getValue(),
                    canta.getValue(),
                    habla.getValue(),
                    toca.getValue(),
                    instrumento.getValue());

            consultar();
            consultarHistorial();

            Notification.show("Características guardadas");

        } catch (ParticipacionException e) {
            Notification.show(e.getMessage());
        }
    }

    private void darDeBaja() {
        try {
            if (persona.isEmpty() || agrupacion.isEmpty()) {
                throw new ParticipacionException(
                        "Selecciona una persona y agrupación");
            }

            servicio.darDeBaja(
                    persona.getValue().getId(),
                    agrupacion.getValue().getId());

            consultar();
            consultarHistorial();

            Notification.show("Participación dada de baja");

        } catch (ParticipacionException e) {
            Notification.show(e.getMessage());
        }
    }

    private void consultar() {
        if (agrupacion.isEmpty()) {
            Notification.show("Selecciona una agrupación");
            return;
        }

        grid.setItems(
                servicio.listarDetallesActivosPorAgrupacion(
                        agrupacion.getValue().getId())
        );
    }

    private void consultarHistorial() {
        if (persona.isEmpty() || agrupacion.isEmpty()) {
            Notification.show("Selecciona una persona y agrupación");
            return;
        }

        gridHistorial.setItems(
                servicio.listarHistorial(
                        persona.getValue().getId(),
                        agrupacion.getValue().getId())
        );
    }
}
