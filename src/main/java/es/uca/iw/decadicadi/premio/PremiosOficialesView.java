package es.uca.iw.decadicadi.premio;

import java.util.List;
import java.util.Locale;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import es.uca.iw.decadicadi.modalidad.Modalidad;
import es.uca.iw.decadicadi.view.MainLayout;

@Route(value = "premios-oficiales", layout = MainLayout.class)
@PageTitle("Premios | DeCadiCadi")
@AnonymousAllowed
public class PremiosOficialesView extends VerticalLayout {

    private final Grid<Premio> tabla = new Grid<>(Premio.class, false);
    private final TextField nombre = new TextField("Agrupación");
    private final ComboBox<Integer> anio = new ComboBox<>("Año");
    private final ComboBox<Modalidad> modalidad = new ComboBox<>("Modalidad");
    private final List<Premio> premios;

    public PremiosOficialesView(PremioService servicio) {
        premios = servicio.listarPublicos();

        nombre.setClearButtonVisible(true);
        nombre.addValueChangeListener(e -> filtrar());
        anio.setItems(premios.stream()
                .map(p -> p.getAgrupacion().getEdicion().getAnio()).distinct().toList());
        anio.setClearButtonVisible(true);
        anio.addValueChangeListener(e -> filtrar());
        modalidad.setItems(Modalidad.values());
        modalidad.setItemLabelGenerator(Modalidad::texto);
        modalidad.setClearButtonVisible(true);
        modalidad.addValueChangeListener(e -> filtrar());

        tabla.addColumn(p -> p.getAgrupacion().getEdicion().getAnio()).setHeader("Año");
        tabla.addColumn(p -> p.getAgrupacion().getNombre())
                .setHeader("Agrupación").setAutoWidth(true);
        tabla.addColumn(p -> p.getAgrupacion().getModalidad().texto()).setHeader("Modalidad");
        tabla.addColumn(Premio::getNombre).setHeader("Premio").setAutoWidth(true);
        tabla.addColumn(Premio::getTipo).setHeader("Tipo");
        tabla.setEmptyStateText("No hay premios que mostrar.");
        filtrar();

        setSizeFull();
        add(new H1("Premios"), new HorizontalLayout(nombre, anio, modalidad), tabla);
    }

    private void filtrar() {
        String texto = nombre.getValue().strip().toLowerCase(Locale.ROOT);
        tabla.setItems(premios.stream()
                .filter(p -> p.getAgrupacion().getNombre().toLowerCase(Locale.ROOT).contains(texto))
                .filter(p -> anio.getValue() == null
                        || anio.getValue().equals(p.getAgrupacion().getEdicion().getAnio()))
                .filter(p -> modalidad.getValue() == null
                        || modalidad.getValue() == p.getAgrupacion().getModalidad())
                .toList());
    }
}
