package br.com.narvane.adapters.input.view;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import br.com.narvane.adapters.input.view.component.BrMoneyField;
import br.com.narvane.adapters.input.view.component.Feedback;
import br.com.narvane.adapters.input.view.flow.CreateBudgetFlow;
import br.com.narvane.adapters.input.view.flow.DeleteBudgetFlow;
import br.com.narvane.adapters.input.view.flow.ListBudgetsFlow;
import br.com.narvane.application.port.output.ListBudgetsOutputPort.BudgetListItem;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.component.UI;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Orçamentos | WeeklyBudget")
public class HomeView extends VerticalLayout {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final CreateBudgetFlow createFlow;
    private final ListBudgetsFlow listFlow;
    private final DeleteBudgetFlow deleteFlow;
    private final VerticalLayout budgetList = new VerticalLayout();
    private final Paragraph emptyState = new Paragraph("Ainda não há orçamentos. Crie o primeiro para começar.");

    public HomeView(CreateBudgetFlow createFlow, ListBudgetsFlow listFlow, DeleteBudgetFlow deleteFlow) {
        this.createFlow = createFlow;
        this.listFlow = listFlow;
        this.deleteFlow = deleteFlow;
        setSizeFull();
        setMaxWidth("1120px");
        addClassName("page-shell");

        var title = new H1("Seus orçamentos");
        var intro = new Paragraph("Planeje cada ciclo do salário e acompanhe como o dinheiro está sendo usado.");
        var heading = new VerticalLayout(new Span("VISÃO GERAL"), title, intro);
        heading.addClassName("page-heading");
        heading.getComponentAt(0).addClassName("eyebrow");
        var newBudget = new Button("Novo orçamento", VaadinIcon.PLUS.create(), event -> openCreateDialog());
        newBudget.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        var settings = new Button("Categorias padrão", VaadinIcon.TAGS.create(), event -> UI.getCurrent().navigate("settings/categories"));
        settings.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var actions = new HorizontalLayout(settings, newBudget);
        actions.addClassName("mobile-wrap");
        var header = new HorizontalLayout(heading, actions);
        header.setWidthFull();
        header.addClassNames("budget-hero", "home-header");
        header.setAlignItems(Alignment.CENTER);
        header.expand(header.getComponentAt(0));

        budgetList.setPadding(false);
        budgetList.setSpacing(false);
        budgetList.addClassNames("list-stack", "surface-stack", "home-budget-list");

        var listHeader = new HorizontalLayout(new VerticalLayout(new H2("Orçamentos salvos"), new Paragraph("Acesse qualquer período para continuar o planejamento ou registrar despesas.")));
        listHeader.addClassName("section-heading");
        listHeader.getComponentAt(0).addClassName("page-heading");
        emptyState.addClassName("empty-state");
        add(header, listHeader, emptyState, budgetList);
        refreshBudgets();
    }

    private void openCreateDialog() {
        var name = new TextField("Nome do orçamento");
        name.setMaxLength(120);
        name.setWidthFull();
        var start = new DatePicker("Data inicial");
        var end = new DatePicker("Data final");
        start.setLocale(BRAZIL);
        end.setLocale(BRAZIL);
        var salary = new BrMoneyField("Salário total de referência");
        salary.setWidthFull();
        var currentAccount = new BrMoneyField("Conta corrente");
        currentAccount.setWidthFull();
        currentAccount.setHelperText("Quanto do salário fica para os gastos livres.");
        var reserve = new BrMoneyField("Reserva transferida");
        reserve.setWidthFull();
        reserve.setHelperText("Sai da poupança e não vira categoria.");
        var split = new HorizontalLayout(currentAccount, reserve);
        split.addClassName("mobile-wrap");
        split.setWidthFull();
        split.setFlexGrow(1, currentAccount, reserve);
        var splitPreview = new Paragraph("Informe o salário e, se quiser, a divisão.");
        splitPreview.addClassName("soft-note");
        Runnable refreshPreview = () -> updateSplitPreview(splitPreview, salary, currentAccount, reserve);
        salary.addValueChangeListener(event -> refreshPreview.run());
        currentAccount.addValueChangeListener(event -> refreshPreview.run());
        reserve.addValueChangeListener(event -> refreshPreview.run());
        var dates = new HorizontalLayout(start, end);
        dates.addClassName("mobile-wrap");
        dates.setWidthFull();
        dates.setFlexGrow(1, start, end);
        var content = new VerticalLayout(name, dates, salary, split, splitPreview);
        content.setPadding(false);
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Criar orçamento");
        dialog.setWidth("min(640px, 96vw)");
        var cancel = new Button("Cancelar", event -> dialog.close());
        var save = new Button("Salvar e continuar depois", event -> {
            if (name.isEmpty()) {
                name.setErrorMessage("Informe um nome.");
                name.setInvalid(true);
                return;
            }
            if (start.isEmpty() || end.isEmpty() || !start.getValue().isBefore(end.getValue())) {
                end.setErrorMessage("A data final deve ser posterior à data inicial.");
                end.setInvalid(true);
                return;
            }
            if (!salary.validateRequired()) return;
            if (!currentAccount.isEmpty() && !currentAccount.validateRequired()) return;
            if (!reserve.isEmpty() && !reserve.validateRequired()) return;
            var currentValue = currentAccount.isEmpty()
                    ? java.math.BigDecimal.ZERO.setScale(2) : currentAccount.moneyValue().orElseThrow();
            var reserveValue = reserve.isEmpty()
                    ? java.math.BigDecimal.ZERO.setScale(2) : reserve.moneyValue().orElseThrow();
            createFlow.controller().create(name.getValue(), start.getValue(), end.getValue(),
                    salary.moneyValue().orElseThrow(), currentValue, reserveValue);
            var state = createFlow.presenter().state();
            if (state.budgetId() == null) {
                Feedback.error(state.message());
                return;
            }
            dialog.close();
            Feedback.success("Orçamento salvo. Você pode continuar o planejamento quando quiser.");
            refreshBudgets();
        });
        save.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, save);
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(content, actions);
        dialog.open();
    }

    private void refreshBudgets() {
        listFlow.controller().list();
        var budgets = listFlow.presenter().state();
        emptyState.setVisible(budgets.isEmpty());
        budgetList.removeAll();
        budgets.forEach(item -> budgetList.add(budgetRow(item)));
    }

    private Div budgetRow(BudgetListItem item) {
        var name = new H2(item.name());
        name.addClassName("budget-name");
        var period = new Paragraph(item.startDate().format(DATE) + " – " + item.endDateExclusive().minusDays(1).format(DATE));
        var salary = new Span(NumberFormat.getCurrencyInstance(BRAZIL)
                .format(new java.math.BigDecimal(item.salaryReference())));
        salary.addClassName("budget-salary");
        var open = new Button("Abrir orçamento", VaadinIcon.ARROW_RIGHT.create(),
                event -> UI.getCurrent().navigate(stageRoute(item)));
        open.setIconAfterText(true);
        open.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        var delete = new Button(VaadinIcon.TRASH.create(), event -> openDeleteDialog(item));
        delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        delete.setAriaLabel("Excluir orçamento " + item.name());
        delete.setTooltipText("Excluir orçamento");
        var cardActions = new HorizontalLayout(open, delete);
        cardActions.addClassName("budget-card-actions");
        cardActions.setPadding(false);
        cardActions.setSpacing(false);
        cardActions.setAlignItems(Alignment.CENTER);
        var row = new Div(name, period, stageBadge(item.stage()), salary, cardActions);
        row.addClassName("budget-card");
        return row;
    }

    private void openDeleteDialog(BudgetListItem item) {
        var question = new Paragraph("Excluir \"" + item.name() + "\"?");
        question.addClassName("delete-budget-name");
        var warning = new Paragraph("Categorias, semanas, despesas e ajustes de saldo vinculados também serão "
                + "removidos. Esta ação não pode ser desfeita.");
        warning.addClassName("soft-note");
        var content = new VerticalLayout(question, warning);
        content.setPadding(false);
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Excluir orçamento");
        dialog.setWidth("min(520px, 96vw)");
        var cancel = new Button("Cancelar", event -> dialog.close());
        var confirm = new Button("Excluir orçamento", event -> {
            deleteFlow.controller().delete(item.id());
            var state = deleteFlow.presenter().state();
            if (state.budgetId() == null) {
                Feedback.error(state.message());
                return;
            }
            dialog.close();
            Feedback.success(state.message());
            refreshBudgets();
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        var actions = new HorizontalLayout(cancel, confirm);
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(content, actions);
        dialog.open();
    }

    private void updateSplitPreview(Paragraph preview, BrMoneyField salary, BrMoneyField current,
                                    BrMoneyField reserve) {
        try {
            BigDecimal salaryValue = salary.moneyValue().orElse(null);
            BigDecimal currentValue = current.isEmpty() ? BigDecimal.ZERO.setScale(2) : current.moneyValue().orElse(null);
            BigDecimal reserveValue = reserve.isEmpty() ? BigDecimal.ZERO.setScale(2) : reserve.moneyValue().orElse(null);
            if (salaryValue == null || currentValue == null || reserveValue == null) {
                preview.setText("Informe o salário e, se quiser, a divisão.");
                return;
            }
            if (currentValue.compareTo(salaryValue) > 0) {
                preview.setText("A conta corrente não pode ser maior que o salário.");
                return;
            }
            BigDecimal savings = salaryValue.subtract(currentValue);
            if (reserveValue.compareTo(savings) > 0) {
                preview.setText("A reserva não pode ser maior que a poupança.");
                return;
            }
            preview.setText("Poupança: " + money(savings)
                    + " · Disponível para categorias: " + money(savings.subtract(reserveValue)));
        } catch (IllegalArgumentException exception) {
            preview.setText("Use o formato 1.234,56.");
        }
    }

    private String money(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(BRAZIL).format(value);
    }

    private String stageRoute(BudgetListItem item) {
        return switch (item.stage()) {
            case "TRACKING" -> "budget/" + item.id() + "/tracking";
            default -> "budget/" + item.id() + "/planning";
        };
    }

    private String stageLabel(String stage) {
        return switch (stage) {
            case "CREATED" -> "Rascunho";
            case "PLANNING" -> "Planejamento";
            case "TRACKING" -> "Acompanhamento";
            default -> stage;
        };
    }

    private Badge stageBadge(String stage) {
        var badge = new Badge(stageLabel(stage), switch (stage) {
            case "CREATED" -> VaadinIcon.EDIT.create();
            case "PLANNING" -> VaadinIcon.CHART.create();
            case "TRACKING" -> VaadinIcon.CHECK_CIRCLE.create();
            default -> VaadinIcon.INFO_CIRCLE.create();
        });
        if ("CREATED".equals(stage)) badge.addThemeVariants(BadgeVariant.CONTRAST);
        else if ("PLANNING".equals(stage)) badge.addThemeVariants(BadgeVariant.WARNING);
        else if ("TRACKING".equals(stage)) badge.addThemeVariants(BadgeVariant.SUCCESS);
        return badge;
    }
}
