package br.com.narvane.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.narvane.adapters.output.presenter.BudgetPlanningPresenter;
import br.com.narvane.application.port.input.BudgetPlanningInputPort.CategoryUpdate;
import br.com.narvane.application.port.input.BudgetPlanningInputPort.PlanningUpdate;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.application.port.output.CurrentAccountAllocationStore;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetCategory;
import br.com.narvane.domain.budget.BudgetWeek;
import br.com.narvane.domain.budget.CategoryTemplate;
import br.com.narvane.domain.budget.CurrentAccountAllocation;
import br.com.narvane.domain.budget.WeekBoundaryMode;
import br.com.narvane.domain.budget.WeeklyAllocation;

class BudgetPlanningUseCaseTest {
    private static final UUID BUDGET_ID = UUID.randomUUID();
    private static final BigDecimal CURRENT_ACCOUNT = new BigDecimal("1200.00");
    private static final String SAVINGS_NAME = "Mercado";

    private final InMemoryBudgets budgets = new InMemoryBudgets();
    private final InMemoryCategories categories = new InMemoryCategories();
    private final InMemoryWeeks weeks = new InMemoryWeeks();
    private final InMemoryAllocations allocations = new InMemoryAllocations();
    private final InMemoryCurrentAccountAllocations currentAccountAllocations = new InMemoryCurrentAccountAllocations();
    private final InMemoryTemplates templates = new InMemoryTemplates();
    private final BudgetPlanningPresenter presenter = new BudgetPlanningPresenter();
    private final BudgetPlanningUseCase useCase = new BudgetPlanningUseCase(
            budgets, categories, weeks, allocations, currentAccountAllocations, templates, presenter);

    @Test
    void changingWeekModeResetsCategoryValuesAndWeightsToInitialState() {
        saveBudget();
        templates.save(new CategoryTemplate(UUID.randomUUID(), SAVINGS_NAME, new BigDecimal("3000.00"), 0));
        templates.save(new CategoryTemplate(UUID.randomUUID(), "Lazer", new BigDecimal("500.00"), 1));

        useCase.open(BUDGET_ID);
        BudgetCategory savings = category(SAVINGS_NAME);
        UUID firstWeek = presenter.state().categories().stream()
                .filter(category -> category.id().equals(savings.id()))
                .findFirst().orElseThrow().weeks().getFirst().id();
        useCase.updateCategory(BUDGET_ID, savings.id(), savings.name(), new BigDecimal("4500.00"));
        useCase.adjustWeekWeight(BUDGET_ID, savings.id(), firstWeek, 10);
        useCase.adjustCurrentAccountWeekWeight(BUDGET_ID, firstWeek, 10);
        assertTrue(presenter.state().categories().stream()
                .flatMap(category -> category.weeks().stream())
                .anyMatch(week -> week.weight() != 100));
        assertTrue(presenter.state().currentAccountWeeks().stream()
                .anyMatch(week -> week.weight() != 100));

        useCase.changeWeekBoundaryMode(BUDGET_ID, WeekBoundaryMode.KEEP_SHORT_EDGES);

        BudgetPlanningOutputPort.PlanningView reset = presenter.state();
        assertNotNull(reset);
        assertEquals(WeekBoundaryMode.KEEP_SHORT_EDGES, reset.weekBoundaryMode());
        assertEquals(2, reset.categories().size());
        for (BudgetPlanningOutputPort.CategoryPlan category : reset.categories()) {
            BigDecimal expectedTotal = templateDefault(category.name());
            assertEquals(expectedTotal, category.plannedTotal(), category.name());
            BigDecimal distributed = category.weeks().stream()
                    .map(BudgetPlanningOutputPort.WeekPlan::plannedAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            assertEquals(expectedTotal, distributed, category.name());
            assertTrue(category.weeks().stream().allMatch(week -> week.weight() == 100),
                    "Pesos deveriam voltar a 100% em " + category.name());
        }
        assertCurrentAccountDistribution(reset, 100);
    }

    @Test
    void openingBudgetCreatesOnlySavingsCategoriesAndTheCurrentAccountField() {
        saveBudget();
        templates.save(new CategoryTemplate(UUID.randomUUID(), SAVINGS_NAME, new BigDecimal("3000.00"), 0));

        useCase.open(BUDGET_ID);

        BudgetPlanningOutputPort.PlanningView view = presenter.state();
        assertNotNull(view);
        assertEquals(List.of(SAVINGS_NAME),
                view.categories().stream().map(BudgetPlanningOutputPort.CategoryPlan::name).toList());
        assertEquals(CURRENT_ACCOUNT, view.currentAccountAmount());
        assertCurrentAccountDistribution(view, 100);
    }

    @Test
    void adjustingTheCurrentAccountWeightPreservesItsTotal() {
        saveBudget();
        useCase.open(BUDGET_ID);
        BudgetPlanningOutputPort.WeekPlan firstWeek = presenter.state().currentAccountWeeks().getFirst();

        useCase.adjustCurrentAccountWeekWeight(BUDGET_ID, firstWeek.id(), 10);

        assertEquals(110, presenter.state().currentAccountWeeks().getFirst().weight());
        assertEquals(CURRENT_ACCOUNT, distributedCurrentAccount(presenter.state()));
    }

    @Test
    void savingPlanningPersistsSplitCategoriesAndWeightsAtOnce() {
        saveBudget();
        templates.save(new CategoryTemplate(UUID.randomUUID(), SAVINGS_NAME, new BigDecimal("3000.00"), 0));
        useCase.open(BUDGET_ID);
        BudgetPlanningOutputPort.PlanningView view = presenter.state();
        BudgetPlanningOutputPort.CategoryPlan category = view.categories().getFirst();
        UUID firstWeek = category.weeks().getFirst().id();
        Map<UUID, Integer> categoryWeights = new HashMap<>();
        category.weeks().forEach(week -> categoryWeights.put(week.id(), week.id().equals(firstWeek) ? 110 : 100));
        Map<UUID, Integer> currentWeights = new HashMap<>();
        view.currentAccountWeeks().forEach(week -> currentWeights.put(week.id(), 100));

        useCase.savePlanning(BUDGET_ID, new PlanningUpdate(new BigDecimal("1500.00"), new BigDecimal("200.00"),
                currentWeights, List.of(new CategoryUpdate(category.id(), "Mercado da semana",
                        new BigDecimal("2500.00"), categoryWeights))));

        BudgetPlanningOutputPort.PlanningView saved = presenter.state();
        assertNotNull(saved);
        assertEquals(new BigDecimal("1500.00"), saved.currentAccountAmount());
        assertEquals(new BigDecimal("200.00"), saved.reserveAmount());
        BudgetPlanningOutputPort.CategoryPlan savedCategory = saved.categories().stream()
                .filter(item -> item.id().equals(category.id())).findFirst().orElseThrow();
        assertEquals("Mercado da semana", savedCategory.name());
        assertEquals(new BigDecimal("2500.00"), savedCategory.plannedTotal());
        assertEquals(new BigDecimal("2500.00"), savedCategory.weeks().stream()
                .map(BudgetPlanningOutputPort.WeekPlan::plannedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        assertEquals(110, savedCategory.weeks().stream()
                .filter(week -> week.id().equals(firstWeek)).findFirst().orElseThrow().weight());
        assertEquals(new BigDecimal("1500.00"), distributedCurrentAccount(saved));
        Budget stored = budgets.findById(BUDGET_ID).orElseThrow();
        assertEquals(new BigDecimal("1500.00"), stored.currentAccountAmount());
        assertEquals(new BigDecimal("200.00"), stored.reserveAmount());
    }

    @Test
    void removingACategoryDeletesItWithoutChangingTemplatesOrOtherCategories() {
        saveBudget();
        templates.save(new CategoryTemplate(UUID.randomUUID(), SAVINGS_NAME, new BigDecimal("3000.00"), 0));
        templates.save(new CategoryTemplate(UUID.randomUUID(), "Lazer", new BigDecimal("500.00"), 1));
        useCase.open(BUDGET_ID);
        BudgetCategory removed = category(SAVINGS_NAME);
        assertTrue(!allocations.findByCategoryId(removed.id()).isEmpty());

        useCase.removeCategory(BUDGET_ID, removed.id());

        assertTrue(presenter.state().categories().stream().noneMatch(item -> item.id().equals(removed.id())));
        assertTrue(categories.findByBudgetId(BUDGET_ID).stream().noneMatch(item -> item.id().equals(removed.id())));
        assertTrue(allocations.findByCategoryId(removed.id()).isEmpty());
        assertEquals(2, templates.findAll().size());
        assertTrue(presenter.state().categories().stream().anyMatch(item -> item.name().equals("Lazer")));
    }

    @Test
    void invalidBatchSaveKeepsThePersistedPlanningUntouched() {
        saveBudget();
        templates.save(new CategoryTemplate(UUID.randomUUID(), SAVINGS_NAME, new BigDecimal("3000.00"), 0));
        useCase.open(BUDGET_ID);
        BudgetPlanningOutputPort.CategoryPlan category = presenter.state().categories().getFirst();
        Map<UUID, Integer> categoryWeights = new HashMap<>();
        category.weeks().forEach(week -> categoryWeights.put(week.id(), 100));

        useCase.savePlanning(BUDGET_ID, new PlanningUpdate(new BigDecimal("1500.00"), new BigDecimal("200.00"),
                Map.of(), List.of(new CategoryUpdate(category.id(), "Nome novo",
                        new BigDecimal("2500.00"), categoryWeights))));

        assertNull(presenter.state());
        BudgetCategory persisted = category(SAVINGS_NAME);
        assertEquals(SAVINGS_NAME, persisted.name());
        assertEquals(new BigDecimal("3000.00"), persisted.plannedTotal());
        assertEquals(CURRENT_ACCOUNT, budgets.findById(BUDGET_ID).orElseThrow().currentAccountAmount());
    }

    private void saveBudget() {
        budgets.save(Budget.create(BUDGET_ID, "Casa", LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1), new BigDecimal("5000.00"), CURRENT_ACCOUNT,
                BigDecimal.ZERO, Instant.parse("2026-01-01T00:00:00Z")));
    }

    private void assertCurrentAccountDistribution(BudgetPlanningOutputPort.PlanningView view, int expectedWeight) {
        assertTrue(!view.currentAccountWeeks().isEmpty());
        assertEquals(CURRENT_ACCOUNT, distributedCurrentAccount(view));
        assertTrue(view.currentAccountWeeks().stream().allMatch(week -> week.weight() == expectedWeight));
    }

    private BigDecimal distributedCurrentAccount(BudgetPlanningOutputPort.PlanningView view) {
        return view.currentAccountWeeks().stream()
                .map(BudgetPlanningOutputPort.WeekPlan::plannedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BudgetCategory category(String name) {
        return categories.findByBudgetId(BUDGET_ID).stream()
                .filter(category -> category.name().equals(name))
                .findFirst().orElseThrow();
    }

    private BigDecimal templateDefault(String name) {
        return templates.findAll().stream()
                .filter(template -> template.name().equals(name))
                .findFirst().orElseThrow().defaultTotal();
    }

    private static final class InMemoryBudgets implements BudgetStore {
        private final Map<UUID, Budget> data = new HashMap<>();

        @Override public void save(Budget budget) { data.put(budget.id(), budget); }
        @Override public List<Budget> findAll() { return List.copyOf(data.values()); }
        @Override public Optional<Budget> findById(UUID id) { return Optional.ofNullable(data.get(id)); }
        @Override public void delete(UUID id) { data.remove(id); }
    }

    private static final class InMemoryCategories implements BudgetCategoryStore {
        private final Map<UUID, BudgetCategory> data = new HashMap<>();

        @Override public List<BudgetCategory> findByBudgetId(UUID budgetId) {
            return data.values().stream()
                    .filter(category -> category.budgetId().equals(budgetId))
                    .sorted(Comparator.comparing(BudgetCategory::name))
                    .toList();
        }

        @Override public void replaceForBudget(UUID budgetId, List<BudgetCategory> categories) {
            data.values().removeIf(category -> category.budgetId().equals(budgetId));
            categories.forEach(category -> data.put(category.id(), category));
        }

        @Override public void save(BudgetCategory category) { data.put(category.id(), category); }
        @Override public void delete(UUID id) { data.remove(id); }
    }

    private static final class InMemoryWeeks implements BudgetWeekStore {
        private final Map<UUID, List<BudgetWeek>> data = new HashMap<>();

        @Override public void replaceForBudget(UUID budgetId, List<BudgetWeek> budgetWeeks) {
            data.put(budgetId, List.copyOf(budgetWeeks));
        }

        @Override public List<BudgetWeek> findByBudgetId(UUID budgetId) {
            return data.getOrDefault(budgetId, List.of());
        }
    }

    private static final class InMemoryAllocations implements WeeklyAllocationStore {
        private final Map<UUID, List<WeeklyAllocation>> data = new HashMap<>();

        @Override public void replaceForCategory(UUID categoryId, List<WeeklyAllocation> allocations) {
            data.put(categoryId, List.copyOf(allocations));
        }

        @Override public List<WeeklyAllocation> findByCategoryId(UUID categoryId) {
            return data.getOrDefault(categoryId, List.of());
        }
        @Override public void deleteForCategory(UUID categoryId) { data.remove(categoryId); }
    }

    private static final class InMemoryCurrentAccountAllocations implements CurrentAccountAllocationStore {
        private final Map<UUID, List<CurrentAccountAllocation>> data = new HashMap<>();

        @Override public void replaceForBudget(UUID budgetId, List<CurrentAccountAllocation> allocations) {
            data.put(budgetId, List.copyOf(allocations));
        }

        @Override public List<CurrentAccountAllocation> findByBudgetId(UUID budgetId) {
            return data.getOrDefault(budgetId, List.of());
        }
    }

    private static final class InMemoryTemplates implements CategoryTemplateStore {
        private final Map<UUID, CategoryTemplate> data = new HashMap<>();

        @Override public List<CategoryTemplate> findAll() {
            return new ArrayList<>(data.values()).stream()
                    .sorted(Comparator.comparingInt(CategoryTemplate::position))
                    .toList();
        }

        @Override public void save(CategoryTemplate template) { data.put(template.id(), template); }
        @Override public void delete(UUID id) { data.remove(id); }
        @Override public void replaceAll(List<CategoryTemplate> templates) {
            data.clear();
            templates.forEach(template -> data.put(template.id(), template));
        }
    }
}
