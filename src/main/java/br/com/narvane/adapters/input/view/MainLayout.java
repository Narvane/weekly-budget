package br.com.narvane.adapters.input.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

public class MainLayout extends AppLayout implements BeforeEnterObserver {

    /**
     * Passa a observar o elemento que contém o totalizador na área de conteúdo
     * e alterna a exibição da pílula na navbar conforme ele sai ou entra na
     * área visível. Se a detecção não estiver disponível, a pílula permanece
     * visível (comportamento de fallback).
     */
    private static final String OBSERVE_TOTALIZER_JS = """
            const pill = $1;
            if (pill.__narvaneTotalizerObserver) {
                pill.__narvaneTotalizerObserver.disconnect();
                pill.__narvaneTotalizerObserver = null;
            }
            const source = $0 ? document.getElementById($0) : null;
            if (!source || !('IntersectionObserver' in window)) {
                pill.classList.add('is-visible');
                return;
            }
            pill.__narvaneTotalizerObserver = new IntersectionObserver(entries => {
                const entry = entries[entries.length - 1];
                pill.classList.toggle('is-visible', !entry.isIntersecting);
            }, { threshold: 0 });
            pill.__narvaneTotalizerObserver.observe(source);
            """;

    private static final String CLEAR_TOTALIZER_JS = """
            const pill = $0;
            if (pill.__narvaneTotalizerObserver) {
                pill.__narvaneTotalizerObserver.disconnect();
                pill.__narvaneTotalizerObserver = null;
            }
            pill.classList.remove('is-visible');
            """;

    private final Div navbarTotalizer = new Div();
    private final Span totalizerLabel = new Span();
    private final Span totalizerValue = new Span();

    public MainLayout() {
        addClassNames("app-layout", "app-shell");
        setPrimarySection(Section.NAVBAR);

        var toggle = new DrawerToggle();
        toggle.setAriaLabel("Abrir menu de navegação");

        var brand = new Div();
        brand.addClassName("brand-lockup");
        var brandIcon = VaadinIcon.PIGGY_BANK.create();
        brandIcon.addClassName("brand-icon");
        var brandName = new H1("Weekly Budget");
        brandName.addClassName("brand-name");
        var tagline = new Paragraph("Orçamento semanal acompanhado");
        tagline.addClassName("brand-tagline");
        brand.add(brandIcon, new Div(brandName, tagline));

        navbarTotalizer.addClassName("navbar-totalizer");
        totalizerLabel.addClassName("navbar-totalizer-label");
        totalizerValue.addClassName("navbar-totalizer-value");
        navbarTotalizer.add(totalizerLabel, totalizerValue);
        navbarTotalizer.getElement().setAttribute("role", "status");
        navbarTotalizer.getElement().setAttribute("aria-live", "polite");

        addToNavbar(toggle, brand, navbarTotalizer);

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

        AppShellState state = AppShellState.of();
        if (state != null) {
            state.addTotalizerListener(this::renderTotalizer);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AppShellState state = AppShellState.of();
        if (state != null) {
            state.clearTotalizer();
        }
    }

    private void renderTotalizer(AppShellState.Totalizer totalizer) {
        if (totalizer == null) {
            totalizerLabel.setText("");
            totalizerValue.setText("");
            navbarTotalizer.getElement().removeAttribute("aria-label");
            getElement().executeJs(CLEAR_TOTALIZER_JS, navbarTotalizer);
            return;
        }
        totalizerLabel.setText(totalizer.label());
        totalizerValue.setText(totalizer.value());
        navbarTotalizer.getElement().setAttribute("aria-label", totalizer.label() + ": " + totalizer.value());
        getElement().executeJs(OBSERVE_TOTALIZER_JS, totalizer.sourceId(), navbarTotalizer);
    }
}
