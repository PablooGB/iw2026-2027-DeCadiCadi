package es.uca.iw.decadicadi.view;

import java.util.Comparator;
import java.util.List;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import es.uca.iw.decadicadi.agrupacion.Agrupacion;
import es.uca.iw.decadicadi.agrupacion.AgrupacionService;
import es.uca.iw.decadicadi.modalidad.Modalidad;

@Route(value = "agrupaciones", layout = MainLayout.class)
@PageTitle("Agrupaciones | DeCadiCadi")
@AnonymousAllowed
public class AgrupacionesView extends VerticalLayout {

    private final Grid<Agrupacion> tabla = new Grid<>(Agrupacion.class, false);
    private final TextField nombre = new TextField("Nombre");
    private final ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
    private final ComboBox<Integer> anio = new ComboBox<>("Año");
    private final List<Agrupacion> agrupaciones;

    public AgrupacionesView(AgrupacionService servicio) {
        agrupaciones = servicio.catalogo().stream()
                .sorted(Comparator
                        .comparing((Agrupacion a) -> a.getEdicion().getAnio()).reversed()
                        .thenComparing(Agrupacion::getNombre))
                .toList();

        nombre.setClearButtonVisible(true);
        nombre.setValueChangeMode(ValueChangeMode.LAZY);
        nombre.addValueChangeListener(e -> actualizar());
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);
        modalidad.setClearButtonVisible(true);
        modalidad.addValueChangeListener(e -> actualizar());
        anio.setItems(agrupaciones.stream()
                .map(a -> a.getEdicion().getAnio()).distinct().toList());
        anio.setClearButtonVisible(true);
        anio.addValueChangeListener(e -> actualizar());

        tabla.addColumn(Agrupacion::getNombre).setHeader("Nombre").setAutoWidth(true);
        tabla.addColumn(a -> a.getModalidad().texto()).setHeader("Modalidad");
        tabla.addColumn(a -> a.getEdicion().getAnio()).setHeader("Año");
        tabla.setEmptyStateText("No hay agrupaciones que mostrar.");
        actualizar();

        setSizeFull();
        add(new H1("Agrupaciones"), new HorizontalLayout(nombre, modalidad, anio), tabla);
    }

    private void actualizar() {
        tabla.setItems(AgrupacionService.filtrar(agrupaciones, nombre.getValue(),
                modalidad.getValue(), anio.getValue()));
    }
}
