
package es.uca.iw.decadicadi.puntuacion;

import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import org.springframework.security.core.context.SecurityContextHolder;

import es.uca.iw.decadicadi.edicion.Edicion;
import es.uca.iw.decadicadi.edicion.EdicionService;
import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "criterios", layout = MainLayout.class)
@PageTitle("Criterios de puntuación | DeCadiCadi")
@RolesAllowed({ "ADMINISTRADOR", "JURADO" })
public class CriteriosView extends VerticalLayout {

    private final CriterioService servicio;
    private final boolean administrador;

    private final ComboBox<Edicion> edicion = new ComboBox<>("Edición");
    private final ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
    private final Grid<CriterioPuntuacion> tabla =
            new Grid<>(CriterioPuntuacion.class, false);

    public CriteriosView(CriterioService servicio, EdicionService ediciones) {
        this.servicio = servicio;

        administrador = SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));

        edicion.setItems(ediciones.listar());
        edicion.setItemLabelGenerator(Edicion::getDenominacion);

        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);

        edicion.addValueChangeListener(e -> actualizar());
        modalidad.addValueChangeListener(e -> actualizar());

        tabla.addColumn(CriterioPuntuacion::getOrden).setHeader("Orden");
        tabla.addColumn(CriterioPuntuacion::getNombre).setHeader("Criterio");
        tabla.addColumn(CriterioPuntuacion::getAspecto).setHeader("Aspecto");
        tabla.addColumn(CriterioPuntuacion::getMaxima).setHeader("Máxima");
        tabla.addColumn(CriterioPuntuacion::getCoeficiente).setHeader("Coeficiente");
        tabla.addColumn(CriterioPuntuacion::getDescripcion).setHeader("Descripción");

        if (administrador) {
            tabla.addComponentColumn(c -> new Button("Editar", e -> abrir(c)));
        }

        tabla.setEmptyStateText("Selecciona una edición y modalidad para consultar los criterios.");

        setSizeFull();

        if (administrador) {
            add(new H1("Criterios de puntuación"), edicion, modalidad,
                    new Button("Nuevo criterio", e -> abrir(null)), tabla);
        } else {
            add(new H1("Criterios de puntuación"), edicion, modalidad, tabla);
        }
    }

    private void abrir(CriterioPuntuacion criterio) {
        if (edicion.getValue() == null || modalidad.getValue() == null) {
            Notification.show("Selecciona edición y modalidad");
            return;
        }

        TextField nombre = new TextField("Nombre");
        TextField aspecto = new TextField("Aspecto");
        TextField descripcion = new TextField("Descripción");
        BigDecimalField maxima = new BigDecimalField("Puntuación máxima");
        BigDecimalField coeficiente = new BigDecimalField("Coeficiente");
        IntegerField orden = new IntegerField("Orden");

        if (criterio != null) {
            nombre.setValue(criterio.getNombre());
            aspecto.setValue(criterio.getAspecto());
            descripcion.setValue(
                    criterio.getDescripcion() == null ? "" : criterio.getDescripcion());
            maxima.setValue(criterio.getMaxima());
            coeficiente.setValue(criterio.getCoeficiente());
            orden.setValue(criterio.getOrden());
        }

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(criterio == null ? "Nuevo criterio" : "Editar criterio");
        dialogo.add(new FormLayout(nombre, aspecto, descripcion, maxima, coeficiente, orden));

        Button guardar = new Button("Guardar", e -> {
            try {
                servicio.guardar(criterio == null ? null : criterio.getId(),
                        edicion.getValue().getAnio(), modalidad.getValue(), nombre.getValue(),
                        aspecto.getValue(), descripcion.getValue(), maxima.getValue(),
                        coeficiente.getValue(), orden.getValue());

                dialogo.close();
                actualizar();
            } catch (PuntuacionException ex) {
                Notification.show(ex.getMessage());
            }
        });

        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private void actualizar() {
        tabla.setItems(edicion.getValue() == null || modalidad.getValue() == null
                ? List.of()
                : servicio.listar(edicion.getValue().getAnio(), modalidad.getValue()));
    }
}
