package es.uca.iw.decadicadi.sancion;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import es.uca.iw.decadicadi.view.MainLayout;

@Route(value = "sanciones-oficiales", layout = MainLayout.class)
@PageTitle("Sanciones | DeCadiCadi")
@AnonymousAllowed
public class SancionesOficialesView extends VerticalLayout {

    public SancionesOficialesView(SancionService servicio) {
        Grid<Sancion> tabla = new Grid<>(Sancion.class, false);
        tabla.addColumn(s -> SancionesView.etiqueta(s.getAgrupacion()))
                .setHeader("Agrupación").setAutoWidth(true);
        tabla.addColumn(Sancion::getTipo).setHeader("Tipo");
        tabla.addColumn(Sancion::getDescripcion).setHeader("Motivo").setAutoWidth(true);
        tabla.addColumn(Sancion::getPuntosPenalizacion).setHeader("Puntos");
        tabla.addColumn(s -> s.getFechaImposicion().toLocalDate()).setHeader("Fecha");
        tabla.setEmptyStateText("No hay sanciones publicadas.");
        tabla.setItems(servicio.listarOficiales());

        setSizeFull();
        add(new H1("Sanciones"), tabla);
    }
}
