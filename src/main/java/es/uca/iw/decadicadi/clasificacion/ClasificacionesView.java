package es.uca.iw.decadicadi.clasificacion;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.fase.Fase;
import es.uca.iw.decadicadi.fase.FaseService;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "clasificaciones", layout = MainLayout.class)
@PageTitle("Clasificaciones | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class ClasificacionesView extends VerticalLayout {

    public ClasificacionesView(ClasificacionService servicio, EdicionService ediciones,
            FaseService fases) {
        ComboBox<Edicion> edicion = new ComboBox<>("Edición");
        ComboBox<Fase> fase = new ComboBox<>("Fase");
        Grid<Clasificacion> tabla = new Grid<>(Clasificacion.class, false);

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);
        fase.setItemLabelGenerator(Fase::getNombre);
        edicion.addValueChangeListener(e -> {
            fase.clear();
            fase.setItems(e.getValue() == null
                    ? List.of() : fases.listarFases(e.getValue().getAnio()));
        });
        fase.addValueChangeListener(e -> tabla.setItems(e.getValue() == null
                ? List.of() : servicio.listar(e.getValue().getId())));

        tabla.addColumn(c -> c.getAgrupacion().getModalidad().texto()).setHeader("Modalidad");
        tabla.addColumn(Clasificacion::getPosicion).setHeader("Posición");
        tabla.addColumn(c -> c.getAgrupacion().getNombre()).setHeader("Agrupación");
        tabla.addColumn(Clasificacion::getTotal).setHeader("Fase");
        tabla.addColumn(Clasificacion::getAcumulada).setHeader("Acumulada");
        tabla.addColumn(c -> c.isClasifica() ? "Sí" : "No").setHeader("Clasifica");
        tabla.addColumn(Clasificacion::getFechaCalculo).setHeader("Calculada");
        tabla.addComponentColumn(c -> new Button("Justificación", e -> {
            Dialog dialogo = new Dialog();
            dialogo.setHeaderTitle(c.getAgrupacion().getNombre());
            dialogo.add(new Paragraph(c.getDetalle()));
            dialogo.getFooter().add(new Button("Cerrar", x -> dialogo.close()));
            dialogo.open();
        }));
        tabla.setEmptyStateText("Elige una fase y calcula su clasificación.");

        Button calcular = new Button("Calcular", e -> {
            if (fase.getValue() == null) {
                Notification.show("Selecciona una fase");
                return;
            }
            try {
                servicio.calcular(fase.getValue().getId());
                tabla.setItems(servicio.listar(fase.getValue().getId()));
            } catch (ClasificacionException ex) {
                Notification.show(ex.getMessage());
            }
        });

        setSizeFull();
        add(new H1("Clasificaciones"), edicion, fase, calcular, tabla);
    }
}
