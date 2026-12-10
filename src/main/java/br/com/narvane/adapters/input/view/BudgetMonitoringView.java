package br.com.narvane.adapters.input.view;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import br.com.narvane.adapters.input.view.component.BalanceUpdateGridBuilder;
import br.com.narvane.adapters.input.view.component.BrMoneyField;
import br.com.narvane.adapters.input.view.component.BusyAction;
import br.com.narvane.adapters.input.view.component.ExpenseGridBuilder;
import br.com.narvane.adapters.input.view.component.Feedback;
import br.com.narvane.adapters.input.view.component.MonitoringChart;
import br.com.narvane.adapters.input.view.flow.BalanceUpdateFlow;
import com.github.appreciated.apexcharts.ApexCharts;
import br.com.narvane.adapters.input.view.flow.BudgetMonitoringFlow;
import br.com.narvane.adapters.input.view.flow.ExpenseFlow;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.BalanceUpdateItem;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.CategoryLine;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.DailyPoint;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.ExpenseItem;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.MonitoringView;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.WeekMonitoring;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "budget/:budgetId/tracking", layout = MainLayout.class)
@PageTitle("Acompanhamento | WeeklyBudget")
public class BudgetMonitoringView extends VerticalLayout implements BeforeEnterObserver {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final BudgetMonitoringFlow flow;
    private final ExpenseFlow expenseFlow;
    private final BalanceUpdateFlow balanceFlow;
    private final Clock clock;
    private final H1 title = new H1("Acompanhamento do orçamento");
    private final Paragraph period = new Paragraph();
    private final Paragraph dateLabel = new Paragraph();
    private final VerticalLayout totals = new VerticalLayout();
    private final HorizontalLayout monitoringActions = new HorizontalLayout();
    private final VerticalLayout generalChartHost = new VerticalLayout();
    private final VerticalLayout weekStack = new VerticalLayout();
    private UUID budgetId;

    public BudgetMonitoringView(BudgetMonitoringFlow flow, ExpenseFlow expenseFlow,
                                BalanceUpdateFlow balanceFlow, Clock clock) {
        this.flow = flow;
        this.expenseFlow = expenseFlow;
        this.balanceFlow = balanceFlow;
        this.clock = clock;
        setMaxWidth("1240px");
        setWidthFull();
        addClassName("page-shell");
        var back = new Button("Orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var eyebrow = new Span("ETAPA 3 · ACOMPANHAMENTO"); eyebrow.addClassName("eyebrow");
        var heading = new VerticalLayout(eyebrow, title, period, dateLabel);
        heading.addClassName("page-heading");
        var sectionHeading = new VerticalLayout(new H2("Semanas e categorias"),
                new Paragraph("Cada semana mostra quanto ainda pode ser gasto por dia em cada categoria."));
        sectionHeading.addClassName("section-heading");
        var balanceNote = new Paragraph("O gasto livre da conta corrente é reconhecido na data de cada atualização de saldo.");
        balanceNote.addClassName("soft-note");
        generalChartHost.setPadding(false);
        generalChartHost.setSpacing(false);
        generalChartHost.addClassName("monitoring-chart-card");
        var generalChartCard = new VerticalLayout(
                new H2("Orçamento previsto vs. gasto"),
                new Paragraph("Por semana, com a tendência das semanas já iniciadas."),
                generalChartHost);
        generalChartCard.addClassName("surface-card");
        generalChartCard.setPadding(true);
        generalChartCard.setWidthFull();
        weekStack.setPadding(false);
        weekStack.setSpacing(false);
        weekStack.addClassName("monitoring-week-stack");
        monitoringActions.setPadding(false);
        monitoringActions.setSpacing(true);
        monitoringActions.setWidthFull();
        monitoringActions.setJustifyContentMode(JustifyContentMode.END);
        monitoringActions.addClassName("monitoring-actions");
        add(back, heading, totals, monitoringActions, generalChartCard, balanceNote, sectionHeading, weekStack);
    }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        try {
            budgetId = UUID.fromString(event.getRouteParameters().get("budgetId").orElseThrow());
            flow.controller().open(budgetId, LocalDate.now(clock));
        } catch (IllegalArgumentException exception) {
            Feedback.error("Orçamento inválido.");
            event.forwardTo("");
            return;
        }
        renderState();
    }

    private void renderState() {
        MonitoringView view = flow.presenter().state();
        if (view == null) {
            Feedback.error(flow.presenter().errorMessage() == null ? "Não foi possível abrir o acompanhamento." : flow.presenter().errorMessage());
            getUI().ifPresent(ui -> ui.navigate(""));
            return;
        }
        title.setText("Acompanhamento · " + view.budgetName());
        period.setText("Período: " + view.startDate().format(DATE) + " até " + view.endDateExclusive().minusDays(1).format(DATE));
        dateLabel.setText("Hoje, " + view.asOfDate().format(FULL_DATE));
        totals.removeAll();
        BigDecimal planned = total(view, WeekMonitoring::planned);
        BigDecimal spent = total(view, WeekMonitoring::spent);
        BigDecimal available = total(view, WeekMonitoring::available);
        totals.add(metric("Saldo poupança", money(view.savingsBalance()),
                "Categorias de poupança disponíveis",
                view.savingsBalance().signum() >= 0 ? "amount-success" : "amount-danger"));
        totals.add(currentBalanceCard(view));
        var reserve = metric("Reserva transferida", money(view.reserveAmount()),
                "Fora do acompanhamento", "amount-muted");
        reserve.addClassName("metric-card-secondary");
        totals.add(reserve);
        var plannedCard = metric("Planejado", money(planned), "amount-muted");
        plannedCard.addClassName("metric-card-secondary");
        totals.add(plannedCard);
        var realized = metric("Realizado", money(spent), "amount-danger");
        realized.addClassName("metric-card-primary");
        totals.add(realized);
        var availableCard = metric("Disponível", money(available),
                available.signum() >= 0 ? "amount-success" : "amount-danger");
        availableCard.addClassName("metric-card-primary");
        totals.add(availableCard);
        totals.addClassName("summary-grid");
        renderMonitoringActions(view);
        generalChartHost.removeAll();
        generalChartHost.add(generalChart(view));
        weekStack.removeAll();
        view.weeks().forEach(week -> weekStack.add(weekSection(week, view)));
    }

    private BigDecimal total(MonitoringView view, java.util.function.Function<WeekMonitoring, BigDecimal> value) {
        return view.weeks().stream().map(value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void renderMonitoringActions(MonitoringView view) {
        monitoringActions.removeAll();
        var history = new Button("Histórico de ajustes", event -> openBalanceHistoryDialog(view));
        var list = new Button("Listar despesas", event -> openGeneralExpensesDialog());
        var adjust = new Button("Ajustar saldo", VaadinIcon.REFRESH.create(),
                event -> openBalanceFormDialog(view, null, null));
        adjust.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        monitoringActions.add(history, list, adjust);
    }

    private ApexCharts generalChart(MonitoringView view) {
        String[] categories = view.weeks().stream()
                .map(week -> "Semana " + (week.position() + 1))
                .toArray(String[]::new);
        Double[] planned = view.weeks().stream()
                .map(week -> week.planned().doubleValue())
                .toArray(Double[]::new);
        Double[] spent = view.weeks().stream()
                .map(week -> week.startDate().isAfter(view.asOfDate()) ? null : week.spent().doubleValue())
                .toArray(Double[]::new);
        Double[] trend = view.weeks().stream()
                .map(week -> week.trend() == null ? null : week.trend().doubleValue())
                .toArray(Double[]::new);
        return MonitoringChart.line(categories, planned, spent, trend, "Valor (R$)", 320);
    }

    private Component weekChart(WeekMonitoring week) {
        boolean movement = week.planned().signum() != 0 || week.spent().signum() != 0
                || week.recognizedFreeSpending().signum() != 0;
        if (!movement) {
            var empty = new Paragraph("Sem movimento nesta semana.");
            empty.addClassName("soft-note");
            return empty;
        }
        String[] categories = week.dailyPoints().stream()
                .map(this::dayLabel)
                .toArray(String[]::new);
        Double[] planned = week.dailyPoints().stream()
                .map(point -> point.planned().doubleValue())
                .toArray(Double[]::new);
        Double[] spent = week.dailyPoints().stream()
                .map(point -> point.spent() == null ? null : point.spent().doubleValue())
                .toArray(Double[]::new);
        Double[] trend = week.dailyPoints().stream()
                .map(point -> point.trend() == null ? null : point.trend().doubleValue())
                .toArray(Double[]::new);
        var title = new H3("Orçado vs. gasto por dia");
        title.addClassName("monitoring-chart-title");
        var wrapper = new VerticalLayout(title,
                MonitoringChart.line(categories, planned, spent, trend, "Valor (R$)", 220));
        wrapper.setPadding(false);
        wrapper.setSpacing(false);
        wrapper.addClassName("monitoring-chart-card");
        return wrapper;
    }

    private String dayLabel(DailyPoint point) {
        String weekday = point.date().getDayOfWeek().getDisplayName(TextStyle.SHORT, BRAZIL);
        return weekday + " " + point.date().format(DATE);
    }

    private VerticalLayout weekSection(WeekMonitoring week, MonitoringView view) {
        boolean currentWeek = isCurrentWeek(week, view.asOfDate());
        var date = new H2("Semana " + (week.position() + 1) + " · " + week.startDate().format(DATE)
                + "–" + week.endDateExclusive().minusDays(1).format(DATE));
        date.addClassName("monitoring-week-title");
        var heading = new HorizontalLayout(date);
        heading.setAlignItems(Alignment.CENTER);
        heading.addClassName("monitoring-week-heading");
        if (currentWeek) {
            var currentBadge = new Badge("Semana atual", VaadinIcon.CALENDAR.create());
            currentBadge.addThemeVariants(BadgeVariant.SUCCESS);
            heading.add(currentBadge);
        }
        var metrics = new Div();
        metrics.addClassName("monitoring-week-metrics");
        metrics.add(weekMetric("Disponível", money(week.available()),
                week.available().signum() >= 0 ? "amount-success" : "amount-danger"));
        metrics.add(weekMetric("Sugestão diária", suggestion(week.remainingDays(), week.dailySuggestion()), "amount-neutral"));
        metrics.add(weekMetric("Dias restantes", week.remainingDays() + (week.remainingDays() == 1 ? " dia" : " dias"), "amount-neutral"));
        var section = new VerticalLayout(heading, metrics);
        section.setPadding(false);
        section.setSpacing(false);
        section.addClassName("monitoring-week");
        if (currentWeek) section.addClassName("monitoring-week-current");
        section.add(weekChart(week));
        if (!week.savings().isEmpty()) section.add(savingsBlock(week));
        if (week.currentAccountPlanned().signum() != 0 || week.recognizedFreeSpending().signum() != 0) {
            section.add(currentAccountBlock(week, view));
        }
        var list = new Button("Listar despesas", event -> openWeekExpensesDialog(week));
        var add = new Button("Adicionar despesa", VaadinIcon.PLUS.create(),
                event -> openExpenseDialog(week, null, null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var footer = new HorizontalLayout(list, add);
        footer.addClassName("monitoring-week-footer");
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);
        section.add(footer);
        return section;
    }

    private VerticalLayout savingsBlock(WeekMonitoring week) {
        var heading = new H3("Poupança");
        heading.addClassName("monitoring-block-title");
        var block = new VerticalLayout(heading);
        block.setPadding(false);
        block.setSpacing(false);
        block.addClassName("monitoring-block");
        var table = new Div();
        table.addClassName("monitoring-table");
        table.add(rowHeader());
        for (CategoryLine line : week.savings()) table.add(categoryRow(line, week));
        block.add(table);
        return block;
    }

    private VerticalLayout currentAccountBlock(WeekMonitoring week, MonitoringView view) {
        var heading = new H3("Conta corrente");
        heading.addClassName("monitoring-block-title");
        var block = new VerticalLayout(heading);
        block.setPadding(false);
        block.setSpacing(false);
        block.addClassName("monitoring-block");
        BigDecimal planned = week.currentAccountPlanned();
        BigDecimal available = planned.subtract(week.recognizedFreeSpending());
        boolean updated = hasUpdateInWeek(week, view);
        String recognizedClass = week.recognizedFreeSpending().signum() > 0 ? "amount-danger"
                : week.recognizedFreeSpending().signum() < 0 ? "amount-success" : "amount-neutral";
        var summary = new Div();
        summary.addClassName("monitoring-account-summary");
        summary.add(weekMetric("Planejado na semana", money(planned), "amount-neutral"));
        summary.add(weekMetric("Gasto livre reconhecido",
                updated ? money(week.recognizedFreeSpending()) : "—", recognizedClass));
        summary.add(weekMetric("Disponível", money(available),
                available.signum() >= 0 ? "amount-success" : "amount-danger"));
        block.add(summary);
        return block;
    }

    private boolean hasUpdateInWeek(WeekMonitoring week, MonitoringView view) {
        return view.balanceUpdates().stream()
                .anyMatch(update -> !update.effectiveOn().isBefore(week.startDate())
                        && update.effectiveOn().isBefore(week.endDateExclusive()));
    }

    private Div rowHeader() {
        var row = new Div();
        row.addClassNames("monitoring-row", "monitoring-row-head");
        row.add(cellHeader("Categoria", "monitoring-cell-name"));
        row.add(cellHeader("Planejado", ""));
        row.add(cellHeader("Realizado", ""));
        row.add(cellHeader("Disponível", ""));
        row.add(cellHeader("Sugestão/dia", ""));
        return row;
    }

    private Span cellHeader(String text, String extraClass) {
        var span = new Span(text);
        span.addClassName("monitoring-cell");
        if (!extraClass.isBlank()) span.addClassName(extraClass);
        return span;
    }

    private Div categoryRow(CategoryLine line, WeekMonitoring week) {
        var row = new Div();
        row.addClassName("monitoring-row");
        var addExpense = new Button(VaadinIcon.PLUS.create(),
                event -> openExpenseDialog(week, null, line, null));
        addExpense.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        addExpense.addClassName("monitoring-row-add");
        addExpense.setAriaLabel("Adicionar despesa em " + line.name());
        addExpense.getElement().setAttribute("title", "Adicionar despesa");
        var name = new Div(new Span(line.name()), addExpense);
        name.addClassNames("monitoring-cell", "monitoring-cell-name");
        row.add(name);
        row.add(valueCell("Planejado", money(line.planned()), "amount-neutral"));
        row.add(valueCell("Realizado", money(line.spent()), "amount-danger"));
        row.add(valueCell("Disponível", money(line.available()),
                line.available().signum() >= 0 ? "amount-success" : "amount-danger"));
        row.add(valueCell("Sugestão/dia", suggestion(week.remainingDays(), line.dailySuggestion()), "amount-neutral"));
        return row;
    }

    private Div valueCell(String label, String value, String amountClass) {
        var cell = new Div();
        cell.addClassName("monitoring-cell");
        var caption = new Span(label);
        caption.addClassName("monitoring-cell-label");
        var text = new Span(value);
        text.addClassName("monitoring-cell-value");
        if (!amountClass.isBlank()) text.addClassName(amountClass);
        cell.add(caption, text);
        return cell;
    }

    private Div weekMetric(String label, String value, String valueClass) {
        var item = new Div();
        item.addClassName("monitoring-week-metric");
        var caption = new Span(label);
        caption.addClassName("monitoring-week-metric-label");
        var text = new Span(value);
        text.addClassName("monitoring-week-metric-value");
        if (!valueClass.isBlank()) text.addClassName(valueClass);
        item.add(caption, text);
        return item;
    }

    private void openWeekExpensesDialog(WeekMonitoring week) {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Despesas · " + weekLabel(week));
        dialog.setWidth("min(1040px, calc(100vw - 32px))");
        var host = new VerticalLayout();
        host.setPadding(false);
        host.setSpacing(false);
        host.setWidthFull();
        Runnable refresh = () -> refreshWeekExpenses(flow.presenter().state(), week, host);
        refreshOnResize(dialog, refresh);
        var close = new Button("Fechar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var actions = new HorizontalLayout(busy, close);
        actions.setAlignItems(Alignment.CENTER);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(host);
        dialog.getFooter().add(actions);
        dialog.open();
        BusyAction.run(this, busy, refresh);
    }

    private void refreshWeekExpenses(MonitoringView view, WeekMonitoring week, VerticalLayout host) {
        host.removeAll();
        host.add(ExpenseGridBuilder.build(
                view.expenses().stream().filter(expense -> fallsIn(expense, week)).toList(),
                null,
                compactWindow(),
                expense -> openExpenseDialog(week, expense,
                        () -> refreshWeekExpenses(flow.presenter().state(), week, host)),
                expense -> confirmExpenseDelete(expense,
                        () -> refreshWeekExpenses(flow.presenter().state(), week, host)),
                "Nenhuma despesa nesta semana."));
    }

    private void openGeneralExpensesDialog() {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Despesas do orçamento");
        dialog.setWidth("min(1040px, calc(100vw - 32px))");
        var host = new VerticalLayout();
        host.setPadding(false);
        host.setSpacing(false);
        host.setWidthFull();
        Runnable refresh = () -> refreshGeneralExpenses(flow.presenter().state(), host);
        refreshOnResize(dialog, refresh);
        var close = new Button("Fechar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var actions = new HorizontalLayout(busy, close);
        actions.setAlignItems(Alignment.CENTER);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(host);
        dialog.getFooter().add(actions);
        dialog.open();
        BusyAction.run(this, busy, refresh);
    }

    private void refreshGeneralExpenses(MonitoringView view, VerticalLayout host) {
        host.removeAll();
        host.add(ExpenseGridBuilder.build(
                view.expenses(),
                expense -> weekNumberLabel(view, expense.spentOn()),
                compactWindow(),
                expense -> openExpenseDialog(weekOf(view, expense.spentOn()), expense,
                        () -> refreshGeneralExpenses(flow.presenter().state(), host)),
                expense -> confirmExpenseDelete(expense,
                        () -> refreshGeneralExpenses(flow.presenter().state(), host)),
                "Nenhuma despesa registrada."));
    }

    private boolean compactWindow() {
        return getUI().map(ui -> {
            var size = ui.getPage().windowSizeSignal().peek();
            return size != null && size.width() < 720;
        }).orElse(false);
    }

    private void refreshOnResize(Dialog dialog, Runnable refresh) {
        boolean[] compact = {compactWindow()};
        var registration = getUI().map(ui -> ui.getPage().addBrowserWindowResizeListener(event -> {
            boolean now = event.getWidth() < 720;
            if (now != compact[0]) {
                compact[0] = now;
                refresh.run();
            }
        })).orElse(null);
        dialog.addOpenedChangeListener(event -> {
            if (!event.isOpened() && registration != null) registration.remove();
        });
    }

    private void openExpenseDialog(WeekMonitoring origin, ExpenseItem existing, Runnable onChanged) {
        openExpenseDialog(origin, existing, null, onChanged);
    }

    private void openExpenseDialog(WeekMonitoring origin, ExpenseItem existing, CategoryLine initialCategory,
                                   Runnable onChanged) {
        MonitoringView view = flow.presenter().state();
        List<CategoryLine> savings = savingsCategories(view);
        if (existing == null && savings.isEmpty()) {
            Feedback.info("Este orçamento não tem categorias de poupança.");
            return;
        }
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle(existing == null ? "Adicionar despesa" : "Editar despesa");
        dialog.setWidth("min(560px, calc(100vw - 32px))");
        var category = new ComboBox<CategoryLine>("Categoria");
        category.setItems(savings);
        category.setItemLabelGenerator(CategoryLine::name);
        category.setWidthFull();
        if (existing != null) {
            savings.stream().filter(line -> line.id().equals(existing.categoryId())).findFirst().ifPresent(category::setValue);
        } else if (initialCategory != null) {
            savings.stream().filter(line -> line.id().equals(initialCategory.id())).findFirst().ifPresent(category::setValue);
        }
        var date = new DatePicker("Data da despesa");
        date.setLocale(BRAZIL);
        date.setWidthFull();
        date.setValue(existing != null ? existing.spentOn() : defaultExpenseDate(origin, view.asOfDate()));
        var amount = new BrMoneyField("Valor");
        amount.setWidthFull();
        if (existing != null) amount.setMoneyValue(existing.amount());
        var description = new TextField("Descrição (opcional)");
        description.setMaxLength(240);
        description.setWidthFull();
        if (existing != null) description.setValue(existing.description());
        var cancel = new Button("Cancelar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var save = new Button("Salvar", VaadinIcon.CHECK.create(), event -> {
            if (category.isEmpty()) { category.setErrorMessage("Selecione a categoria."); category.setInvalid(true); return; }
            if (date.isEmpty()) { date.setErrorMessage("Informe a data da despesa."); date.setInvalid(true); return; }
            if (!amount.validateRequired()) return;
            BusyAction.run(this, busy, () -> {
                expenseFlow.controller().save(budgetId, existing == null ? null : existing.id(), category.getValue().id(),
                        date.getValue(), amount.moneyValue().orElseThrow(), description.getValue());
                var result = expenseFlow.presenter().state();
                if (result.error()) { Feedback.error(result.message()); return; }
                dialog.close();
                Feedback.success(result.message());
                flow.controller().open(budgetId, LocalDate.now(clock));
                renderState();
                if (onChanged != null) onChanged.run();
            }, event.getSource());
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, busy, save);
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        actions.setWidthFull();
        var form = new VerticalLayout(category, date, amount, description, actions);
        form.setPadding(false);
        form.setSpacing(true);
        form.setWidthFull();
        form.addClassName("monitoring-expense-form");
        dialog.add(form);
        dialog.open();
    }

    private void confirmExpenseDelete(ExpenseItem expense, Runnable onChanged) {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Remover despesa?");
        dialog.add(new Paragraph("Esta despesa será removida do orçamento atual."));
        var cancel = new Button("Cancelar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var remove = new Button("Remover", VaadinIcon.TRASH.create(), event -> BusyAction.run(this, busy, () -> {
            expenseFlow.controller().delete(budgetId, expense.id());
            var result = expenseFlow.presenter().state();
            if (result.error()) { Feedback.error(result.message()); return; }
            dialog.close();
            Feedback.success(result.message());
            flow.controller().open(budgetId, LocalDate.now(clock));
            renderState();
            if (onChanged != null) onChanged.run();
        }, event.getSource()));
        remove.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, busy, remove);
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        actions.setWidthFull();
        dialog.add(actions);
        dialog.open();
    }

    private List<CategoryLine> savingsCategories(MonitoringView view) {
        return view.weeks().isEmpty() ? List.of() : view.weeks().getFirst().savings();
    }

    private WeekMonitoring weekOf(MonitoringView view, LocalDate date) {
        return view.weeks().stream()
                .filter(week -> !date.isBefore(week.startDate()) && date.isBefore(week.endDateExclusive()))
                .findFirst().orElse(null);
    }

    private boolean fallsIn(ExpenseItem expense, WeekMonitoring week) {
        return !expense.spentOn().isBefore(week.startDate()) && expense.spentOn().isBefore(week.endDateExclusive());
    }

    private LocalDate defaultExpenseDate(WeekMonitoring week, LocalDate asOfDate) {
        if (week == null) return asOfDate;
        return !asOfDate.isBefore(week.startDate()) && asOfDate.isBefore(week.endDateExclusive())
                ? asOfDate : week.startDate();
    }

    private String weekLabel(WeekMonitoring week) {
        return "Semana " + (week.position() + 1) + " · " + week.startDate().format(DATE)
                + "–" + week.endDateExclusive().minusDays(1).format(DATE);
    }

    private String weekNumberLabel(MonitoringView view, LocalDate date) {
        WeekMonitoring week = weekOf(view, date);
        return week == null ? "Fora do período" : "Semana " + (week.position() + 1);
    }

    private boolean isCurrentWeek(WeekMonitoring week, LocalDate asOfDate) {
        return !asOfDate.isBefore(week.startDate()) && asOfDate.isBefore(week.endDateExclusive());
    }

    private String suggestion(int remainingDays, BigDecimal value) {
        return remainingDays == 0 ? "—" : money(value);
    }

    private VerticalLayout metric(String label, String amount, String amountClass) {
        var card = new VerticalLayout(new Paragraph(label), new H3(amount));
        card.getComponentAt(1).addClassName(amountClass);
        card.addClassName("metric-card"); card.setPadding(true); card.setSpacing(false);
        return card;
    }

    private VerticalLayout metric(String label, String amount, String hint, String amountClass) {
        var card = new VerticalLayout(new Paragraph(label), new H3(amount), new Paragraph(hint));
        card.getComponentAt(1).addClassName(amountClass);
        card.getComponentAt(2).addClassName("metric-hint");
        card.addClassName("metric-card"); card.setPadding(true); card.setSpacing(false);
        return card;
    }

    private VerticalLayout currentBalanceCard(MonitoringView view) {
        String hint = view.lastBalanceUpdateDate() == null
                ? "Saldo inicial planejado"
                : "Atualizado em " + view.lastBalanceUpdateDate().format(FULL_DATE);
        return metric("Saldo corrente", money(view.currentBalance()), hint,
                view.currentBalance().signum() >= 0 ? "amount-neutral" : "amount-danger");
    }

    private void openBalanceFormDialog(MonitoringView view, BalanceUpdateItem existing, Runnable onSaved) {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle(existing == null ? "Nova atualização de saldo" : "Editar atualização de saldo");
        dialog.setWidth("min(560px, calc(100vw - 32px))");
        var date = new DatePicker("Data da atualização");
        date.setLocale(BRAZIL);
        date.setWidthFull();
        date.setValue(existing != null ? existing.effectiveOn() : defaultBalanceDate(view));
        var balance = new BrMoneyField("Saldo da conta corrente");
        balance.setWidthFull();
        if (existing != null) balance.setMoneyValue(existing.balance());
        var cancel = new Button("Cancelar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var save = new Button("Salvar", VaadinIcon.CHECK.create(), event -> {
            if (date.isEmpty()) {
                date.setErrorMessage("Informe a data da atualização.");
                date.setInvalid(true);
                return;
            }
            if (!balance.validateRequired()) return;
            BigDecimal newBalance = balance.moneyValue().orElseThrow();
            Runnable persist = () -> BusyAction.run(this, busy, () -> {
                balanceFlow.controller().update(budgetId, existing == null ? null : existing.id(),
                        date.getValue(), newBalance);
                var result = balanceFlow.presenter().state();
                if (result.error()) {
                    Feedback.error(result.message());
                    return;
                }
                dialog.close();
                Feedback.success(result.message());
                flow.controller().open(budgetId, LocalDate.now(clock));
                renderState();
                if (onSaved != null) onSaved.run();
            }, event.getSource());
            if (newBalance.compareTo(view.currentBalance()) > 0) {
                confirmSurplus(persist, newBalance.subtract(view.currentBalance()));
            } else {
                persist.run();
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, busy, save);
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        actions.setWidthFull();
        var note = new Paragraph("Informe o saldo absoluto da conta corrente no dia. O gasto livre é calculado entre uma atualização e a seguinte.");
        note.addClassName("soft-note");
        var form = new VerticalLayout(note, date, balance, actions);
        form.setPadding(false);
        form.setSpacing(true);
        form.setWidthFull();
        form.addClassName("monitoring-balance-form");
        dialog.add(form);
        dialog.open();
    }

    private void confirmSurplus(Runnable onConfirm, BigDecimal surplus) {
        var confirm = new Dialog();
        confirm.setCloseOnOutsideClick(false);
        confirm.setHeaderTitle("Saldo acima do observado");
        var message = new Paragraph("O saldo informado é " + money(surplus)
                + " maior que o observado anteriormente. Confira a conta corrente e transfira o excedente para a reserva.");
        var back = new Button("Voltar", event -> confirm.close());
        var proceed = new Button("Continuar", VaadinIcon.CHECK.create(), event -> {
            confirm.close();
            onConfirm.run();
        });
        proceed.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(back, proceed);
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        actions.setWidthFull();
        confirm.add(message);
        confirm.getFooter().add(actions);
        confirm.open();
    }

    private void openBalanceHistoryDialog(MonitoringView view) {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Histórico de ajustes");
        dialog.setWidth("min(880px, calc(100vw - 32px))");
        var host = new VerticalLayout();
        host.setPadding(false);
        host.setSpacing(false);
        host.setWidthFull();
        Runnable refresh = () -> refreshBalanceHistory(flow.presenter().state(), host, dialog);
        refreshOnResize(dialog, refresh);
        var close = new Button("Fechar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var actions = new HorizontalLayout(busy, close);
        actions.setAlignItems(Alignment.CENTER);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(host);
        dialog.getFooter().add(actions);
        dialog.open();
        BusyAction.run(this, busy, refresh);
    }

    private void refreshBalanceHistory(MonitoringView view, VerticalLayout host, Dialog dialog) {
        host.removeAll();
        if (view == null) return;
        host.add(BalanceUpdateGridBuilder.build(
                view.balanceUpdates().reversed(),
                compactWindow(),
                update -> openBalanceFormDialog(view, update,
                        () -> refreshBalanceHistory(flow.presenter().state(), host, dialog)),
                update -> confirmDeleteBalance(update,
                        () -> refreshBalanceHistory(flow.presenter().state(), host, dialog)),
                "Nenhuma atualização de saldo registrada."));
    }

    private void confirmDeleteBalance(BalanceUpdateItem update, Runnable onChanged) {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Remover atualização de saldo?");
        dialog.add(new Paragraph("O gasto livre das atualizações seguintes será recalculado."));
        var cancel = new Button("Cancelar", event -> dialog.close());
        var busy = BusyAction.indicator();
        var remove = new Button("Remover", VaadinIcon.TRASH.create(), event -> BusyAction.run(this, busy, () -> {
            balanceFlow.controller().delete(budgetId, update.id());
            var result = balanceFlow.presenter().state();
            if (result.error()) {
                Feedback.error(result.message());
                return;
            }
            dialog.close();
            Feedback.success(result.message());
            flow.controller().open(budgetId, LocalDate.now(clock));
            renderState();
            if (onChanged != null) onChanged.run();
        }, event.getSource()));
        remove.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        var actions = new HorizontalLayout(cancel, busy, remove);
        actions.setAlignItems(Alignment.CENTER);
        actions.setJustifyContentMode(JustifyContentMode.END);
        actions.setWidthFull();
        dialog.add(actions);
        dialog.open();
    }

    private LocalDate defaultBalanceDate(MonitoringView view) {
        return view.asOfDate().isBefore(view.startDate()) ? view.startDate()
                : view.asOfDate().isBefore(view.endDateExclusive()) ? view.asOfDate()
                : view.endDateExclusive().minusDays(1);
    }

    private String money(BigDecimal value) { return java.text.NumberFormat.getCurrencyInstance(BRAZIL).format(value); }
}
