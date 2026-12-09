package br.com.narvane.adapters.input.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

public class MainLayout extends AppLayout {
    public MainLayout() {
        addClassName("app-layout");
        setPrimarySection(Section.NAVBAR);

        var toggle = new DrawerToggle();
        toggle.setAriaLabel("Abrir menu de navegação");

        var brand = new Div();
        brand.addClassName("brand-lockup");
        var brandIcon = VaadinIcon.PIGGY_BANK.create();
        brandIcon.addClassName("brand-icon");
        var brandName = new H1("narvane");
        brandName.addClassName("brand-name");
        var tagline = new Paragraph("ORÇAMENTO COM INTENÇÃO");
        tagline.addClassName("brand-tagline");
        brand.add(brandIcon, new Div(brandName, tagline));
        addToNavbar(toggle, brand);

        var nav = new SideNav();
        nav.addClassName("main-navigation");
        nav.addItem(new SideNavItem("Visão geral", "", VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Categorias padrão", "settings/categories", VaadinIcon.TAGS.create()));

        var drawerHeading = new Div();
        drawerHeading.addClassName("drawer-heading");
        drawerHeading.add(new Paragraph("SEU ESPAÇO"), new Paragraph("Planejamento financeiro"));
        var drawerContent = new Div(drawerHeading, new Scroller(nav));
        drawerContent.addClassName("drawer-content");
        addToDrawer(drawerContent);
    }
}
