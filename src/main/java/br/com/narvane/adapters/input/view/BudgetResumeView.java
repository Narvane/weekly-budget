package br.com.narvane.adapters.input.view;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import br.com.narvane.adapters.input.view.flow.ChangeBudgetStageFlow;
import br.com.narvane.adapters.input.view.flow.OpenBudgetFlow;
import br.com.narvane.application.port.output.OpenBudgetOutputPort.BudgetDetails;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "budget/:budgetId", layout = MainLayout.class)
@PageTitle("Orçamento | Narvane")
public class BudgetResumeView extends VerticalLayout implements BeforeEnterObserver {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"));
    private final OpenBudgetFlow openFlow;
    private final ChangeBudgetStageFlow stageFlow;
    private final H1 title = new H1("Orçamento");
    private final Paragraph period = new Paragraph();
    private final Paragraph salary = new Paragraph();
    private final Badge status = new Badge("Rascunho", VaadinIcon.EDIT.create());
    private final Button continueButton = new Button("Continuar");
    private UUID budgetId;

    public BudgetResumeView(OpenBudgetFlow openFlow, ChangeBudgetStageFlow stageFlow) {
        this.openFlow = openFlow;
        this.stageFlow = stageFlow;
        setMaxWidth("1040px");
        setWidthFull();
        addClassName("page-shell");
        var back = new Button("Voltar para orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        continueButton.addClickListener(event -> continueBudget());
        back.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_TERTIARY);
        var eyebrow = new Span("DETALHES DO ORÇAMENTO"); eyebrow.addClassName("eyebrow");
        var heading = new VerticalLayout(eyebrow, title, new Paragraph("Confira o período e retome de onde parou."));
        heading.addClassName("page-heading");
        var overview = new VerticalLayout(new H2("Resumo do período"), period, salary, status);
        overview.addClassName("surface-card");
        overview.setPadding(true);
        continueButton.setIcon(VaadinIcon.ARROW_RIGHT.create());
        continueButton.setIconAfterText(true);
        continueButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY, com.vaadin.flow.component.button.ButtonVariant.LUMO_LARGE);
        add(back, heading, overview, continueButton);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        try {
            budgetId = UUID.fromString(event.getRouteParameters().get("budgetId").orElseThrow());
        } catch (IllegalArgumentException exception) {
            title.setText("Orçamento inválido");
            continueButton.setEnabled(false);
            return;
        }
        openFlow.controller().open(budgetId);
        BudgetDetails budget = openFlow.presenter().state();
        if (budget == null) {
            title.setText("Orçamento não encontrado");
            continueButton.setEnabled(false);
            return;
        }
        title.setText(budget.name());
        period.setText("Período: " + budget.startDate().format(DATE) + " até " + budget.endDateExclusive().format(DATE)
                + " (a data final não está incluída)");
        salary.setText("Salário de referência: " + java.text.NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(budget.salaryReference()));
        status.setText(stageLabel(budget.stage()));
        status.setIcon(switch (budget.stage()) {
            case "CREATED" -> VaadinIcon.EDIT.create();
            case "PLANNING" -> VaadinIcon.CHART.create();
            case "TRACKING" -> VaadinIcon.CHECK_CIRCLE.create();
            default -> VaadinIcon.INFO_CIRCLE.create();
        });
        status.removeThemeVariants(BadgeVariant.CONTRAST, BadgeVariant.WARNING, BadgeVariant.SUCCESS);
        status.addThemeVariants(switch (budget.stage()) {
            case "CREATED" -> BadgeVariant.CONTRAST;
            case "PLANNING" -> BadgeVariant.WARNING;
            case "TRACKING" -> BadgeVariant.SUCCESS;
            default -> BadgeVariant.CONTRAST;
        });
        continueButton.setText(budget.stage().equals("CREATED") ? "Começar planejamento" : "Retomar " + stageLabel(budget.stage()).toLowerCase(Locale.forLanguageTag("pt-BR")));
    }

    private void continueBudget() {
        openFlow.controller().open(budgetId);
        var budget = openFlow.presenter().state();
        if (budget == null) {
            Notification.show("Este orçamento não está mais disponível.");
            return;
        }
        if (budget.stage().equals("CREATED")) {
            stageFlow.controller().beginPlanning(budgetId);
            if (stageFlow.presenter().state().error()) {
                Notification.show(stageFlow.presenter().state().message());
                return;
            }
        }
        String route = switch (budget.stage()) {
            case "CREATED", "PLANNING" -> "budget/" + budgetId + "/planning";
            case "TRACKING" -> "budget/" + budgetId + "/tracking";
            default -> "";
        };
        getUI().ifPresent(ui -> ui.navigate(route));
    }

    private String stageLabel(String stage) {
        return switch (stage) {
            case "CREATED" -> "rascunho";
            case "PLANNING" -> "planejamento";
            case "TRACKING" -> "acompanhamento";
            default -> stage;
        };
    }
}
