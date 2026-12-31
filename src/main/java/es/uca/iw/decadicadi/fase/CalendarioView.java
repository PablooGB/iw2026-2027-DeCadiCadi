package es.uca.iw.decadicadi.fase;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import es.uca.iw.decadicadi.view.MainLayout;

@Route(value = "calendario", layout = MainLayout.class)
@PageTitle("Calendario | DeCadiCadi")
@AnonymousAllowed
public class CalendarioView extends VerticalLayout {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CalendarioView(CalendarioService servicio) {
        ComboBox<CalendarioService.EdicionPublica> edicion = new ComboBox<>("Edición");
        Grid<CalendarioService.Entrada> tabla =
                new Grid<>(CalendarioService.Entrada.class, false);
        tabla.addColumn(e -> FECHA.format(e.fecha())).setHeader("Fecha");
        tabla.addColumn(CalendarioService.Entrada::inicio).setHeader("Inicio");
        tabla.addColumn(CalendarioService.Entrada::fin).setHeader("Fin");
        tabla.addColumn(CalendarioService.Entrada::fase).setHeader("Fase");
        tabla.addColumn(CalendarioService.Entrada::sesion).setHeader("Sesión");
        tabla.addColumn(CalendarioService.Entrada::lugar).setHeader("Lugar");
        tabla.setEmptyStateText("Todavía no hay sesiones para esta edición.");

        List<CalendarioService.EdicionPublica> ediciones = servicio.ediciones();
        edicion.setItems(ediciones);
        edicion.setItemLabelGenerator(CalendarioService.EdicionPublica::denominacion);
        edicion.addValueChangeListener(e -> tabla.setItems(e.getValue() == null
                ? List.of() : servicio.calendario(e.getValue().anio())));
        if (!ediciones.isEmpty()) {
            edicion.setValue(ediciones.get(0));
        }

        setSizeFull();
        add(new H1("Calendario"), edicion, tabla);
    }
}
