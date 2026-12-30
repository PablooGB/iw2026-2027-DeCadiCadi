
package es.uca.iw.decadicadi.view;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.spring.security.AuthenticationContext;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.PageTitle;

@AnonymousAllowed
public class MainLayout extends AppLayout {

    public MainLayout(AuthenticationContext sesion) {

        // Cabecera
        DrawerToggle toggle = new DrawerToggle();

        H1 logo = new H1("DeCadiCadi");
        logo.getStyle()
                .set("font-size", "var(--lumo-font-size-xl)")
                .set("margin", "0");

        Span subtitle = new Span("Memoria del Carnaval de Cádiz");
        subtitle.getStyle()
                .set("font-size", "var(--lumo-font-size-s)");

        HorizontalLayout header = new HorizontalLayout(
                toggle, logo, subtitle
        );

        header.setDefaultVerticalComponentAlignment(
                HorizontalLayout.Alignment.CENTER
        );
        header.setWidthFull();
        header.setPadding(true);

        // Iniciar o cerrar sesión según el estado actual
        if (sesion.isAuthenticated()) {
            header.add(new Button("Cerrar sesión", event -> sesion.logout()));
        } else {
            header.add(new Anchor("registro", "Registrarse"),
                    new Anchor("login", "Iniciar sesión"));
        }
        header.expand(subtitle);

        addToNavbar(header);

        // Navegación
        SideNav navigation = new SideNav();

        navigation.addItem(
                new SideNavItem("Inicio", "")
        );

        navigation.addItem(
                new SideNavItem("Edición en curso", "edicion")
        );

        navigation.addItem(
                new SideNavItem("Catálogo de agrupaciones", "agrupaciones")
        );

        navigation.addItem(
                new SideNavItem("Archivo histórico", "archivo")
        );

        navigation.addItem(
                new SideNavItem("Calendario", "calendario")
        );

        navigation.addItem(
                new SideNavItem("Resultados", "resultados")
        );

        navigation.addItem(new SideNavItem("Publicaciones", "publicaciones-oficiales"));
        navigation.addItem(new SideNavItem("Sanciones", "sanciones-oficiales"));

        // Ocultar el enlace es comodidad: el acceso lo protege @RolesAllowed
        if (sesion.hasRole("ADMINISTRADOR")) {
            navigation.addItem(new SideNavItem("Usuarios", "usuarios"));
            navigation.addItem(new SideNavItem("Gestión de personas", "gestion-personas"));
            navigation.addItem(new SideNavItem("Entidades", "entidades"));
            navigation.addItem(new SideNavItem("Premios", "premios"));
            navigation.addItem(new SideNavItem("Ediciones", "ediciones"));
            navigation.addItem(
                new SideNavItem("Gestión de agrupaciones", "gestion-agrupaciones")
        );
            navigation.addItem(new SideNavItem("Fases y sesiones", "fases"));
            navigation.addItem(new SideNavItem("Modalidades y reglas", "modalidades"));
            navigation.addItem(new SideNavItem("Parámetros de clasificación", "parametros"));
            navigation.addItem(new SideNavItem("Gestión de publicaciones", "publicaciones"));
            navigation.addItem(new SideNavItem("Gestión de sanciones", "sanciones"));
            navigation.addItem(new SideNavItem("Repertorios", "repertorios"));
        }

        addToDrawer(navigation);
    }
}
