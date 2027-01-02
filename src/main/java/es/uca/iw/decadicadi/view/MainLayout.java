
package es.uca.iw.decadicadi.view;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.userdetails.UserDetails;

import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
public class MainLayout extends AppLayout {

    public MainLayout(AuthenticationContext autenticacion) {

        // Cabecera
        H1 titulo = new H1("DeCadiCadi");
        titulo.getStyle()
                .set("font-size", "var(--lumo-font-size-xl)")
                .set("margin", "0");

        DrawerToggle toggle = new DrawerToggle();

        Button login = new Button(
                "Iniciar sesión",
                event -> getUI().ifPresent(ui -> ui.navigate("login"))
        );

        Button registro = new Button(
                "Registro",
                event -> getUI().ifPresent(ui -> ui.navigate("registro"))
        );

        HorizontalLayout accesos = new HorizontalLayout(login, registro);

        // Obtener usuario autenticado
        Set<String> roles = autenticacion
                .getAuthenticatedUser(UserDetails.class)
                .map(usuario -> {
                    accesos.removeAll();

                    accesos.add(
                            new Span(usuario.getUsername()),
                            new Button("Cerrar sesión",
                                    event -> autenticacion.logout())
                    );

                    return usuario.getAuthorities().stream()
                            .map(authority -> authority.getAuthority())
                            .map(authority -> authority.replaceFirst("^ROLE_", ""))
                            .collect(Collectors.toSet());
                })
                .orElse(Set.of());

        accesos.setAlignItems(HorizontalLayout.Alignment.CENTER);
        accesos.setSpacing(true);

        // Cabecera
        HorizontalLayout header = new HorizontalLayout(
                toggle,
                titulo,
                accesos
        );

        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.expand(titulo);

        addToNavbar(header);

        // Menú lateral
        SideNav menu = new SideNav();

        // MENÚS PÚBLICOS
        menu.addItem(new SideNavItem("Inicio", ""));
        menu.addItem(new SideNavItem("Edición en curso", "edicion"));
        menu.addItem(new SideNavItem("Agrupaciones", "agrupaciones"));
        menu.addItem(new SideNavItem("Ediciones", "ediciones"));
        menu.addItem(new SideNavItem("Fases", "fases"));
        menu.addItem(new SideNavItem("Modalidades", "modalidades"));
        menu.addItem(new SideNavItem("Archivo histórico", "archivo"));
        menu.addItem(new SideNavItem("Calendario", "calendario"));
        menu.addItem(new SideNavItem("Resultados", "resultados"));
        menu.addItem(new SideNavItem("Publicaciones", "publicaciones-oficiales"));
        menu.addItem(new SideNavItem("Sanciones", "sanciones-oficiales"));
        menu.addItem(new SideNavItem("Palmarés", "premios-oficiales"));
        menu.addItem(new SideNavItem("Letras", "letras"));

        // MENÚS DE ADMINISTRADOR
        if (roles.contains("ADMINISTRADOR")) {

            menu.addItem(new SideNavItem("Participaciones", "participaciones"));
            menu.addItem(new SideNavItem("Gestión de agrupaciones", "gestion-agrupaciones"));
            menu.addItem(new SideNavItem("Gestión de personas", "gestion-personas"));
            menu.addItem(new SideNavItem("Jurado", "jurado"));
            menu.addItem(new SideNavItem("Actuaciones", "actuaciones"));
            menu.addItem(new SideNavItem("Sorteos", "sorteos"));
            menu.addItem(new SideNavItem("Clasificaciones", "clasificaciones"));
            menu.addItem(new SideNavItem("Criterios de puntuación", "criterios"));
            menu.addItem(new SideNavItem("Puntuaciones", "puntuaciones"));
            menu.addItem(new SideNavItem("Puntuar", "puntuar"));
            menu.addItem(new SideNavItem("Usuarios", "usuarios"));
            menu.addItem(new SideNavItem("Entidades", "entidades"));
            menu.addItem(new SideNavItem("Premios", "premios"));
            menu.addItem(new SideNavItem("Parámetros", "parametros"));
            menu.addItem(new SideNavItem("Gestión de publicaciones", "publicaciones"));
            menu.addItem(new SideNavItem("Gestión de sanciones", "sanciones"));
            menu.addItem(new SideNavItem("Repertorios", "repertorios"));
            menu.addItem(new SideNavItem("Reclamaciones", "reclamaciones"));
            menu.addItem(new SideNavItem("Inscripciones", "inscripciones"));
        }

        // MENÚS DE REPRESENTANTE
        if (roles.contains("REPRESENTANTE")) {

            menu.addItem(new SideNavItem("Mis agrupaciones", "gestion-agrupaciones"));
            menu.addItem(new SideNavItem("Participaciones", "participaciones"));
            menu.addItem(new SideNavItem("Inscripciones", "inscripciones"));
            menu.addItem(new SideNavItem("Repertorios", "repertorios"));
            menu.addItem(new SideNavItem("Reclamaciones", "reclamaciones"));
        }

        // MENÚS DE JURADO
        if (roles.contains("JURADO")) {

            menu.addItem(new SideNavItem("Actuaciones", "actuaciones"));
            menu.addItem(new SideNavItem("Clasificaciones", "clasificaciones"));
            menu.addItem(new SideNavItem("Criterios de puntuación", "criterios"));
            menu.addItem(new SideNavItem("Puntuaciones", "puntuaciones"));
            menu.addItem(new SideNavItem("Puntuar", "puntuar"));
        }

        // Contenido del menú lateral
        VerticalLayout drawerContent = new VerticalLayout();
        drawerContent.setPadding(true);
        drawerContent.setSpacing(true);

        drawerContent.add(
                new Span("MENÚ PRINCIPAL"),
                menu
        );

        addToDrawer(drawerContent);
    }
}
