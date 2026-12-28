package es.uca.iw.decadicadi.publicacion;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "publicaciones", layout = MainLayout.class)
@PageTitle("Gestión de publicaciones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class PublicacionesView extends VerticalLayout {

    private final PublicacionService servicio;
    private final Grid<Publicacion> tabla = new Grid<>(Publicacion.class, false);

    public PublicacionesView(PublicacionService servicio) {
        this.servicio = servicio;

        tabla.addColumn(Publicacion::getTitulo).setHeader("Título").setAutoWidth(true);
        tabla.addColumn(Publicacion::getTipo).setHeader("Tipo");
        tabla.addColumn(p -> p.getEdicion().getAnio()).setHeader("Edición");
        tabla.addColumn(p -> p.getFase() == null ? "" : p.getFase().getNombre())
                .setHeader("Fase");
        tabla.addColumn(Publicacion::getEstado).setHeader("Estado").setAutoWidth(true);
        tabla.addComponentColumn(p -> new Button("Modificar", e -> modificar(p)));
        tabla.addComponentColumn(p -> new Button("Aprobar",
                e -> ejecutar(() -> servicio.aprobar(p.getId()))));
        tabla.addComponentColumn(p -> new Button("Versiones", e -> verHistorial(p)));
        tabla.addComponentColumn(p -> new Button("Archivar",
                e -> ejecutar(() -> servicio.archivar(p.getId()))));
        tabla.setEmptyStateText("No hay publicaciones.");

        setSizeFull();
        add(new H1("Gestión de publicaciones"),
                new Button("Nueva publicación", e -> crear()), tabla);
        actualizar();
    }

    private void crear() {
        ComboBox<Edicion> edicion = new ComboBox<>("Edición");
        edicion.setItems(servicio.listarEdiciones());
        edicion.setItemLabelGenerator(e -> e.getAnio() + " - " + e.getDenominacion());
        ComboBox<Fase> fase = new ComboBox<>("Fase (opcional)");
        fase.setItemLabelGenerator(Fase::getNombre);
        fase.setClearButtonVisible(true);
        edicion.addValueChangeListener(e -> {
            fase.clear();
            if (e.getValue() != null) {
                fase.setItems(servicio.listarFases(e.getValue().getAnio()));
            }
        });
        TextField titulo = new TextField("Título");
        ComboBox<TipoPublicacion> tipo = new ComboBox<>("Tipo");
        tipo.setItems(TipoPublicacion.values());
        TextArea contenido = new TextArea("Contenido");

        abrirDialogo("Nueva publicación",
                new FormLayout(edicion, fase, titulo, tipo, contenido),
                () -> servicio.crear(
                        edicion.getValue() == null ? null : edicion.getValue().getAnio(),
                        fase.getValue() == null ? null : fase.getValue().getId(),
                        titulo.getValue(), tipo.getValue(), contenido.getValue()));
    }

    private void modificar(Publicacion publicacion) {
        TextArea contenido = new TextArea("Contenido");
        contenido.setValue(servicio.historial(publicacion.getId()).get(0).getContenido());
        abrirDialogo("Nueva versión de " + publicacion.getTitulo(), new FormLayout(contenido),
                () -> servicio.modificar(publicacion.getId(), contenido.getValue()));
    }

    private void verHistorial(Publicacion publicacion) {
        Grid<VersionPublicacion> versiones = new Grid<>(VersionPublicacion.class, false);
        versiones.addColumn(VersionPublicacion::getNumero).setHeader("N.º");
        versiones.addColumn(VersionPublicacion::getContenido).setHeader("Contenido")
                .setAutoWidth(true);
        versiones.addColumn(v -> v.getCreador().getEmail()).setHeader("Creada por")
                .setAutoWidth(true);
        versiones.addColumn(v -> v.getFechaCreacion().toLocalDate()).setHeader("Fecha");
        versiones.addColumn(v -> v.getAprobador() == null ? "" : v.getAprobador().getEmail())
                .setHeader("Aprobada por").setAutoWidth(true);
        versiones.addColumn(v -> v.getFechaAprobacion() == null ? ""
                : v.getFechaAprobacion().toLocalDate().toString()).setHeader("Aprobación");
        versiones.setItems(servicio.historial(publicacion.getId()));

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Versiones de " + publicacion.getTitulo());
        dialogo.setWidth("1000px");
        dialogo.add(versiones);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));
        dialogo.open();
    }

    private void abrirDialogo(String titulo, FormLayout formulario, Runnable accion) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(titulo);
        dialogo.add(formulario);
        Button guardar = new Button("Guardar", e -> {
            if (ejecutar(accion)) {
                dialogo.close();
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private boolean ejecutar(Runnable accion) {
        try {
            accion.run();
            actualizar();
            Notification.show("Guardado");
            return true;
        } catch (PublicacionException e) {
            Notification.show(e.getMessage());
            return false;
        }
    }

    private void actualizar() {
        tabla.setItems(servicio.listar());
    }
}
