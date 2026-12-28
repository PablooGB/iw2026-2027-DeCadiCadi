
package es.uca.iw.decadicadi.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@AnonymousAllowed
public class MainLayout extends AppLayout {

    public MainLayout() {

        // Cabecera
        H1 titulo = new H1("DeCadiCadi");
        titulo.getStyle()
                .set("font-size", "var(--lumo-font-size-xl)")
                .set("margin", "0");

        DrawerToggle toggle = new DrawerToggle();

        HorizontalLayout header = new HorizontalLayout(
                toggle,
                titulo
        );

        header.setWidthFull();
        header.setAlignItems(
                HorizontalLayout.Alignment.CENTER
        );

        addToNavbar(header);

        // Menú lateral
        SideNav menu = new SideNav();

        // Navegación general
        menu.addItem(new SideNavItem("Inicio", ""));

        menu.addItem(new SideNavItem(
                "Agrupaciones",
                "agrupaciones"
        ));

        menu.addItem(new SideNavItem(
                "Ediciones",
                "ediciones"
        ));

        menu.addItem(new SideNavItem(
                "Fases",
                "fases"
        ));

        menu.addItem(new SideNavItem(
                "Modalidades",
                "modalidades"
        ));

        menu.addItem(new SideNavItem(
                "Participaciones",
                "participaciones"
        ));

        // Nuevas opciones de navegación
        menu.addItem(new SideNavItem(
                "Archivo histórico",
                "archivo"
        ));

        menu.addItem(new SideNavItem(
                "Calendario",
                "calendario"
        ));

        menu.addItem(new SideNavItem(
                "Resultados",
                "resultados"
        ));

        // Gestión
        menu.addItem(new SideNavItem(
                "Gestión de agrupaciones",
                "gestion-agrupaciones"
        ));

        menu.addItem(new SideNavItem(
                "Gestión de personas",
                "gestion-personas"
        ));

        menu.addItem(new SideNavItem(
                "Usuarios",
                "usuarios"
        ));

        menu.addItem(new SideNavItem(
                "Entidades",
                "entidades"
        ));

        menu.addItem(new SideNavItem(
                "Parámetros",
                "parametros"
        ));

        // Acceso
        menu.addItem(new SideNavItem(
                "Iniciar sesión",
                "login"
        ));

        menu.addItem(new SideNavItem(
                "Registro",
                "registro"
        ));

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
