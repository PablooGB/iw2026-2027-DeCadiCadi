package es.uca.iw.decadicadi.puntuacion;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.actuacion.Actuacion;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "puntuar", layout = MainLayout.class)
@PageTitle("Puntuar | DeCadiCadi")
@RolesAllowed("JURADO")
public class PuntuarView extends VerticalLayout {

    private final PuntuacionService servicio;

    public PuntuarView(PuntuacionService servicio) {
        this.servicio = servicio;
        Grid<Actuacion> tabla = new Grid<>(Actuacion.class, false);
        tabla.addColumn(a -> a.getSesion().getFecha()).setHeader("Fecha");
        tabla.addColumn(a -> a.getSesion().getNombre()).setHeader("Sesión");
        tabla.addColumn(a -> a.getAgrupacion().getNombre()).setHeader("Agrupación");
        tabla.addComponentColumn(a -> new Button("Puntuar", e -> abrir(a)));
        tabla.setEmptyStateText("No tienes actuaciones que puntuar.");
        tabla.setItems(servicio.misActuaciones());
        setSizeFull();
        add(new H1("Mis puntuaciones"), tabla);
    }

    private void abrir(Actuacion actuacion) {
        boolean enviada = servicio.miPuntuacion(actuacion.getId())
                .map(p -> p.getEstado() != EstadoPuntuacion.BORRADOR).orElse(false);
        Map<Long, BigDecimal> previas = new HashMap<>();
        servicio.misNotas(actuacion.getId())
                .forEach(d -> previas.put(d.getCriterio().getId(), d.getNota()));
        Map<Long, BigDecimalField> campos = new HashMap<>();
        FormLayout formulario = new FormLayout();
        for (CriterioPuntuacion c : servicio.criteriosDe(actuacion.getId())) {
            BigDecimalField campo = new BigDecimalField(
                    c.getNombre() + " · " + c.getAspecto() + " (máx. " + c.getMaxima() + ")");
            campo.setValue(previas.get(c.getId()));
            campo.setReadOnly(enviada);
            campos.put(c.getId(), campo);
            formulario.add(campo);
        }
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(actuacion.getAgrupacion().getNombre());
        dialogo.add(formulario);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()));
        if (!enviada) {
            dialogo.getFooter().add(
                    new Button("Guardar borrador", e -> guardar(actuacion, campos, false, dialogo)),
                    new Button("Enviar definitiva", e -> guardar(actuacion, campos, true, dialogo)));
        }
        dialogo.open();
    }

    private void guardar(Actuacion actuacion, Map<Long, BigDecimalField> campos,
            boolean enviar, Dialog dialogo) {
        Map<Long, BigDecimal> notas = new HashMap<>();
        campos.forEach((id, campo) -> {
            if (campo.getValue() != null) {
                notas.put(id, campo.getValue());
            }
        });
        try {
            servicio.puntuar(actuacion.getId(), notas, enviar);
            dialogo.close();
            Notification.show(enviar ? "Puntuación enviada" : "Borrador guardado");
        } catch (PuntuacionException e) {
            Notification.show(e.getMessage());
        }
    }
}
