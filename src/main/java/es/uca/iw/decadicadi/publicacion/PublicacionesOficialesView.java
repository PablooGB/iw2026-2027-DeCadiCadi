package es.uca.iw.decadicadi.publicacion;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import es.uca.iw.decadicadi.view.MainLayout;

@Route(value = "publicaciones-oficiales", layout = MainLayout.class)
@PageTitle("Publicaciones | DeCadiCadi")
@AnonymousAllowed
public class PublicacionesOficialesView extends VerticalLayout {

    public PublicacionesOficialesView(PublicacionService servicio) {
        add(new H1("Publicaciones oficiales"));
        var oficiales = servicio.listarOficiales();
        if (oficiales.isEmpty()) {
            add(new Paragraph("Todavía no hay publicaciones."));
        }
        for (VersionPublicacion version : oficiales) {
            Publicacion publicacion = version.getPublicacion();
            Paragraph contenido = new Paragraph(version.getContenido());
            contenido.getStyle().set("white-space", "pre-wrap");
            add(new H2(publicacion.getTitulo()),
                    new Paragraph(publicacion.getTipo() + " · COAC "
                            + publicacion.getEdicion().getAnio() + " · "
                            + version.getFechaAprobacion().toLocalDate()),
                    contenido);
        }
    }
}
