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
import br.com.narvane.adapters.input.view.component.BusyAction;
import br.com.narvane.adapters.input.view.component.Feedback;
import br.com.narvane.adapters.input.view.component.WeekRhythm;
import br.com.narvane.adapters.input.view.flow.BudgetPlanningFlow;
import br.com.narvane.adapters.input.view.flow.ChangeBudgetStageFlow;
import br.com.narvane.application.port.input.BudgetPlanningInputPort.CategoryUpdate;
import br.com.narvane.application.port.input.BudgetPlanningInputPort.PlanningUpdate;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort.CategoryPlan;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort.PlanningView;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort.WeekPlan;
import br.com.narvane.domain.budget.BudgetWeek;
import br.com.narvane.domain.budget.WeekBoundaryMode;
import br.com.narvane.domain.budget.WeeklyAllocationCalculator;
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
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldVariant;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "budget/:budgetId/planning", layout = MainLayout.class)
@PageTitle("Planejamento semanal | WeeklyBudget")
public class BudgetPlanningView extends VerticalLayout implements BeforeEnterObserver {
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM");
    private static final String TOTALIZER_SOURCE_ID = "planning-unallocated-totalizer";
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
    private final VerticalLayout savingsHeading = new VerticalLayout();
    private final Paragraph emptyCategoriesNote = new Paragraph("Nenhuma categoria de poupança neste orçamento.");
    private final RadioButtonGroup<WeekBoundaryMode> weekMode = new RadioButtonGroup<>();
    private final Span liveRegion = new Span();
    private final Map<UUID, CategoryCardRefs> categoryRefs = new HashMap<>();
    private CategoryCardRefs currentAccountRefs;
    private final Map<UUID, WeekSummaryRefs> summaryRefs = new HashMap<>();
    private final Map<UUID, MonthMapChipRefs> monthMapRefs = new HashMap<>();
    private UUID budgetId;
    private boolean loading;
    private PlanningView draft;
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
            confirmWeekModeChange(event.getValue());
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

        currentAccount.setWidth("min(220px, 100%)");
        currentAccount.setHelperText("Quanto do salário fica para os gastos livres.");
        reserve.setWidth("min(220px, 100%)");
        reserve.setHelperText("Sai da poupança e não vira categoria.");
        currentAccount.addValueChangeListener(event -> draftSplitChanged());
        reserve.addValueChangeListener(event -> draftSplitChanged());
        currentAccount.addBlurListener(event -> normalizeSplitField(currentAccount));
        reserve.addBlurListener(event -> normalizeSplitField(reserve));
        currentAccount.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        reserve.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        var splitFields = new HorizontalLayout(currentAccount, reserve);
        splitFields.addClassName("mobile-wrap");
        splitFields.setWidthFull();
        splitFields.setFlexGrow(1, currentAccount, reserve);
        splitHint.addClassName("soft-note");
        splitWarning.addClassName("planning-warning");
        splitWarning.setVisible(false);
        splitSummary.addClassNames("summary-grid", "planning-metrics");
        var splitCard = new VerticalLayout(sectionHead("Divisão do salário",
                        "Conta corrente para gastos livres; a reserva sai da poupança."),
                splitFields, splitSummary, splitHint, splitWarning);
        splitCard.addClassName("surface-card");
        splitCard.addClassName("planning-split");
        splitCard.setPadding(true);

        weeklySummary.setPadding(false);
        weeklySummary.setSpacing(false);
        summaryHint.addClassName("soft-note");
        var weeklyCard = new VerticalLayout(sectionHead("Resumo das semanas", "Total planejado por semana."),
                summaryHint, weeklySummary);
        weeklyCard.addClassName("surface-card");
        weeklyCard.addClassName("planning-weekly");
        weeklyCard.setPadding(true);

        var modeCard = new VerticalLayout(sectionHead("Ritmo das semanas",
                "Ajuste cada semana em passos de 10 pontos percentuais."), weekMode);
        modeCard.addClassName("surface-card");
        modeCard.addClassName("planning-mode");
        modeCard.setPadding(true);

        var savingsTitle = new H2("Categorias de poupança");
        var savingsNote = new Paragraph("Distribua o disponível entre as categorias. O que sobrar aparece no saldo a distribuir.");
        savingsHeading.add(savingsTitle, savingsNote);
        savingsHeading.addClassName("section-heading");
        savingsHeading.addClassName("planning-section-heading");
        emptyCategoriesNote.addClassName("soft-note");

        categories.setPadding(false);
        categories.setSpacing(false);
        categories.addClassName("category-stack");

        var autoSaveNote = new Paragraph("As alterações de divisão, categorias e pesos ficam neste rascunho até você salvar o planejamento.");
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
            Feedback.error("Orçamento inválido.");
            event.forwardTo("");
            return;
        }
        stageFlow.controller().beginPlanning(budgetId);
        if (stageFlow.presenter().state().error()) {
            Feedback.error(stageFlow.presenter().state().message());
            event.forwardTo("");
            return;
        }
        planFlow.controller().open(budgetId);
        if (planFlow.presenter().state() == null) {
            Feedback.error(planFlow.presenter().errorMessage() == null ? "Não foi possível abrir o planejamento." : planFlow.presenter().errorMessage());
            event.forwardTo("");
            return;
        }
        renderState();
    }

    private HorizontalLayout actions() {
        var backToBudgets = new Button("Voltar para orçamentos", VaadinIcon.ARROW_LEFT.create(), event -> getUI().ifPresent(ui -> ui.navigate("")));
        var saveBusy = BusyAction.indicator();
        var save = new Button("Salvar planejamento", VaadinIcon.CHECK.create(),
                event -> BusyAction.run(this, saveBusy, () -> savePlanning(), event.getSource()));
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var consolidate = new Button("Consolidar distribuição", VaadinIcon.CHECK.create(), event -> confirmConsolidation());
        var row = new HorizontalLayout(backToBudgets, saveBusy, save, consolidate);
        row.addClassName("planning-action-bar");
        row.addClassName("mobile-wrap");
        row.setWidthFull();
        row.setAlignItems(Alignment.CENTER);
        row.setJustifyContentMode(JustifyContentMode.END);
        return row;
    }

    private void renderState() {
        PlanningView view = planFlow.presenter().state();
        if (view == null) {
            Feedback.error(planFlow.presenter().errorMessage() == null
                    ? "Não foi possível carregar o planejamento." : planFlow.presenter().errorMessage());
            return;
        }
        loading = true;
        try {
            draft = view;
            categoryRefs.clear();
            currentAccountRefs = null;
            summaryRefs.clear();
            monthMapRefs.clear();

            title.setText("Planejamento · " + view.budgetName());
            period.setText("Período: " + view.startDate().format(DATE) + " até " + view.endDateExclusive().minusDays(1).format(DATE));

            currentAccount.setMoneyValue(view.currentAccountAmount());
            reserve.setMoneyValue(view.reserveAmount());
            weekMode.setValue(view.weekBoundaryMode());
            updateSplitSummary();

            Map<UUID, WeekSummary> summaries = weekSummaries(view);
            BigDecimal periodAverage = periodAverage(summaries);
            updateSummaryHint(periodAverage);
            renderMonthMap(summaries, periodAverage);
            weeklySummary.removeAll();
            weeklySummary.add(rhythmLegend(), weeklySummaryCards(summaries, periodAverage));

            categories.removeAll();
            if (!view.currentAccountWeeks().isEmpty()) {
                categories.add(currentAccountCard(view.currentAccountWeeks(), view.currentAccountAmount()));
            }
            categories.add(savingsHeading, emptyCategoriesNote);
            view.categories().forEach(category -> categories.add(categoryCard(category)));
            emptyCategoriesNote.setVisible(view.categories().isEmpty());
        } finally {
            loading = false;
        }
    }

    private VerticalLayout currentAccountCard(List<WeekPlan> weeks, BigDecimal total) {
        var refs = new CategoryCardRefs();
        currentAccountRefs = refs;
        var label = new H3("Conta corrente");
        var totalLabel = new H3(money(total));
        totalLabel.addClassName("week-amount");
        var head = new HorizontalLayout(label, totalLabel);
        head.addClassName("category-head");
        head.setWidthFull();
        head.setAlignItems(Alignment.BASELINE);
        head.setJustifyContentMode(JustifyContentMode.BETWEEN);
        refs.totalLabel = totalLabel;
        refs.reference = new Paragraph();
        refs.reference.addClassName("category-reference");
        updateCategoryReference(refs, total, weeks, "Sem valor distribuído na conta corrente.");
        var card = new VerticalLayout(head, refs.reference);
        card.addClassName("surface-card");
        card.addClassName("planning-category");
        card.setPadding(true);
        refs.card = card;
        var weekGrid = new Div();
        weekGrid.addClassName("week-grid");
        BigDecimal average = WeekRhythm.averageDaily(samples(weeks));
        for (WeekPlan week : weeks) {
            WeekCardRefs weekRefs = weekCard("Conta corrente", weeks, week, average, null);
            weekGrid.add(weekRefs.card);
            refs.weeks.put(week.id(), weekRefs);
        }
        card.add(weekGrid);
        return card;
    }

    private VerticalLayout categoryCard(CategoryPlan category) {
        var refs = new CategoryCardRefs();
        categoryRefs.put(category.id(), refs);
        var name = new TextField("Categoria");
        name.setValue(category.name());
        name.setWidth("min(220px, 100%)");
        name.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        var total = new BrMoneyField("Total da categoria");
        total.setWidth("min(180px, 100%)");
        total.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        total.setMoneyValue(category.plannedTotal());
        var remove = new Button(VaadinIcon.TRASH.create(), event -> confirmRemoveCategory(category, refs));
        remove.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        remove.setAriaLabel("Remover categoria " + category.name());
        remove.getElement().setAttribute("title", "Remover categoria do orçamento");
        var fields = new HorizontalLayout(name, total, remove);
        fields.addClassName("category-fields");
        fields.setWidthFull();
        fields.setAlignItems(Alignment.END);
        fields.setFlexGrow(1, name);
        fields.setFlexGrow(1, total);
        refs.reference = new Paragraph();
        refs.reference.addClassName("category-reference");
        updateCategoryReference(refs, category.plannedTotal(), category.weeks(), "Sem valor distribuído nesta categoria.");
        var card = new VerticalLayout(fields, refs.reference);
        card.addClassName("surface-card");
        card.addClassName("planning-category");
        card.setPadding(true);
        refs.card = card;
        refs.name = name;
        refs.total = total;
        var weeks = new Div();
        weeks.addClassName("week-grid");
        BigDecimal categoryAverage = WeekRhythm.averageDaily(samples(category.weeks()));
        for (WeekPlan week : category.weeks()) {
            WeekCardRefs weekRefs = weekCard(category.name(), category.weeks(), week, categoryAverage, category.id());
            weeks.add(weekRefs.card);
            refs.weeks.put(week.id(), weekRefs);
        }
        card.add(weeks);

        name.addValueChangeListener(event -> {
            if (loading || draft == null) return;
            CategoryPlan current = findCategory(category.id());
            if (current == null) return;
            draft = withCategory(draft, new CategoryPlan(current.id(), event.getValue(), current.plannedTotal(), current.weeks()));
        });
        total.addValueChangeListener(event -> {
            if (loading || draft == null) return;
            try {
                total.moneyValue().ifPresent(amount -> draftCategoryTotalChanged(category.id(), amount));
            } catch (IllegalArgumentException ignored) {
                // O campo continua exibindo o erro enquanto a pessoa digita.
            }
        });
        total.addBlurListener(event -> {
            if (loading || draft == null) return;
            if (total.isEmpty()) {
                total.setErrorMessage("Informe um valor.");
                total.setInvalid(true);
                return;
            }
            if (!total.validateRequired()) return;
            total.setMoneyValue(total.moneyValue().orElse(category.plannedTotal()));
            draftCategoryTotalChanged(category.id(), total.moneyValue().orElse(category.plannedTotal()));
        });
        return card;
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
        var titleGroup = new HorizontalLayout(label);
        titleGroup.addClassName("week-title");
        titleGroup.setAlignItems(Alignment.CENTER);
        if (currentWeek) titleGroup.add(currentWeekBadge());
        var total = new H2(money(summary.total()));
        total.addClassName("week-amount");
        var top = new HorizontalLayout(titleGroup, total);
        top.addClassName("week-head");
        top.setWidthFull();
        top.setAlignItems(Alignment.BASELINE);
        top.setJustifyContentMode(JustifyContentMode.BETWEEN);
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
        var current = new Paragraph("Conta corrente: " + money(summary.current()));
        var savings = new Paragraph("Poupança: " + money(summary.savings()));
        var daily = new Paragraph("Sugestão/dia: " + money(summary.dailySuggestion()));
        var facts = new VerticalLayout(current, savings, daily);
        facts.addClassName("week-facts");
        facts.setPadding(false);
        facts.setSpacing(false);
        var box = new VerticalLayout(top, meta, facts);
        box.addClassName("week-card");
        box.addClassName("planning-week-summary");
        if (currentWeek) box.addClassName("planning-current-week");
        WeekRhythm.Level level = WeekRhythm.classify(summary.sample(), periodAverage);
        box.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        updateChip(chip, level);
        summaryRefs.put(summary.id(), new WeekSummaryRefs(box, total, current, savings, daily, chip));
        return box;
    }

    private WeekCardRefs weekCard(String ownerName, List<WeekPlan> ownerWeeks, WeekPlan week,
                                  BigDecimal ownerAverage, UUID categoryId) {
        boolean currentWeek = isCurrentWeek(week.startDate(), week.endDateExclusive());
        LocalDate lastDay = week.endDateExclusive().minusDays(1);
        var label = new H3("Semana " + (week.position() + 1));
        var titleGroup = new HorizontalLayout(label);
        titleGroup.addClassName("week-title");
        titleGroup.setAlignItems(Alignment.CENTER);
        if (currentWeek) titleGroup.add(currentWeekBadge());
        var chip = new Span();
        chip.addClassName("rhythm-chip");
        var amount = new H2(money(week.plannedAmount()));
        amount.addClassName("week-amount");
        var top = new HorizontalLayout(titleGroup, amount);
        top.addClassName("week-head");
        top.setWidthFull();
        top.setAlignItems(Alignment.BASELINE);
        top.setJustifyContentMode(JustifyContentMode.BETWEEN);
        var dates = new Paragraph(week.startDate().format(DATE) + "–" + lastDay.format(DATE));
        dates.addClassName("week-dates");
        var meta = new HorizontalLayout(dates, chip);
        meta.addClassName("week-meta");
        meta.setWidthFull();
        meta.setJustifyContentMode(JustifyContentMode.BETWEEN);
        meta.setAlignItems(Alignment.CENTER);
        var weight = new Span(week.weight() + "%");
        weight.addClassName("week-weight");
        var minus = new Button(VaadinIcon.MINUS.create(), event -> adjust(categoryId, week, -10));
        minus.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        minus.setAriaLabel("Diminuir 10 pontos percentuais do peso desta semana para " + ownerName);
        minus.getElement().setAttribute("title", "Diminuir 10 pontos percentuais");
        var plus = new Button(VaadinIcon.PLUS.create(), event -> adjust(categoryId, week, 10));
        plus.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        plus.setAriaLabel("Aumentar 10 pontos percentuais do peso desta semana para " + ownerName);
        plus.getElement().setAttribute("title", "Aumentar 10 pontos percentuais");
        var controls = new HorizontalLayout(minus, weight, plus);
        controls.addClassName("week-stepper");
        controls.addClassName("week-controls");
        controls.setWidthFull();
        controls.setJustifyContentMode(JustifyContentMode.END);
        controls.setAlignItems(Alignment.CENTER);
        var box = new VerticalLayout(top, meta, controls);
        box.addClassName("week-card");
        if (currentWeek) box.addClassName("planning-current-week");
        var refs = new WeekCardRefs(box, amount, weight, minus, plus, chip);
        updateWeekCard(refs, ownerWeeks, week, ownerAverage);
        return refs;
    }

    private void updateWeekCard(WeekCardRefs refs, List<WeekPlan> ownerWeeks, WeekPlan week, BigDecimal ownerAverage) {
        WeekRhythm.Level level = WeekRhythm.classify(weekSample(week), ownerAverage);
        refs.card.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        refs.amount.setText(money(week.plannedAmount()));
        refs.weight.setText(week.weight() + "%");
        refs.minus.setEnabled(canDecrease(ownerWeeks, week));
        updateChip(refs.chip, level);
    }

    private void updateChip(Span chip, WeekRhythm.Level level) {
        chip.getElement().setAttribute("data-rhythm", String.valueOf(level.value()));
        chip.setText(level == WeekRhythm.Level.NONE ? "" : level.chipText());
        chip.setVisible(level != WeekRhythm.Level.NONE);
        chip.getElement().setAttribute("title", level.label());
        chip.getElement().setAttribute("aria-label", "Ritmo: " + level.label());
    }

    private boolean canDecrease(List<WeekPlan> ownerWeeks, WeekPlan week) {
        if (week.weight() <= 0) return false;
        boolean anotherPositive = ownerWeeks.stream()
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

    private void publishTotalizer(String value) {
        AppShellState state = AppShellState.of();
        if (state != null) {
            state.publishTotalizer("Saldo a distribuir", value, TOTALIZER_SOURCE_ID);
        }
    }

    private void updateSplitSummary() {
        if (draft == null) return;
        BigDecimal current = draft.currentAccountAmount();
        BigDecimal reserveValue = draft.reserveAmount();
        BigDecimal salary = draft.salaryReference();
        BigDecimal savings = salary.subtract(current);
        BigDecimal available = savings.subtract(reserveValue);
        BigDecimal distributed = draft.categories().stream()
                .map(CategoryPlan::plannedTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal unallocated = available.subtract(distributed);
        lastUnallocated = unallocated;

        boolean invalidSplit = false;
        if (current.compareTo(salary) > 0) {
            splitWarning.setText("A conta corrente não pode ser maior que o salário de referência.");
            invalidSplit = true;
        } else if (reserveValue.compareTo(savings) > 0) {
            splitWarning.setText("A reserva não pode ser maior que a poupança (" + money(savings) + ").");
            invalidSplit = true;
        }
        if (invalidSplit) {
            splitWarning.setVisible(true);
            splitWarning.removeClassName("planning-warning");
            splitWarning.addClassName("planning-warning-danger");
        } else if (unallocated.signum() > 0) {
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

        splitHint.setText("Salário de referência: " + money(salary)
                + " · Ajustes ficam no rascunho até salvar o planejamento.");
        String unallocatedValue = (unallocated.signum() >= 0 ? "" : "−") + money(unallocated.abs());
        var unallocatedCard = metric(
                unallocated.signum() >= 0 ? "Não distribuído" : "Acima do disponível",
                unallocatedValue,
                unallocated.signum() >= 0 ? "Ainda falta distribuir" : "As categorias passam do disponível",
                unallocated.signum() >= 0 ? "amount-success" : "amount-danger");
        unallocatedCard.getElement().setAttribute("id", TOTALIZER_SOURCE_ID);
        splitSummary.removeAll();
        splitSummary.add(
                metric("Poupança", money(savings), "Salário menos conta corrente", "amount-neutral"),
                metric("Disponível para categorias", money(available), "Poupança menos reserva", "amount-neutral"),
                metric("Distribuído nas categorias", money(distributed), "Soma das categorias de poupança", "amount-neutral"),
                unallocatedCard);
        publishTotalizer(unallocatedValue);
    }

    private void updateCurrentAccountCard() {
        if (draft == null || currentAccountRefs == null) return;
        List<WeekPlan> weeks = draft.currentAccountWeeks();
        currentAccountRefs.totalLabel.setText(money(draft.currentAccountAmount()));
        BigDecimal average = WeekRhythm.averageDaily(samples(weeks));
        for (WeekPlan week : weeks) {
            WeekCardRefs refs = currentAccountRefs.weeks.get(week.id());
            if (refs != null) updateWeekCard(refs, weeks, week, average);
        }
        updateCategoryReference(currentAccountRefs, draft.currentAccountAmount(), weeks,
                "Sem valor distribuído na conta corrente.");
    }

    private void updateCategoryCard(CategoryPlan category) {
        CategoryCardRefs refs = categoryRefs.get(category.id());
        if (refs == null) return;
        BigDecimal average = WeekRhythm.averageDaily(samples(category.weeks()));
        for (WeekPlan week : category.weeks()) {
            WeekCardRefs weekRefs = refs.weeks.get(week.id());
            if (weekRefs != null) updateWeekCard(weekRefs, category.weeks(), week, average);
        }
        updateCategoryReference(refs, category.plannedTotal(), category.weeks(),
                "Sem valor distribuído nesta categoria.");
    }

    private void updateSummaryHint(BigDecimal periodAverage) {
        summaryHint.setText("Média do período: " + money(periodAverage)
                + "/dia. A cor compara cada semana com essa média.");
    }

    private void updateDerived() {
        if (draft == null) return;
        updateSplitSummary();
        updateCurrentAccountCard();
        for (CategoryPlan category : draft.categories()) updateCategoryCard(category);
        Map<UUID, WeekSummary> summaries = weekSummaries(draft);
        BigDecimal periodAverage = periodAverage(summaries);
        updateSummaryHint(periodAverage);
        updateSummaryCards(summaries, periodAverage);
        updateMonthMap(summaries, periodAverage);
    }

    private void draftSplitChanged() {
        if (loading || draft == null) return;
        BigDecimal current = readMoney(currentAccount);
        BigDecimal reserveValue = readMoney(reserve);
        if (current == null || reserveValue == null) return;
        List<WeekPlan> weeks = redistributed(draft.currentAccountWeeks(),
                weightsOf(draft.currentAccountWeeks()), current);
        draft = new PlanningView(draft.budgetId(), draft.budgetName(), draft.startDate(),
                draft.endDateExclusive(), draft.salaryReference(), current, reserveValue,
                draft.weekBoundaryMode(), weeks, draft.categories());
        updateDerived();
    }

    private void normalizeSplitField(BrMoneyField field) {
        if (loading || draft == null) return;
        if (field.isEmpty()) {
            field.setMoneyValue(BigDecimal.ZERO.setScale(2));
            return;
        }
        try {
            field.setMoneyValue(field.moneyValue().orElseThrow());
            field.setInvalid(false);
        } catch (IllegalArgumentException exception) {
            return;
        }
        draftSplitChanged();
    }

    private void draftCategoryTotalChanged(UUID categoryId, BigDecimal total) {
        CategoryPlan current = findCategory(categoryId);
        if (current == null) return;
        try {
            List<WeekPlan> weeks = redistributed(current.weeks(), weightsOf(current.weeks()), total);
            draft = withCategory(draft, new CategoryPlan(current.id(), current.name(), total, weeks));
            updateDerived();
        } catch (IllegalArgumentException exception) {
            Feedback.error(exception.getMessage());
        }
    }

    private BigDecimal readMoney(BrMoneyField field) {
        if (field.isEmpty()) return BigDecimal.ZERO.setScale(2);
        try {
            return field.moneyValue().orElse(BigDecimal.ZERO.setScale(2));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private Map<UUID, Integer> weightsOf(List<WeekPlan> weeks) {
        Map<UUID, Integer> weights = new LinkedHashMap<>();
        weeks.forEach(week -> weights.put(week.id(), week.weight()));
        return weights;
    }

    private List<WeekPlan> redistributed(List<WeekPlan> weeks, Map<UUID, Integer> weights, BigDecimal total) {
        List<BudgetWeek> budgetWeeks = weeks.stream()
                .map(week -> new BudgetWeek(week.id(), budgetId, week.position(), week.startDate(), week.endDateExclusive()))
                .toList();
        Map<UUID, BigDecimal> amounts = WeeklyAllocationCalculator.distributeAmounts(total, budgetWeeks, weights);
        return weeks.stream()
                .map(week -> new WeekPlan(week.id(), week.position(), week.startDate(), week.endDateExclusive(),
                        weights.get(week.id()), amounts.get(week.id())))
                .toList();
    }

    private CategoryPlan findCategory(UUID categoryId) {
        if (draft == null) return null;
        return draft.categories().stream()
                .filter(category -> category.id().equals(categoryId))
                .findFirst().orElse(null);
    }

    private PlanningView withCategory(PlanningView view, CategoryPlan replacement) {
        List<CategoryPlan> updated = view.categories().stream()
                .map(category -> category.id().equals(replacement.id()) ? replacement : category)
                .toList();
        return new PlanningView(view.budgetId(), view.budgetName(), view.startDate(), view.endDateExclusive(),
                view.salaryReference(), view.currentAccountAmount(), view.reserveAmount(),
                view.weekBoundaryMode(), view.currentAccountWeeks(), updated);
    }

    private PlanningView withoutCategory(PlanningView view, UUID categoryId) {
        List<CategoryPlan> updated = view.categories().stream()
                .filter(category -> !category.id().equals(categoryId))
                .toList();
        return new PlanningView(view.budgetId(), view.budgetName(), view.startDate(), view.endDateExclusive(),
                view.salaryReference(), view.currentAccountAmount(), view.reserveAmount(),
                view.weekBoundaryMode(), view.currentAccountWeeks(), updated);
    }

    private void savePlanning() {
        if (draft == null) return;
        if (!persistDraft(true)) return;
    }

    private boolean persistDraft(boolean reportSuccess) {
        if (draft == null) return false;
        if (!validateDraft()) {
            Feedback.error("Revise os campos destacados antes de salvar o planejamento.");
            return false;
        }
        PlanningUpdate update = new PlanningUpdate(
                readMoney(currentAccount),
                readMoney(reserve),
                weightsOf(draft.currentAccountWeeks()),
                draft.categories().stream()
                        .map(category -> new CategoryUpdate(category.id(), category.name(),
                                category.plannedTotal(), weightsOf(category.weeks())))
                        .toList());
        planFlow.controller().savePlanning(budgetId, update);
        if (planFlow.presenter().state() == null) {
            Feedback.error(planFlow.presenter().errorMessage() == null
                    ? "Não foi possível salvar o planejamento." : planFlow.presenter().errorMessage());
            planFlow.controller().open(budgetId);
            renderState();
            return false;
        }
        renderState();
        if (reportSuccess) Feedback.success("Planejamento salvo.");
        return true;
    }

    private boolean validateDraft() {
        boolean valid = true;
        if (!currentAccount.isEmpty() && !currentAccount.validateRequired()) valid = false;
        if (!reserve.isEmpty() && !reserve.validateRequired()) valid = false;
        BigDecimal current = readMoney(currentAccount);
        BigDecimal reserveValue = readMoney(reserve);
        if (current != null && reserveValue != null) {
            BigDecimal salary = draft.salaryReference();
            if (current.compareTo(salary) > 0) {
                currentAccount.setErrorMessage("A conta corrente não pode ser maior que o salário.");
                currentAccount.setInvalid(true);
                valid = false;
            } else {
                currentAccount.setInvalid(false);
                if (reserveValue.compareTo(salary.subtract(current)) > 0) {
                    reserve.setErrorMessage("A reserva não pode ser maior que a poupança.");
                    reserve.setInvalid(true);
                    valid = false;
                } else {
                    reserve.setInvalid(false);
                }
            }
        }
        for (CategoryPlan category : draft.categories()) {
            CategoryCardRefs refs = categoryRefs.get(category.id());
            if (refs == null) continue;
            String name = refs.name.getValue();
            if (name == null || name.isBlank()) {
                refs.name.setErrorMessage("Informe um nome.");
                refs.name.setInvalid(true);
                valid = false;
            } else {
                refs.name.setInvalid(false);
            }
            if (!refs.total.validateRequired()) valid = false;
        }
        return valid;
    }

    private void confirmRemoveCategory(CategoryPlan category, CategoryCardRefs refs) {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Remover categoria?");
        dialog.add(new Paragraph("A categoria " + category.name()
                + " e suas semanas saem deste orçamento. As categorias padrão e os outros orçamentos não são alterados."));
        var cancel = new Button("Cancelar", event -> dialog.close());
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var confirm = new Button("Remover", event -> {
            dialog.close();
            removeCategory(category, refs);
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        var buttons = new HorizontalLayout(cancel, confirm);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(buttons);
        dialog.open();
    }

    private void removeCategory(CategoryPlan category, CategoryCardRefs refs) {
        planFlow.controller().removeCategory(budgetId, category.id());
        if (planFlow.presenter().state() == null) {
            Feedback.error(planFlow.presenter().errorMessage() == null
                    ? "Não foi possível remover a categoria." : planFlow.presenter().errorMessage());
            planFlow.controller().open(budgetId);
            renderState();
            return;
        }
        categoryRefs.remove(category.id());
        categories.remove(refs.card);
        draft = withoutCategory(draft, category.id());
        emptyCategoriesNote.setVisible(draft.categories().isEmpty());
        updateDerived();
        liveRegion.setText("Categoria " + category.name() + " removida do orçamento.");
        Feedback.success("Categoria removida do orçamento.");
    }

    private void adjust(UUID categoryId, WeekPlan week, int delta) {
        if (draft == null || week == null) return;
        List<WeekPlan> ownerWeeks;
        BigDecimal ownerTotal;
        if (categoryId == null) {
            ownerWeeks = draft.currentAccountWeeks();
            ownerTotal = draft.currentAccountAmount();
        } else {
            CategoryPlan category = findCategory(categoryId);
            if (category == null) return;
            ownerWeeks = category.weeks();
            ownerTotal = category.plannedTotal();
        }
        Map<UUID, Integer> changed;
        try {
            changed = WeeklyAllocationCalculator.adjustWeight(weightsOf(ownerWeeks), week.id(), delta);
        } catch (IllegalArgumentException exception) {
            Feedback.error(exception.getMessage());
            return;
        }
        List<WeekPlan> updated = redistributed(ownerWeeks, changed, ownerTotal);
        if (categoryId == null) {
            draft = new PlanningView(draft.budgetId(), draft.budgetName(), draft.startDate(),
                    draft.endDateExclusive(), draft.salaryReference(), draft.currentAccountAmount(),
                    draft.reserveAmount(), draft.weekBoundaryMode(), updated, draft.categories());
        } else {
            CategoryPlan current = findCategory(categoryId);
            draft = withCategory(draft, new CategoryPlan(current.id(), current.name(), ownerTotal, updated));
        }
        updateDerived();
        String ownerName = categoryId == null ? "Conta corrente" : findCategory(categoryId).name();
        updated.stream()
                .filter(changedWeek -> changedWeek.id().equals(week.id()))
                .findFirst()
                .ifPresent(changedWeek -> liveRegion.setText("Semana " + (changedWeek.position() + 1) + " de "
                        + ownerName + ": " + money(changedWeek.plannedAmount())
                        + ", peso " + changedWeek.weight() + "%."));
    }

    private void changeWeekMode(WeekBoundaryMode mode) {
        PlanningView previous = planFlow.presenter().state();
        planFlow.controller().changeWeekBoundaryMode(budgetId, mode);
        if (planFlow.presenter().state() == null) {
            Feedback.error(planFlow.presenter().errorMessage() == null
                    ? "Não foi possível mudar a divisão das semanas." : planFlow.presenter().errorMessage());
            if (previous != null) restoreWeekMode(previous.weekBoundaryMode());
            planFlow.controller().open(budgetId);
            if (planFlow.presenter().state() != null) renderState();
            return;
        }
        renderState();
        liveRegion.setText("Divisão das semanas alterada. Os pesos e os valores das categorias foram resetados.");
    }

    private void confirmWeekModeChange(WeekBoundaryMode newMode) {
        PlanningView state = planFlow.presenter().state();
        WeekBoundaryMode currentMode = state == null ? weekMode.getValue() : state.weekBoundaryMode();
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Resetar o planejamento?");
        dialog.add(new Paragraph("Mudar a divisão das semanas vai reconstruir as semanas, voltar todos os pesos para 100% "
                + "e restaurar os valores padrão de todas as categorias. Os valores e pesos atuais serão perdidos."));
        var cancel = new Button("Cancelar", event -> {
            dialog.close();
            restoreWeekMode(currentMode);
        });
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        var confirm = new Button("Resetar e mudar", event -> {
            dialog.close();
            changeWeekMode(newMode);
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var buttons = new HorizontalLayout(cancel, confirm);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(buttons);
        dialog.setCloseOnEsc(false);
        dialog.open();
    }

    private void restoreWeekMode(WeekBoundaryMode mode) {
        loading = true;
        weekMode.setValue(mode);
        loading = false;
    }

    private void updateCategoryReference(CategoryCardRefs refs, BigDecimal plannedTotal,
                                         List<WeekPlan> weeks, String emptyText) {
        if (refs == null || refs.reference == null) return;
        List<WeekRhythm.WeekSample> samples = samples(weeks);
        BigDecimal average = WeekRhythm.averageDaily(samples);
        if (plannedTotal.signum() == 0 || average.signum() == 0) {
            refs.reference.setText(emptyText);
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
                summary.add(false, week.plannedAmount());
            }
        }
        for (WeekPlan week : view.currentAccountWeeks()) {
            WeekSummary summary = byWeek.computeIfAbsent(week.id(),
                    id -> new WeekSummary(id, week.position(), week.startDate(), week.endDateExclusive()));
            summary.add(true, week.plannedAmount());
        }
        return byWeek;
    }

    private BigDecimal periodAverage(Map<UUID, WeekSummary> summaries) {
        return WeekRhythm.averageDaily(summaries.values().stream().map(WeekSummary::sample).toList());
    }

    private List<WeekRhythm.WeekSample> samples(List<WeekPlan> weeks) {
        return weeks.stream().map(this::weekSample).toList();
    }

    private WeekRhythm.WeekSample weekSample(WeekPlan week) {
        return new WeekRhythm.WeekSample(week.plannedAmount(), days(week), week.weight());
    }

    private int days(WeekPlan week) {
        return (int) ChronoUnit.DAYS.between(week.startDate(), week.endDateExclusive());
    }

    private void confirmConsolidation() {
        var dialog = new Dialog();
        dialog.setCloseOnOutsideClick(false);
        dialog.setHeaderTitle("Consolidar distribuição?");
        if (lastUnallocated.signum() != 0) {
            var warning = new Paragraph(lastUnallocated.signum() > 0
                    ? "Ainda há " + money(lastUnallocated) + " não distribuído na poupança."
                    : "As categorias passam do disponível em " + money(lastUnallocated.abs()) + ".");
            warning.addClassName(lastUnallocated.signum() > 0 ? "planning-warning" : "planning-warning-danger");
            dialog.add(warning);
        }
        dialog.add(new Paragraph("As alterações do rascunho serão salvas antes de consolidar. "
                + "Depois da consolidação, os valores semanais ficam congelados durante o período. "
                + "Você ainda poderá registrar despesas no acompanhamento."));
        var cancel = new Button("Voltar ao planejamento", event -> dialog.close());
        var busy = BusyAction.indicator();
        var confirm = new Button("Consolidar", event -> BusyAction.run(this, busy, () -> {
            if (!persistDraft(false)) return;
            stageFlow.controller().consolidate(budgetId);
            var state = stageFlow.presenter().state();
            if (state.error()) {
                Feedback.error(state.message());
                return;
            }
            dialog.close();
            getUI().ifPresent(ui -> ui.navigate("budget/" + budgetId + "/tracking"));
        }, event.getSource()));
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        var buttons = new HorizontalLayout(cancel, busy, confirm);
        buttons.setAlignItems(Alignment.CENTER);
        buttons.setJustifyContentMode(JustifyContentMode.END);
        dialog.add(buttons);
        dialog.open();
    }

    private String money(BigDecimal amount) { return NumberFormat.getCurrencyInstance(BRAZIL).format(amount); }

    private static HorizontalLayout sectionHead(String title, String note) {
        var heading = new H3(title);
        var hint = new Span(note);
        hint.addClassName("section-note");
        var row = new HorizontalLayout(heading, hint);
        row.addClassName("section-head");
        row.setWidthFull();
        row.setAlignItems(Alignment.BASELINE);
        row.setJustifyContentMode(JustifyContentMode.BETWEEN);
        row.setFlexGrow(1, hint);
        return row;
    }

    private static final class CategoryCardRefs {
        private final Map<UUID, WeekCardRefs> weeks = new LinkedHashMap<>();
        private Paragraph reference;
        private VerticalLayout card;
        private TextField name;
        private BrMoneyField total;
        private H3 totalLabel;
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

        private void add(boolean currentAccount, BigDecimal amount) {
            total = total.add(amount);
            if (currentAccount) {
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
