package es.uca.iw.decadicadi.puntuacion;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.actuacion.Actuacion;
import es.uca.iw.decadicadi.actuacion.ActuacionService;
import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.fase.Sesion;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "puntuaciones", layout = MainLayout.class)
@PageTitle("Puntuaciones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class PuntuacionesView extends VerticalLayout {

    private final PuntuacionService servicio;

    public PuntuacionesView(PuntuacionService servicio, ActuacionService actuaciones,
            EdicionService ediciones, FaseService fases) {
        this.servicio = servicio;
        ComboBox<Edicion> edicion = new ComboBox<>("Edición");
        ComboBox<Fase> fase = new ComboBox<>("Fase");
        ComboBox<Sesion> sesion = new ComboBox<>("Sesión");
        ComboBox<Actuacion> actuacion = new ComboBox<>("Actuación");
        Grid<Puntuacion> tabla = new Grid<>(Puntuacion.class, false);

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        fase.setItemLabelGenerator(Fase::getNombre);
        sesion.setItemLabelGenerator(Sesion::getNombre);
        actuacion.setItemLabelGenerator(a -> a.getAgrupacion().getNombre());
        edicion.addValueChangeListener(e -> {
            fase.clear();
            fase.setItems(e.getValue() == null
                    ? List.of() : fases.listarFases(e.getValue().getAnio()));
        });
        fase.addValueChangeListener(e -> {
            sesion.clear();
            sesion.setItems(e.getValue() == null
                    ? List.of() : fases.listarSesiones(e.getValue().getId()));
        });
        sesion.addValueChangeListener(e -> {
            actuacion.clear();
            actuacion.setItems(e.getValue() == null
                    ? List.of() : actuaciones.listar(e.getValue().getId()));
        });
        actuacion.addValueChangeListener(e -> tabla.setItems(e.getValue() == null
                ? List.of() : servicio.listar(e.getValue().getId())));

        tabla.addColumn(p -> p.getMiembro().getPersona().getApellidos()).setHeader("Vocal");
        tabla.addColumn(Puntuacion::getEstado).setHeader("Estado");
        tabla.addColumn(Puntuacion::getFecha).setHeader("Fecha");
        tabla.addComponentColumn(p -> new Button("Ver", e -> abrir(p)));

        setSizeFull();
        add(new H1("Puntuaciones"), edicion, fase, sesion, actuacion, tabla);
    }

    private void abrir(Puntuacion puntuacion) {
        Grid<DetallePuntuacion> notas = new Grid<>(DetallePuntuacion.class, false);
        notas.addColumn(d -> d.getCriterio().getNombre()).setHeader("Criterio");
        notas.addColumn(d -> d.getCriterio().getAspecto()).setHeader("Aspecto");
        notas.addColumn(DetallePuntuacion::getNota).setHeader("Nota");
        notas.setAllRowsVisible(true);
        Grid<CambioPuntuacion> cambios = new Grid<>(CambioPuntuacion.class, false);
        cambios.addColumn(c -> c.getCriterio().getNombre()).setHeader("Criterio");
        cambios.addColumn(CambioPuntuacion::getNotaAnterior).setHeader("Antes");
        cambios.addColumn(CambioPuntuacion::getNotaNueva).setHeader("Después");
        cambios.addColumn(CambioPuntuacion::getUsuario).setHeader("Quién");
        cambios.addColumn(CambioPuntuacion::getFecha).setHeader("Cuándo");
        cambios.addColumn(CambioPuntuacion::getMotivo).setHeader("Motivo");
        cambios.setAllRowsVisible(true);
        BigDecimalField nota = new BigDecimalField("Nota corregida");
        TextField motivo = new TextField("Motivo");
        notas.setItems(servicio.detalles(puntuacion.getId()));
        cambios.setItems(servicio.historial(puntuacion.getId()));

        Dialog dialogo = new Dialog();
        dialogo.setWidth("60rem");
        dialogo.add(notas, new FormLayout(nota, motivo), new H3("Rectificaciones"), cambios);
        Button rectificar = new Button("Rectificar la fila seleccionada", e -> {
            DetallePuntuacion elegido = notas.asSingleSelect().getValue();
            try {
                servicio.rectificar(puntuacion.getId(),
                        elegido == null ? null : elegido.getCriterio().getId(),
                        nota.getValue(), motivo.getValue());
                notas.setItems(servicio.detalles(puntuacion.getId()));
                cambios.setItems(servicio.historial(puntuacion.getId()));
            } catch (PuntuacionException ex) {
                Notification.show(ex.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()), rectificar);
        dialogo.open();
    }
}
