package br.com.narvane.adapters.input.view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import br.com.narvane.adapters.input.view.component.BrMoneyField;
import br.com.narvane.adapters.input.view.component.WeekRhythm;
import br.com.narvane.adapters.input.view.flow.BudgetPlanningFlow;
import br.com.narvane.adapters.input.view.flow.ChangeBudgetStageFlow;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort.CategoryPlan;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort.PlanningView;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort.WeekPlan;
import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.WeekBoundaryMode;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "budget/:budgetId/planning", layout = MainLayout.class)
@PageTitle("Planejamento semanal | Narvane")
public class BudgetPlanningView extends VerticalLayout implements BeforeEnterObserver {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM");
    private final BudgetPlanningFlow planFlow;
    private final ChangeBudgetStageFlow stageFlow;
    private final Clock clock;
    private final H1 title = new H1("Planejamento do orçamento");
    private final Paragraph period = new Paragraph();
    private final Div monthMap = new Div();
    private final Div monthMapTrack = new Div();
    private final BrMoneyField currentAccount = new BrMoneyField("Conta corrente");
    private final BrMoneyField reserve = new BrMoneyField("Reserva transferida");
    private final Paragraph splitHint = new Paragraph();
    private final Paragraph splitWarning = new Paragraph();
    private final VerticalLayout splitSummary = new VerticalLayout();
    private final Paragraph summaryHint = new Paragraph();
    private final VerticalLayout weeklySummary = new VerticalLayout();
    private final VerticalLayout categories = new VerticalLayout();
    private final RadioButtonGroup<WeekBoundaryMode> weekMode = new RadioButtonGroup<>();
    private final Span liveRegion = new Span();
    private final Map<UUID, CategoryCardRefs> categoryRefs = new HashMap<>();
    private final Map<UUID, WeekSummaryRefs> summaryRefs = new HashMap<>();
    private final Map<UUID, MonthMapChipRefs> monthMapRefs = new HashMap<>();
    private UUID budgetId;
    private boolean loading;
    private BigDecimal lastUnallocated = BigDecimal.ZERO;

    public BudgetPlanningView(BudgetPlanningFlow planFlow, ChangeBudgetStageFlow stageFlow, Clock clock) {
        this.planFlow = planFlow;
        this.stageFlow = stageFlow;
        this.clock = clock;
        setMaxWidth("1240px");
        setWidthFull();
        addClassName("page-shell");
        var back = new Button("Orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        weekMode.setLabel("Como dividir as semanas");
        weekMode.setItems(WeekBoundaryMode.GROUP_SHORT_EDGES, WeekBoundaryMode.KEEP_SHORT_EDGES);
        weekMode.setItemLabelGenerator(mode -> mode == WeekBoundaryMode.GROUP_SHORT_EDGES
                ? "Agrupar bordas curtas (padrão)" : "Manter bordas curtas separadas");
        weekMode.addValueChangeListener(event -> {
            if (loading || event.getValue() == null || budgetId == null) return;
            PlanningView state = planFlow.presenter().state();
            boolean customWeights = state != null && state.categories().stream()
                    .flatMap(category -> category.weeks().stream())
                    .anyMatch(week -> week.weight() != 100);
            if (customWeights) {
                confirmWeekModeChange(event.getValue());
            } else {
                changeWeekMode(event.getValue());
            }
        });
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var eyebrow = new Span("ETAPA 2 · DISTRIBUIÇÃO"); eyebrow.addClassName("eyebrow");

        monthMap.addClassName("month-map");
        var mapHeader = new Div();
        mapHeader.addClassName("month-map-header");
        var mapLabel = new Span("Mapa do mês"); mapLabel.addClassName("month-map-label");
        var mapHint = new Span("soma de todas as categorias da semana"); mapHint.addClassName("month-map-hint");
        mapHeader.add(mapLabel, mapHint);
        monthMapTrack.addClassName("month-map-track");
        monthMapTrack.getElement().setAttribute("role", "list");
        monthMap.add(mapHeader, monthMapTrack);

        var heading = new VerticalLayout(eyebrow, title, period, monthMap);
        heading.addClassName("page-heading");

        currentAccount.setWidth("min(240px, 100%)");
        currentAccount.setHelperText("Quanto do salário fica para os gastos livres.");
        reserve.setWidth("min(240px, 100%)");
        reserve.setHelperText("Sai da poupança e não vira categoria.");
        var saveSplit = new Button("Salvar divisão", VaadinIcon.CHECK.create(), event -> saveSplit());
        saveSplit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var splitFields = new HorizontalLayout(currentAccount, reserve);
        splitFields.addClassName("mobile-wrap");
        splitFields.setWidthFull();
        splitFields.setFlexGrow(1, currentAccount, reserve);
        var splitActions = new HorizontalLayout(saveSplit);
        splitActions.setWidthFull();
        splitActions.setJustifyContentMode(JustifyContentMode.END);
        splitHint.addClassName("soft-note");
        splitWarning.addClassName("planning-warning");
        splitWarning.setVisible(false);
        splitSummary.addClassName("summary-grid");
        var splitCard = new VerticalLayout(new H3("Divisão do salário"),
                new Paragraph("Reparta o salário entre conta corrente e poupança, e reserve uma parte da poupança para outros fundos."),
                splitFields, splitActions, splitHint, splitSummary, splitWarning);
        splitCard.addClassName("surface-card");
        splitCard.addClassName("planning-split");
        splitCard.setPadding(true);

        weeklySummary.setPadding(false);
        weeklySummary.setSpacing(false);
        summaryHint.addClassName("soft-note");
        var weeklyCard = new VerticalLayout(new H3("Resumo das semanas"),
                new Paragraph("Total planejado por semana, separado entre conta corrente e poupança."),
                summaryHint, weeklySummary);
        weeklyCard.addClassName("surface-card");
        weeklyCard.setPadding(true);

        var modeCard = new VerticalLayout(new H3("Ritmo das semanas"),
                new Paragraph("A distribuição inicial considera os dias de cada semana. Ajuste os pesos por categoria usando + e − (10 pontos percentuais por clique)."), weekMode);
        modeCard.addClassName("surface-card"); modeCard.setPadding(true);
        categories.setPadding(false);
        categories.addClassName("category-stack");
        var autoSaveNote = new Paragraph("Os pesos são salvos automaticamente. A divisão do salário e os dados da categoria são salvos ao usar os botões de confirmação.");
        autoSaveNote.addClassName("soft-note");

        liveRegion.addClassName("sr-only");
        liveRegion.getElement().setAttribute("aria-live", "polite");
        liveRegion.getElement().setAttribute("aria-atomic", "true");

        add(back, heading, actions(), autoSaveNote, splitCard, weeklyCard, modeCard, categories, actions(), liveRegion);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        try {
            budgetId = UUID.fromString(event.getRouteParameters().get("budgetId").orElseThrow());
        } catch (IllegalArgumentException exception) {
            Notification.show("Orçamento inválido.");
            event.forwardTo("");
            return;
        }
        planFlow.controller().open(budgetId);
        if (planFlow.presenter().state() == null) {
            Notification.show(planFlow.presenter().errorMessage() == null ? "Não foi possível abrir o planejamento." : planFlow.presenter().errorMessage());
            event.forwardTo("");
            return;
        }
        renderState();
    }

    private HorizontalLayout actions() {
        var backToBudgets = new Button("Voltar para orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        var consolidate = new Button("Consolidar distribuição", VaadinIcon.CHECK.create(), event -> confirmConsolidation());
        consolidate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var row = new HorizontalLayout(backToBudgets, consolidate);
        row.addClassName("planning-action-bar");
        row.addClassName("mobile-wrap");
        row.setWidthFull();
        row.setJustifyContentMode(JustifyContentMode.END);
        return row;
    }

    private void renderState() {
        PlanningView view = planFlow.presenter().state();
        if (view == null) {
            Notification.show(planFlow.presenter().errorMessage());
            return;
        }
        categoryRefs.clear();
        summaryRefs.clear();
        monthMapRefs.clear();

        title.setText("Planejamento · " + view.budgetName());
        period.setText("Período: " + view.startDate().format(DATE) + " até " + view.endDateExclusive().minusDays(1).format(DATE));

        BigDecimal current = view.currentAccountAmount();
        BigDecimal reserveValue = view.reserveAmount();
        BigDecimal salary = view.salaryReference();
        BigDecimal savings = salary.subtract(current);
        BigDecimal available = savings.subtract(reserveValue);
        List<CategoryPlan> savingsCategories = view.categories().stream()
                .filter(category -> category.accountType() == AccountType.SAVINGS)
                .toList();
        BigDecimal distributed = savingsCategories.stream()
                .map(CategoryPlan::plannedTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal unallocated = available.subtract(distributed);
        lastUnallocated = unallocated;

        if (unallocated.signum() > 0) {
            splitWarning.setText("Ainda há " + money(unallocated) + " não distribuído na poupança.");
            splitWarning.setVisible(true);
            splitWarning.removeClassName("planning-warning-danger");
            splitWarning.addClassName("planning-warning");
        } else if (unallocated.signum() < 0) {
            splitWarning.setText("As categorias passam do disponível em " + money(unallocated.abs()) + ".");
            splitWarning.setVisible(true);
            splitWarning.removeClassName("planning-warning");
            splitWarning.addClassName("planning-warning-danger");
        } else {
            splitWarning.setVisible(false);
        }

        currentAccount.setMoneyValue(current);
        reserve.setMoneyValue(reserveValue);
        splitHint.setText("Salário de referência: " + money(salary)
                + " · A divisão pode ser ajustada antes da consolidação.");
        splitSummary.removeAll();
        splitSummary.add(
                metric("Poupança", money(savings), "Salário menos conta corrente", "amount-neutral"),
                metric("Disponível para categorias", money(available), "Poupança menos reserva", "amount-neutral"),
                metric("Distribuído nas categorias", money(distributed), "Soma das categorias de poupança", "amount-neutral"),
                metric(unallocated.signum() >= 0 ? "Não distribuído" : "Acima do disponível",
                        (unallocated.signum() >= 0 ? "" : "−") + money(unallocated.abs()),
                        unallocated.signum() >= 0 ? "Ainda falta distribuir" : "As categorias passam do disponível",
                        unallocated.signum() >= 0 ? "amount-success" : "amount-danger"));
        loading = true;
        weekMode.setValue(view.weekBoundaryMode());
        loading = false;

        Map<UUID, WeekSummary> summaries = weekSummaries(view);
        BigDecimal periodAverage = periodAverage(summaries);
        summaryHint.setText("Média do período: " + money(periodAverage)
                + "/dia. A cor compara cada semana com essa média.");
        renderMonthMap(summaries, periodAverage);
        weeklySummary.removeAll();
        weeklySummary.add(rhythmLegend(), weeklySummaryCards(summaries, periodAverage));

        categories.removeAll();
        view.categories().stream()
                .filter(category -> category.accountType() == AccountType.CURRENT_ACCOUNT)
                .findFirst()
                .ifPresent(category -> categories.add(currentAccountCard(category)));
        var savingsHeading = new VerticalLayout(new H2("Categorias de poupança"),
                new Paragraph("Distribua o disponível entre as categorias. O que não for distribuído fica visível na divisão do salário."));
        savingsHeading.addClassName("section-heading");
        savingsHeading.addClassName("planning-section-heading");
        categories.add(savingsHeading);
        if (savingsCategories.isEmpty()) {
            var note = new Paragraph("Nenhuma categoria de poupança neste orçamento.");
            note.addClassName("soft-note");
            categories.add(note);
        } else {
            savingsCategories.forEach(category -> categories.add(categoryCard(category)));
        }
    }

    private VerticalLayout currentAccountCard(CategoryPlan category) {
        var refs = new CategoryCardRefs();
        categoryRefs.put(category.id(), refs);
        var heading = new H3("Conta corrente");
        var name = new H3(category.name());
        var total = new H3(money(category.plannedTotal()));
        total.addClassName("week-amount");
        var account = accountBadge(category.accountType());
        var line = new HorizontalLayout(name, total, account);
        line.setAlignItems(Alignment.CENTER);
        line.addClassName("mobile-wrap");
        refs.reference = new Paragraph();
        refs.reference.addClassName("category-reference");
        updateCategoryReference(refs, category);
        var card = new VerticalLayout(heading, line,
                new Paragraph("O total é definido na divisão do salário. Ajuste o ritmo das semanas usando + e − (10 pontos percentuais por clique)."),
                refs.reference);
        card.addClassName("surface-card");
        card.setPadding(true);
        var weeks = new Div();
        weeks.addClassName("week-grid");
        BigDecimal categoryAverage = WeekRhythm.averageDaily(categorySamples(category));
        for (WeekPlan week : category.weeks()) {
            WeekCardRefs weekRefs = weekCard(category, week, categoryAverage);
            weeks.add(weekRefs.card);
            refs.weeks.put(week.id(), weekRefs);
        }
        card.add(weeks);
        return card;
    }

    private VerticalLayout categoryCard(CategoryPlan category) {
        var refs = new CategoryCardRefs();
        categoryRefs.put(category.id(), refs);
        var name = new TextField("Categoria");
        name.setValue(category.name());
        name.setWidth("min(260px, 100%)");
        var total = new BrMoneyField("Total da categoria");
        total.setMoneyValue(category.plannedTotal());
        total.setWidth("min(240px, 100%)");
        var account = accountBadge(category.accountType());
        var save = new Button("Salvar categoria", VaadinIcon.CHECK.create(), event -> {
            if (name.isEmpty()) {
                name.setErrorMessage("Informe um nome."); name.setInvalid(true); return;
            }
            if (!total.validateRequired()) return;
            planFlow.controller().updateCategory(budgetId, category.id(), name.getValue(), total.moneyValue().orElseThrow());
            renderState();
            Notification.show("Categoria atualizada.");
        });
        save.addClassName("category-save");
        var titleRow = new HorizontalLayout(new H3("Ajustar categoria"), account);
        titleRow.setAlignItems(Alignment.CENTER);
        titleRow.addClassName("mobile-wrap");
        var heading = new HorizontalLayout(name, total, save);
        heading.addClassName("mobile-wrap");
        heading.setWidthFull();
        heading.setAlignItems(Alignment.END);
        heading.setFlexGrow(1, name);
        refs.reference = new Paragraph();
        refs.reference.addClassName("category-reference");
        updateCategoryReference(refs, category);
        var card = new VerticalLayout(titleRow, heading, refs.reference);
        card.addClassName("surface-card"); card.setPadding(true);
        var weeks = new Div(); weeks.addClassName("week-grid");
        BigDecimal categoryAverage = WeekRhythm.averageDaily(categorySamples(category));
        for (WeekPlan week : category.weeks()) {
            WeekCardRefs weekRefs = weekCard(category, week, categoryAverage);
            weeks.add(weekRefs.card);
            refs.weeks.put(week.id(), weekRefs);
        }
        card.add(weeks);
        return card;
    }

    private Badge accountBadge(AccountType type) {
        var account = new Badge(type == AccountType.CURRENT_ACCOUNT
                ? "Conta corrente · gasto livre" : "Poupança · despesa acompanhada",
                type == AccountType.CURRENT_ACCOUNT ? VaadinIcon.CASH.create() : VaadinIcon.PIGGY_BANK.create());
        account.addThemeVariants(type == AccountType.CURRENT_ACCOUNT ? BadgeVariant.SUCCESS : BadgeVariant.CONTRAST);
        return account;
    }

    private Div rhythmLegend() {
        var legend = new Div();
        legend.addClassName("rhythm-legend");
        legend.add(legendItem("Apertada", "1"), legendItem("Equilibrada", "3"), legendItem("Folgada", "5"));
        var note = new Span("· no resumo, a cor é o total planejado da semana");
        note.addClassName("rhythm-legend-note");
        legend.add(note);
        return legend;
    }

    private Span legendItem(String label, String level) {
        var item = new Span();
        item.addClassName("rhythm-legend-item");
        var swatch = new Span();
        swatch.addClassName("rhythm-swatch");
        swatch.getElement().setAttribute("data-rhythm", level);
        item.add(swatch, new Span(label));
        return item;
    }

    private Div weeklySummaryCards(Map<UUID, WeekSummary> summaries, BigDecimal periodAverage) {
        var grid = new Div();
        grid.addClassName("week-grid");
        summaries.values().stream()
                .sorted(Comparator.comparingInt(WeekSummary::position))
                .forEach(summary -> grid.add(weekSummaryCard(summary, periodAverage)));
        return grid;
    }

    private VerticalLayout weekSummaryCard(WeekSummary summary, BigDecimal periodAverage) {
        boolean currentWeek = isCurrentWeek(summary.startDate(), summary.endDateExclusive());
        var label = new H3("Semana " + (summary.position() + 1));
        var titleRow = new HorizontalLayout(label);
        titleRow.setAlignItems(Alignment.CENTER);
        if (currentWeek) titleRow.add(currentWeekBadge());
        var dates = new Paragraph(summary.startDate().format(DATE) + "–"
                + summary.endDateExclusive().minusDays(1).format(DATE));
        dates.addClassName("week-dates");
        var chip = new Span();
        chip.addClassName("rhythm-chip");
        var meta = new HorizontalLayout(dates, chip);
        meta.addClassName("week-meta");
        meta.setWidthFull();
        meta.setJustifyContentMode(JustifyContentMode.BETWEEN);
        meta.setAlignItems(Alignment.CENTER);
        var total = new H2(money(summary.total()));
        total.addClassName("week-amount");
        var current = new Paragraph("Conta corrente: " + money(summary.current()));
        var savings = new Paragraph("Poupança: " + money(summary.savings()));
        var daily = new Paragraph("Sugestão/dia: " + money(summary.dailySuggestion()));
        var box = new VerticalLayout(titleRow, meta, total, current, savings, daily);
        box.addClassName("week-card");
        box.addClassName("planning-week-summary");
        if (currentWeek) box.addClassName("planning-current-week");
        WeekRhythm.Level level = WeekRhythm.classify(summary.sample(), periodAverage);
        box.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        updateChip(chip, level);
        summaryRefs.put(summary.id(), new WeekSummaryRefs(box, total, current, savings, daily, chip));
        return box;
    }

    private WeekCardRefs weekCard(CategoryPlan category, WeekPlan week, BigDecimal categoryAverage) {
        boolean currentWeek = isCurrentWeek(week.startDate(), week.endDateExclusive());
        LocalDate lastDay = week.endDateExclusive().minusDays(1);
        var label = new H3("Semana " + (week.position() + 1));
        var titleRow = new HorizontalLayout(label);
        titleRow.setAlignItems(Alignment.CENTER);
        if (currentWeek) titleRow.add(currentWeekBadge());
        var dates = new Paragraph(week.startDate().format(DATE) + "–" + lastDay.format(DATE));
        dates.addClassName("week-dates");
        var chip = new Span();
        chip.addClassName("rhythm-chip");
        var meta = new HorizontalLayout(dates, chip);
        meta.addClassName("week-meta");
        meta.setWidthFull();
        meta.setJustifyContentMode(JustifyContentMode.BETWEEN);
        meta.setAlignItems(Alignment.CENTER);
        var amount = new H2(money(week.plannedAmount()));
        amount.addClassName("week-amount");
        var weight = new Span(week.weight() + "%");
        weight.addClassName("week-weight");
        var minus = new Button(VaadinIcon.MINUS.create(), event -> adjust(category, week, -10));
        minus.setAriaLabel("Diminuir 10 pontos percentuais do peso desta semana para " + category.name());
        minus.getElement().setAttribute("title", "Diminuir 10 pontos percentuais");
        var plus = new Button(VaadinIcon.PLUS.create(), event -> adjust(category, week, 10));
        plus.setAriaLabel("Aumentar 10 pontos percentuais do peso desta semana para " + category.name());
        plus.getElement().setAttribute("title", "Aumentar 10 pontos percentuais");
        var controls = new HorizontalLayout(minus, weight, plus);
        controls.addClassName("week-stepper");
        controls.setAlignItems(Alignment.CENTER);
        var box = new VerticalLayout(titleRow, meta, amount, controls);
        box.addClassName("week-card");
        if (currentWeek) box.addClassName("planning-current-week");
        var refs = new WeekCardRefs(box, amount, weight, minus, plus, chip);
        updateWeekCard(refs, category, week, categoryAverage);
        return refs;
    }

    private void updateWeekCard(WeekCardRefs refs, CategoryPlan category, WeekPlan week, BigDecimal categoryAverage) {
        WeekRhythm.Level level = WeekRhythm.classify(weekSample(week), categoryAverage);
        refs.card.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        refs.amount.setText(money(week.plannedAmount()));
        refs.weight.setText(week.weight() + "%");
        refs.minus.setEnabled(canDecrease(category, week));
        updateChip(refs.chip, level);
    }

    private void updateChip(Span chip, WeekRhythm.Level level) {
        chip.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        chip.setText(level == WeekRhythm.Level.NONE ? "" : level.chipText());
        chip.setVisible(level != WeekRhythm.Level.NONE);
        chip.getElement().setAttribute("title", level.label());
        chip.getElement().setAttribute("aria-label", "Ritmo: " + level.label());
    }

    private boolean canDecrease(CategoryPlan category, WeekPlan week) {
        if (week.weight() <= 0) return false;
        boolean anotherPositive = category.weeks().stream()
                .anyMatch(other -> !other.id().equals(week.id()) && other.weight() > 0);
        return week.weight() > 10 || anotherPositive;
    }

    private void renderMonthMap(Map<UUID, WeekSummary> summaries, BigDecimal periodAverage) {
        monthMapTrack.removeAll();
        monthMapRefs.clear();
        monthMap.setVisible(!summaries.isEmpty());
        summaries.values().stream()
                .sorted(Comparator.comparingInt(WeekSummary::position))
                .forEach(summary -> {
                    var chip = new Span();
                    chip.addClassName("month-map-chip");
                    chip.getElement().setAttribute("role", "listitem");
                    var weekLabel = new Span("S" + (summary.position() + 1));
                    weekLabel.addClassName("month-map-week");
                    var arrow = new Span("—");
                    arrow.addClassName("month-map-arrow");
                    chip.add(weekLabel, arrow);
                    var refs = new MonthMapChipRefs(chip, arrow);
                    updateMonthMapChip(refs, WeekRhythm.classify(summary.sample(), periodAverage), summary);
                    monthMapTrack.add(chip);
                    monthMapRefs.put(summary.id(), refs);
                });
    }

    private void updateMonthMap(Map<UUID, WeekSummary> summaries, BigDecimal periodAverage) {
        for (WeekSummary summary : summaries.values()) {
            MonthMapChipRefs refs = monthMapRefs.get(summary.id());
            if (refs != null) {
                updateMonthMapChip(refs, WeekRhythm.classify(summary.sample(), periodAverage), summary);
            }
        }
    }

    private void updateMonthMapChip(MonthMapChipRefs refs, WeekRhythm.Level level, WeekSummary summary) {
        refs.chip.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        refs.arrow.setText(level == WeekRhythm.Level.NONE ? "—" : level.arrow());
        String dates = summary.startDate().format(DATE) + "–" + summary.endDateExclusive().minusDays(1).format(DATE);
        String label = "Semana " + (summary.position() + 1) + ", " + dates + ", " + level.label()
                + ", total " + money(summary.total());
        refs.chip.getElement().setAttribute("title", label);
        refs.chip.getElement().setAttribute("aria-label", label);
    }

    private void updateSummaryCards(Map<UUID, WeekSummary> summaries, BigDecimal periodAverage) {
        for (WeekSummary summary : summaries.values()) {
            WeekSummaryRefs refs = summaryRefs.get(summary.id());
            if (refs == null) continue;
            WeekRhythm.Level level = WeekRhythm.classify(summary.sample(), periodAverage);
            refs.card.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
            refs.total.setText(money(summary.total()));
            refs.current.setText("Conta corrente: " + money(summary.current()));
            refs.savings.setText("Poupança: " + money(summary.savings()));
            refs.daily.setText("Sugestão/dia: " + money(summary.dailySuggestion()));
            updateChip(refs.chip, level);
        }
    }

    private Badge currentWeekBadge() {
        var badge = new Badge("Atual", VaadinIcon.CALENDAR.create());
        badge.addThemeVariants(BadgeVariant.CONTRAST);
        badge.getElement().setAttribute("title", "Semana atual");
        return badge;
    }

    private boolean isCurrentWeek(LocalDate start, LocalDate endExclusive) {
        LocalDate today = LocalDate.now(clock);
        return !today.isBefore(start) && today.isBefore(endExclusive);
    }

    private VerticalLayout metric(String label, String value, String hint, String amountClass) {
        var card = new VerticalLayout(new Paragraph(label), new H2(value), new Paragraph(hint));
        card.getComponentAt(1).addClassName(amountClass);
        card.addClassName("metric-card"); card.setPadding(true); card.setSpacing(false);
        return card;
    }

    private void saveSplit() {
        if (!currentAccount.isEmpty() && !currentAccount.validateRequired()) return;
        if (!reserve.isEmpty() && !reserve.validateRequired()) return;
        BigDecimal accountValue = currentAccount.isEmpty()
                ? BigDecimal.ZERO.setScale(2) : currentAccount.moneyValue().orElseThrow();
        BigDecimal reserveValue = reserve.isEmpty()
                ? BigDecimal.ZERO.setScale(2) : reserve.moneyValue().orElseThrow();
        planFlow.controller().updateSplit(budgetId, accountValue, reserveValue);
        if (planFlow.presenter().state() == null) {
            Notification.show(planFlow.presenter().errorMessage());
            planFlow.controller().open(budgetId);
            renderState();
            return;
        }
        renderState();
        Notification.show("Divisão atualizada.");
    }

    private void adjust(CategoryPlan category, WeekPlan week, int delta) {
        planFlow.controller().adjustWeekWeight(budgetId, category.id(), week.id(), delta);
        PlanningView updated = planFlow.presenter().state();
        if (updated == null) {
            Notification.show(planFlow.presenter().errorMessage() == null
                    ? "Não foi possível ajustar a semana." : planFlow.presenter().errorMessage());
            planFlow.controller().open(budgetId);
            if (planFlow.presenter().state() != null) renderState();
            return;
        }
        applyAdjustedState(updated, category.id(), week.id());
    }

    private void applyAdjustedState(PlanningView updated, UUID categoryId, UUID weekId) {
        CategoryPlan updatedCategory = updated.categories().stream()
                .filter(category -> category.id().equals(categoryId))
                .findFirst().orElse(null);
        if (updatedCategory == null) return;
        CategoryCardRefs categoryRefsForId = categoryRefs.get(categoryId);
        if (categoryRefsForId != null) {
            BigDecimal categoryAverage = WeekRhythm.averageDaily(categorySamples(updatedCategory));
            for (WeekPlan week : updatedCategory.weeks()) {
                WeekCardRefs weekRefs = categoryRefsForId.weeks.get(week.id());
                if (weekRefs != null) updateWeekCard(weekRefs, updatedCategory, week, categoryAverage);
            }
            updateCategoryReference(categoryRefsForId, updatedCategory);
        }
        Map<UUID, WeekSummary> summaries = weekSummaries(updated);
        BigDecimal periodAverage = periodAverage(summaries);
        updateSummaryCards(summaries, periodAverage);
        updateMonthMap(summaries, periodAverage);
        updatedCategory.weeks().stream()
                .filter(week -> week.id().equals(weekId))
                .findFirst()
                .ifPresent(week -> liveRegion.setText("Semana " + (week.position() + 1) + " de "
                        + updatedCategory.name() + ": " + money(week.plannedAmount())
                        + ", peso " + week.weight() + "%."));
    }

    private void changeWeekMode(WeekBoundaryMode mode) {
        planFlow.controller().changeWeekBoundaryMode(budgetId, mode);
        if (planFlow.presenter().state() == null) {
            Notification.show(planFlow.presenter().errorMessage() == null
                    ? "Não foi possível mudar a divisão das semanas." : planFlow.presenter().errorMessage());
            planFlow.controller().open(budgetId);
        }
        renderState();
    }

    private void confirmWeekModeChange(WeekBoundaryMode newMode) {
        PlanningView state = planFlow.presenter().state();
        WeekBoundaryMode currentMode = state == null ? weekMode.getValue() : state.weekBoundaryMode();
        var dialog = new Dialog();
        dialog.setHeaderTitle("Redistribuir os pesos?");
        dialog.add(new Paragraph("Mudar a divisão das semanas vai reconstruir as semanas e voltar todos os pesos para 100% em todas as categorias."));
        var cancel = new Button("Cancelar", event -> {
            dialog.close();
            restoreWeekMode(currentMode);
        });
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var confirm = new Button("Continuar", event -> {
            dialog.close();
            changeWeekMode(newMode);
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var buttons = new HorizontalLayout(cancel, confirm);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(buttons);
        dialog.setCloseOnEsc(false);
        dialog.setCloseOnOutsideClick(false);
        dialog.open();
    }

    private void restoreWeekMode(WeekBoundaryMode mode) {
        loading = true;
        weekMode.setValue(mode);
        loading = false;
    }

    private void updateCategoryReference(CategoryCardRefs refs, CategoryPlan category) {
        if (refs == null || refs.reference == null) return;
        List<WeekRhythm.WeekSample> samples = categorySamples(category);
        BigDecimal average = WeekRhythm.averageDaily(samples);
        if (category.plannedTotal().signum() == 0 || average.signum() == 0) {
            refs.reference.setText("Sem valor distribuído nesta categoria.");
            return;
        }
        BigDecimal averageWeight = WeekRhythm.weightedAverageWeight(samples).setScale(0, RoundingMode.HALF_UP);
        refs.reference.setText("Média: " + money(average) + "/dia · peso médio "
                + averageWeight.toPlainString()
                + "% · a cor compara cada semana com a média desta categoria.");
    }

    private Map<UUID, WeekSummary> weekSummaries(PlanningView view) {
        Map<UUID, WeekSummary> byWeek = new LinkedHashMap<>();
        for (CategoryPlan category : view.categories()) {
            for (WeekPlan week : category.weeks()) {
                WeekSummary summary = byWeek.computeIfAbsent(week.id(),
                        id -> new WeekSummary(id, week.position(), week.startDate(), week.endDateExclusive()));
                summary.add(category.accountType(), week.plannedAmount());
            }
        }
        return byWeek;
    }

    private BigDecimal periodAverage(Map<UUID, WeekSummary> summaries) {
        return WeekRhythm.averageDaily(summaries.values().stream().map(WeekSummary::sample).toList());
    }

    private List<WeekRhythm.WeekSample> categorySamples(CategoryPlan category) {
        return category.weeks().stream().map(this::weekSample).toList();
    }

    private WeekRhythm.WeekSample weekSample(WeekPlan week) {
        return new WeekRhythm.WeekSample(week.plannedAmount(), days(week), week.weight());
    }

    private int days(WeekPlan week) {
        return (int) ChronoUnit.DAYS.between(week.startDate(), week.endDateExclusive());
    }

    private void confirmConsolidation() {
        var dialog = new Dialog();
        dialog.setHeaderTitle("Consolidar distribuição?");
        if (lastUnallocated.signum() != 0) {
            var warning = new Paragraph(lastUnallocated.signum() > 0
                    ? "Ainda há " + money(lastUnallocated) + " não distribuído na poupança."
                    : "As categorias passam do disponível em " + money(lastUnallocated.abs()) + ".");
            warning.addClassName(lastUnallocated.signum() > 0 ? "planning-warning" : "planning-warning-danger");
            dialog.add(warning);
        }
        dialog.add(new Paragraph("Depois da consolidação, os valores semanais ficam congelados durante o período. Você ainda poderá registrar despesas no acompanhamento."));
        var cancel = new Button("Voltar ao planejamento", event -> dialog.close());
        var confirm = new Button("Consolidar", event -> {
            stageFlow.controller().consolidate(budgetId);
            var state = stageFlow.presenter().state();
            if (state.error()) {
                Notification.show(state.message());
                return;
            }
            dialog.close();
            getUI().ifPresent(ui -> ui.navigate("budget/" + budgetId + "/tracking"));
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var buttons = new HorizontalLayout(cancel, confirm);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(buttons);
        dialog.open();
    }

    private String money(BigDecimal amount) { return NumberFormat.getCurrencyInstance(BRAZIL).format(amount); }

    private static final class CategoryCardRefs {
        private final Map<UUID, WeekCardRefs> weeks = new LinkedHashMap<>();
        private Paragraph reference;
    }

    private static final class WeekCardRefs {
        private final VerticalLayout card;
        private final H2 amount;
        private final Span weight;
        private final Button minus;
        private final Button plus;
        private final Span chip;

        private WeekCardRefs(VerticalLayout card, H2 amount, Span weight, Button minus, Button plus, Span chip) {
            this.card = card;
            this.amount = amount;
            this.weight = weight;
            this.minus = minus;
            this.plus = plus;
            this.chip = chip;
        }
    }

    private static final class WeekSummaryRefs {
        private final VerticalLayout card;
        private final H2 total;
        private final Paragraph current;
        private final Paragraph savings;
        private final Paragraph daily;
        private final Span chip;

        private WeekSummaryRefs(VerticalLayout card, H2 total, Paragraph current, Paragraph savings,
                                Paragraph daily, Span chip) {
            this.card = card;
            this.total = total;
            this.current = current;
            this.savings = savings;
            this.daily = daily;
            this.chip = chip;
        }
    }

    private static final class MonthMapChipRefs {
        private final Span chip;
        private final Span arrow;

        private MonthMapChipRefs(Span chip, Span arrow) {
            this.chip = chip;
            this.arrow = arrow;
        }
    }

    private static final class WeekSummary {
        private final UUID id;
        private final int position;
        private final LocalDate startDate;
        private final LocalDate endDateExclusive;
        private BigDecimal total = BigDecimal.ZERO;
        private BigDecimal current = BigDecimal.ZERO;
        private BigDecimal savings = BigDecimal.ZERO;

        private WeekSummary(UUID id, int position, LocalDate startDate, LocalDate endDateExclusive) {
            this.id = id;
            this.position = position;
            this.startDate = startDate;
            this.endDateExclusive = endDateExclusive;
        }

        private void add(AccountType type, BigDecimal amount) {
            total = total.add(amount);
            if (type == AccountType.CURRENT_ACCOUNT) {
                current = current.add(amount);
            } else {
                savings = savings.add(amount);
            }
        }

        private UUID id() { return id; }
        private int position() { return position; }
        private LocalDate startDate() { return startDate; }
        private LocalDate endDateExclusive() { return endDateExclusive; }
        private BigDecimal total() { return total; }
        private BigDecimal current() { return current; }
        private BigDecimal savings() { return savings; }

        private int days() {
            return (int) ChronoUnit.DAYS.between(startDate, endDateExclusive);
        }

        private BigDecimal dailySuggestion() {
            int days = days();
            return days == 0 ? BigDecimal.ZERO.setScale(2)
                    : total.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
        }

        private WeekRhythm.WeekSample sample() {
            return new WeekRhythm.WeekSample(total, days(), 0);
        }
    }
}
