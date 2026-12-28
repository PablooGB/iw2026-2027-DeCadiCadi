package es.uca.iw.decadicadi.repertorio;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "repertorios", layout = MainLayout.class)
@PageTitle("Repertorios | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class RepertoriosView extends VerticalLayout {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final RepertorioService servicio;
    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Agrupacion> agrupacion = new ComboBox<>("Agrupación");
    private final Grid<Composicion> tabla = new Grid<>(Composicion.class, false);

    public RepertoriosView(RepertorioService servicio, EdicionService ediciones,
            AgrupacionService agrupaciones) {
        this.servicio = servicio;

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        agrupacion.setItemLabelGenerator(Agrupacion::getNombre);
        edicion.addValueChangeListener(e -> {
            agrupacion.clear();
            agrupacion.setItems(e.getValue() == null
                    ? List.of() : agrupaciones.listar(e.getValue().getAnio()));
        });
        agrupacion.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                servicio.obtener(e.getValue().getId());
            }
            actualizar();
        });

        tabla.addColumn(Composicion::getNombre).setHeader("Nombre").setAutoWidth(true);
        tabla.addColumn(c -> c.getTipo().texto()).setHeader("Tipo");
        tabla.addComponentColumn(c -> new Button("Editar", e -> editar(c)));
        tabla.addComponentColumn(c -> new Button("Versiones", e -> verVersiones(c)));
        tabla.setEmptyStateText("Elige una agrupación y añade sus composiciones.");

        setSizeFull();
        add(new H1("Repertorios"), edicion, agrupacion,
                new Button("Nueva composición", e -> editar(null)), tabla);
    }

    // composicion == null significa alta
    private void editar(Composicion composicion) {
        if (agrupacion.getValue() == null) {
            Notification.show("Selecciona una agrupación");
            return;
        }
        TextField nombre = new TextField("Nombre");
        ComboBox<TipoComposicion> tipo = new ComboBox<>("Tipo");
        tipo.setItems(TipoComposicion.values());
        tipo.setItemLabelGenerator(TipoComposicion::texto);
        TextArea letra = area("Letra");
        TextArea contenido = area("Música, estructura y anotaciones");
        VerticalLayout campos = new VerticalLayout(nombre, tipo);
        if (composicion == null) {
            campos.add(letra, contenido);
        } else {
            nombre.setValue(composicion.getNombre());
            tipo.setValue(composicion.getTipo());
        }

        abrirDialogo(composicion == null ? "Nueva composición" : "Editar composición",
                campos, () -> {
                    if (composicion == null) {
                        servicio.crear(agrupacion.getValue().getId(), nombre.getValue(),
                                tipo.getValue(), letra.getValue(), contenido.getValue());
                    } else {
                        servicio.modificar(composicion.getId(), nombre.getValue(),
                                tipo.getValue());
                    }
                    actualizar();
                });
    }

    private void verVersiones(Composicion composicion) {
        Grid<VersionComposicion> versiones = new Grid<>(VersionComposicion.class, false);
        versiones.addColumn(VersionComposicion::getNumero).setHeader("Versión");
        versiones.addColumn(v -> FECHA.format(v.getFechaCreacion())).setHeader("Fecha");
        versiones.addColumn(v -> v.getUsuario().getNombre()).setHeader("Autor del cambio");
        versiones.addColumn(VersionComposicion::getMotivo).setHeader("Motivo");
        versiones.addComponentColumn(v -> new Button("Leer", e -> leer(v)));
        versiones.setItems(servicio.listarVersiones(composicion.getId()));

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Versiones de " + composicion.getNombre());
        dialogo.setWidth("800px");
        dialogo.add(versiones);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()),
                new Button("Nueva versión", e -> {
                    dialogo.close();
                    nuevaVersion(composicion);
                }));
        dialogo.open();
    }

    private void leer(VersionComposicion version) {
        TextArea letra = area("Letra");
        TextArea contenido = area("Música, estructura y anotaciones");
        letra.setValue(version.getLetra() == null ? "" : version.getLetra());
        contenido.setValue(version.getContenido() == null ? "" : version.getContenido());
        letra.setReadOnly(true);
        contenido.setReadOnly(true);

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Versión " + version.getNumero());
        dialogo.add(new VerticalLayout(letra, contenido));
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));
        dialogo.open();
    }

    private void nuevaVersion(Composicion composicion) {
        VersionComposicion ultima = servicio.listarVersiones(composicion.getId()).get(0);
        TextArea letra = area("Letra");
        TextArea contenido = area("Música, estructura y anotaciones");
        letra.setValue(ultima.getLetra() == null ? "" : ultima.getLetra());
        contenido.setValue(ultima.getContenido() == null ? "" : ultima.getContenido());
        TextField motivo = new TextField("Motivo del cambio (opcional)");

        abrirDialogo("Nueva versión", new VerticalLayout(letra, contenido, motivo),
                () -> servicio.nuevaVersion(composicion.getId(), letra.getValue(),
                        contenido.getValue(), motivo.getValue()));
    }

    private static TextArea area(String etiqueta) {
        TextArea area = new TextArea(etiqueta);
        area.setWidth("500px");
        area.setMaxHeight("250px");
        return area;
    }

    private void abrirDialogo(String titulo, VerticalLayout campos, Runnable accion) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(titulo);
        dialogo.add(campos);
        Button guardar = new Button("Guardar", event -> {
            try {
                accion.run();
                dialogo.close();
                Notification.show("Guardado");
            } catch (RepertorioException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void actualizar() {
        Agrupacion actual = agrupacion.getValue();
        tabla.setItems(actual == null
                ? List.of() : servicio.listarComposiciones(actual.getId()));
    }
}
