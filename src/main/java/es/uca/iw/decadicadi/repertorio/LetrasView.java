package es.uca.iw.decadicadi.repertorio;

import java.util.List;
import java.util.Locale;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import es.uca.iw.decadicadi.view.MainLayout;

@Route(value = "letras", layout = MainLayout.class)
@PageTitle("Letras | DeCadiCadi")
@AnonymousAllowed
public class LetrasView extends VerticalLayout {

    public LetrasView(RepertorioService servicio) {
        List<LetraPublica> letras = servicio.listarLetrasPublicas();

        Grid<LetraPublica> tabla = new Grid<>(LetraPublica.class, false);
        tabla.addColumn(LetraPublica::anio).setHeader("Año");
        tabla.addColumn(LetraPublica::agrupacion).setHeader("Agrupación").setAutoWidth(true);
        tabla.addColumn(LetraPublica::composicion).setHeader("Composición").setAutoWidth(true);
        tabla.addColumn(l -> l.tipo().texto()).setHeader("Tipo");
        tabla.addComponentColumn(l -> new Button("Leer letra", e -> abrir(l)));
        tabla.setEmptyStateText("No hay letras que mostrar.");
        tabla.setItems(letras);

        TextField buscar = new TextField("Buscar por agrupación, título o letra");
        buscar.setWidth("24em");
        buscar.setMaxWidth("100%");
        buscar.setClearButtonVisible(true);
        buscar.setValueChangeMode(ValueChangeMode.LAZY);
        buscar.addValueChangeListener(e -> {
            String texto = e.getValue().strip().toLowerCase(Locale.ROOT);
            tabla.setItems(letras.stream()
                    .filter(l -> (l.agrupacion() + " " + l.composicion() + " " + l.letra())
                            .toLowerCase(Locale.ROOT).contains(texto))
                    .toList());
        });

        setSizeFull();
        add(new H1("Letras"), buscar, tabla);
    }

    private void abrir(LetraPublica letra) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(letra.composicion() + " (" + letra.agrupacion() + ")");
        Paragraph texto = new Paragraph(letra.letra());
        texto.getStyle().set("white-space", "pre-wrap");
        dialogo.add(texto);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));
        dialogo.open();
    }
}
