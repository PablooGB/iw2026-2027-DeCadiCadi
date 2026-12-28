package es.uca.iw.decadicadi.entidad;

import java.time.LocalDate;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import es.uca.iw.decadicadi.usuario.Usuario;
import es.uca.iw.decadicadi.usuario.UsuarioService;
import es.uca.iw.decadicadi.view.MainLayout;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "entidades", layout = MainLayout.class)
@PageTitle("Entidades | DeCadiCadi")
@RolesAllowed("ADMINISTRADOR")
public class EntidadesView extends VerticalLayout {

    private final EntidadService servicio;
    private final UsuarioService usuarios;
    private final Grid<Entidad> tabla = new Grid<>(Entidad.class, false);

    public EntidadesView(EntidadService servicio, UsuarioService usuarios) {
        this.servicio = servicio;
        this.usuarios = usuarios;

        tabla.addColumn(Entidad::getNombre).setHeader("Nombre").setAutoWidth(true);
        tabla.addColumn(Entidad::getTipo).setHeader("Tipo");
        tabla.addColumn(Entidad::getNif).setHeader("NIF/CIF");
        tabla.addColumn(Entidad::getEmail).setHeader("Correo").setAutoWidth(true);
        tabla.addColumn(Entidad::getTelefono).setHeader("Teléfono");
        tabla.addComponentColumn(e -> new Button("Editar", click -> editar(e)));
        tabla.addComponentColumn(e -> new Button("Usuarios", click -> verUsuarios(e)));
        tabla.setEmptyStateText("Todavía no hay entidades.");

        setSizeFull();
        add(new H1("Entidades"), new Button("Nueva entidad", e -> editar(null)), tabla);
        actualizar();
    }

    // entidad == null significa alta
    private void editar(Entidad entidad) {
        TextField nombre = new TextField("Nombre");
        TextField tipo = new TextField("Tipo de entidad");
        TextField nif = new TextField("NIF/CIF");
        TextField email = new TextField("Correo de contacto (opcional)");
        TextField telefono = new TextField("Teléfono (opcional)");
        TextField direccion = new TextField("Dirección (opcional)");
        if (entidad != null) {
            nombre.setValue(entidad.getNombre());
            tipo.setValue(entidad.getTipo());
            nif.setValue(entidad.getNif());
            email.setValue(texto(entidad.getEmail()));
            telefono.setValue(texto(entidad.getTelefono()));
            direccion.setValue(texto(entidad.getDireccion()));
        }

        abrirDialogo(entidad == null ? "Nueva entidad" : "Editar entidad",
                new FormLayout(nombre, tipo, nif, email, telefono, direccion), () -> {
                    servicio.guardar(entidad == null ? null : entidad.getId(),
                            nombre.getValue(), tipo.getValue(), nif.getValue(),
                            email.getValue(), telefono.getValue(), direccion.getValue());
                    actualizar();
                });
    }

    private void verUsuarios(Entidad entidad) {
        Grid<UsuarioEntidad> autorizados = new Grid<>(UsuarioEntidad.class, false);
        autorizados.addColumn(a -> a.getUsuario().getEmail()).setHeader("Usuario")
                .setAutoWidth(true);
        autorizados.addColumn(UsuarioEntidad::getTipo).setHeader("Autorización");
        autorizados.addColumn(UsuarioEntidad::getEstado).setHeader("Estado");
        autorizados.addColumn(UsuarioEntidad::getFechaInicio).setHeader("Desde");
        autorizados.addColumn(UsuarioEntidad::getFechaFin).setHeader("Hasta");
        autorizados.setItems(servicio.listarAutorizaciones(entidad.getId()));

        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Usuarios de " + entidad.getNombre());
        dialogo.setWidth("900px");
        autorizados.addComponentColumn(a -> new Button("Editar", click -> {
            dialogo.close();
            autorizar(entidad, a);
        }));
        dialogo.add(autorizados);
        dialogo.getFooter().add(new Button("Cerrar", e -> dialogo.close()),
                new Button("Asociar usuario", e -> {
                    dialogo.close();
                    autorizar(entidad, null);
                }));
        dialogo.open();
    }

    // actual == null significa asociación nueva
    private void autorizar(Entidad entidad, UsuarioEntidad actual) {
        ComboBox<Usuario> usuario = new ComboBox<>("Usuario");
        usuario.setItemLabelGenerator(Usuario::getEmail);
        TextField tipo = new TextField("Tipo de autorización (opcional)");
        ComboBox<EstadoAutorizacion> estado = new ComboBox<>("Estado");
        estado.setItems(EstadoAutorizacion.values());
        estado.setValue(EstadoAutorizacion.ACTIVA);
        DatePicker inicio = new DatePicker("Desde", LocalDate.now());
        DatePicker fin = new DatePicker("Hasta (opcional)");
        if (actual == null) {
            usuario.setItems(usuarios.listar());
        } else {
            usuario.setItems(actual.getUsuario());
            usuario.setValue(actual.getUsuario());
            usuario.setReadOnly(true);
            tipo.setValue(texto(actual.getTipo()));
            estado.setValue(actual.getEstado());
            inicio.setValue(actual.getFechaInicio());
            fin.setValue(actual.getFechaFin());
        }

        abrirDialogo("Autorización en " + entidad.getNombre(),
                new FormLayout(usuario, tipo, estado, inicio, fin), () ->
                    servicio.autorizar(entidad.getId(),
                            usuario.getValue() == null ? null : usuario.getValue().getId(),
                            tipo.getValue(), estado.getValue(), inicio.getValue(),
                            fin.getValue()));
    }

    private void abrirDialogo(String titulo, FormLayout formulario, Runnable accion) {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle(titulo);
        dialogo.add(formulario);
        Button guardar = new Button("Guardar", event -> {
            try {
                accion.run();
                dialogo.close();
                Notification.show("Guardado");
            } catch (EntidadException e) {
                Notification.show(e.getMessage());
            }
        });
        dialogo.getFooter().add(new Button("Cancelar", e -> dialogo.close()), guardar);
        dialogo.open();
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private void actualizar() {
        tabla.setItems(servicio.listar());
    }
}
