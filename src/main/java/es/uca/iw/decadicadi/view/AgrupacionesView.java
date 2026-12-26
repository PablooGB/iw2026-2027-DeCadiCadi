
package es.uca.iw.decadicadi.view;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.formlayout.FormLayout;

@Route(value = "agrupaciones", layout = MainLayout.class)
@PageTitle("Agrupaciones | DeCadiCadi")
@AnonymousAllowed
public class AgrupacionesView extends VerticalLayout {

    // Lista que posteriormente obtendremos de la base de datos.
    private final List<Agrupacion> agrupaciones = List.of();

    private final Grid<Agrupacion> grid = new Grid<>(Agrupacion.class, false);

    private final TextField buscarNombre = new TextField();
    private final TextField buscarLocalidad = new TextField();
    private final ComboBox<String> filtroModalidad = new ComboBox<>();

    public AgrupacionesView() {

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 titulo = new H1("Agrupaciones");

        Paragraph descripcion = new Paragraph(
                "Consulta las agrupaciones que forman parte "
                + "del Carnaval de Cádiz."
        );

        H2 catalogo = new H2("Catálogo de agrupaciones");

        Paragraph informacion = new Paragraph(
                "Busca y consulta las fichas de las agrupaciones "
                + "por nombre, modalidad y localidad."
        );

        // Buscador por nombre.
        buscarNombre.setLabel("Nombre");
        buscarNombre.setPlaceholder("Buscar agrupación...");
        buscarNombre.setClearButtonVisible(true);

        // Filtro por modalidad.
        filtroModalidad.setLabel("Modalidad");
        filtroModalidad.setPlaceholder("Todas las modalidades");
        filtroModalidad.setItems(
                "Comparsa",
                "Chirigota",
                "Coro",
                "Cuarteto"
        );
        filtroModalidad.setClearButtonVisible(true);

        // Buscador por localidad.
        buscarLocalidad.setLabel("Localidad");
        buscarLocalidad.setPlaceholder("Buscar localidad...");
        buscarLocalidad.setClearButtonVisible(true);

        // Actualizar la tabla cuando cambie un filtro.
        buscarNombre.addValueChangeListener(
                event -> actualizarTabla()
        );

        filtroModalidad.addValueChangeListener(
                event -> actualizarTabla()
        );

        buscarLocalidad.addValueChangeListener(
                event -> actualizarTabla()
        );

        FormLayout filtros = new FormLayout();

        filtros.setWidthFull();

        filtros.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("900px", 3)
        );

        filtros.add(
                buscarNombre,
                filtroModalidad,
                buscarLocalidad
        );

        // Columnas de la tabla.
        grid.addColumn(Agrupacion::getNombre)
                .setHeader("Nombre")
                .setAutoWidth(true);

        grid.addColumn(Agrupacion::getModalidad)
                .setHeader("Modalidad")
                .setAutoWidth(true);

        grid.addColumn(Agrupacion::getLocalidad)
                .setHeader("Localidad")
                .setAutoWidth(true);

        grid.addColumn(Agrupacion::getAutores)
                .setHeader("Autores")
                .setAutoWidth(true);

        grid.addColumn(Agrupacion::getComponentes)
                .setHeader("Componentes")
                .setAutoWidth(true);

        grid.setWidthFull();
        grid.setEmptyStateText(
                "Todavía no hay agrupaciones registradas."
        );

        add(
                titulo,
                descripcion,
                catalogo,
                informacion,
                filtros,
                grid
        );

        actualizarTabla();
    }

    // Aplica los filtros seleccionados.
    private void actualizarTabla() {

        String nombre = buscarNombre.getValue() == null
                ? ""
                : buscarNombre.getValue().toLowerCase(Locale.ROOT);

        String localidad = buscarLocalidad.getValue() == null
                ? ""
                : buscarLocalidad.getValue().toLowerCase(Locale.ROOT);

        String modalidad = filtroModalidad.getValue();

        List<Agrupacion> resultado = agrupaciones.stream()
                .filter(a -> a.getNombre().toLowerCase(Locale.ROOT)
                        .contains(nombre))
                .filter(a -> a.getLocalidad().toLowerCase(Locale.ROOT)
                        .contains(localidad))
                .filter(a -> modalidad == null
                        || a.getModalidad().equalsIgnoreCase(modalidad))
                .collect(Collectors.toList());

        grid.setItems(resultado);
    }

    // Representa los datos básicos de una agrupación.
    private static class Agrupacion {

        private final String nombre;
        private final String modalidad;
        private final String localidad;
        private final String autores;
        private final String componentes;

        public Agrupacion(
                String nombre,
                String modalidad,
                String localidad,
                String autores,
                String componentes
        ) {
            this.nombre = nombre;
            this.modalidad = modalidad;
            this.localidad = localidad;
            this.autores = autores;
            this.componentes = componentes;
        }

        public String getNombre() {
            return nombre;
        }

        public String getModalidad() {
            return modalidad;
        }

        public String getLocalidad() {
            return localidad;
        }

        public String getAutores() {
            return autores;
        }

        public String getComponentes() {
            return componentes;
        }
    }
}
