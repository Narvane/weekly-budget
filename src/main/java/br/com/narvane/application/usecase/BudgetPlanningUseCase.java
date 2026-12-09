package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import br.com.narvane.application.port.input.BudgetPlanningInputPort;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetCategory;
import br.com.narvane.domain.budget.BudgetWeek;
import br.com.narvane.domain.budget.BudgetWeekCalculator;
import br.com.narvane.domain.budget.CategoryTemplate;
import br.com.narvane.domain.budget.WeeklyAllocation;
import br.com.narvane.domain.budget.WeeklyAllocationCalculator;

public class BudgetPlanningUseCase implements BudgetPlanningInputPort {
    private final BudgetStore budgets;
    private final BudgetCategoryStore categories;
    private final BudgetWeekStore weeks;
    private final WeeklyAllocationStore allocations;
    private final CategoryTemplateStore templates;
    private final BudgetPlanningOutputPort output;

    public BudgetPlanningUseCase(BudgetStore budgets, BudgetCategoryStore categories, BudgetWeekStore weeks,
                                 WeeklyAllocationStore allocations, CategoryTemplateStore templates,
                                 BudgetPlanningOutputPort output) {
        this.budgets = budgets; this.categories = categories; this.weeks = weeks;
        this.allocations = allocations; this.templates = templates; this.output = output;
    }

    @Override public void open(UUID budgetId) {
        run(budgetId, () -> {
            Budget planning = requireBudget(budgetId).beginPlanning();
            budgets.save(planning);
            List<BudgetCategory> snapshots = categories.findByBudgetId(budgetId);
            if (snapshots.isEmpty()) {
                snapshots = templates.findAll().stream().map(template -> copyTemplate(budgetId, template)).toList();
                categories.replaceForBudget(budgetId, snapshots);
            }
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            if (budgetWeeks.isEmpty()) budgetWeeks = rebuildWeeks(planning);
            for (BudgetCategory category : snapshots) ensureAllocations(category, budgetWeeks);
            snapshots = syncCurrentAccount(planning, snapshots, budgetWeeks);
            present(planning, snapshots, budgetWeeks);
        });
    }

    @Override public void updateCategory(UUID budgetId, UUID categoryId, String name, BigDecimal total) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            BudgetCategory existing = requireCategory(budgetId, categoryId);
            BudgetCategory changed = new BudgetCategory(existing.id(), budgetId, name, existing.accountType(), total);
            categories.save(changed);
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            saveDistribution(changed, budgetWeeks, weightsFor(changed, budgetWeeks));
            present(budget, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    @Override public void adjustWeekWeight(UUID budgetId, UUID categoryId, UUID weekId, int delta) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            BudgetCategory category = requireCategory(budgetId, categoryId);
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            Map<UUID, Integer> changedWeights = WeeklyAllocationCalculator.adjustWeight(weightsFor(category, budgetWeeks), weekId, delta);
            saveDistribution(category, budgetWeeks, changedWeights);
            present(budget, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    @Override public void changeWeekBoundaryMode(UUID budgetId, br.com.narvane.domain.budget.WeekBoundaryMode mode) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId).withWeekBoundaryMode(mode);
            budgets.save(budget);
            List<BudgetWeek> budgetWeeks = rebuildWeeks(budget);
            List<BudgetCategory> snapshots = categories.findByBudgetId(budgetId);
            for (BudgetCategory category : snapshots) saveDistribution(category, budgetWeeks, defaultWeights(budgetWeeks));
            present(budget, snapshots, budgetWeeks);
        });
    }

    @Override public void updateReserve(UUID budgetId, BigDecimal reserveAmount) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            if (reserveAmount == null || reserveAmount.signum() < 0) {
                throw new IllegalArgumentException("A reserva não pode ser negativa.");
            }
            if (reserveAmount.compareTo(budget.salaryReference()) > 0) {
                throw new IllegalArgumentException("A reserva não pode ser maior que o salário de referência.");
            }
            Budget changed = budget.withReserve(reserveAmount);
            budgets.save(changed);
            present(changed, categories.findByBudgetId(budgetId), weeks.findByBudgetId(budgetId));
        });
    }

    @Override public void updateSplit(UUID budgetId, BigDecimal currentAccountAmount, BigDecimal reserveAmount) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            if (currentAccountAmount == null || currentAccountAmount.signum() < 0) {
                throw new IllegalArgumentException("A conta corrente não pode ser negativa.");
            }
            if (reserveAmount == null || reserveAmount.signum() < 0) {
                throw new IllegalArgumentException("A reserva não pode ser negativa.");
            }
            if (currentAccountAmount.compareTo(budget.salaryReference()) > 0) {
                throw new IllegalArgumentException("A conta corrente não pode ser maior que o salário.");
            }
            BigDecimal savings = budget.salaryReference().subtract(currentAccountAmount);
            if (reserveAmount.compareTo(savings) > 0) {
                throw new IllegalArgumentException("A reserva não pode ser maior que a poupança.");
            }
            List<BudgetCategory> snapshots = categories.findByBudgetId(budgetId);
            List<BudgetCategory> currentCategories = snapshots.stream()
                    .filter(category -> category.accountType() == AccountType.CURRENT_ACCOUNT)
                    .toList();
            if (currentCategories.isEmpty()) {
                throw new IllegalArgumentException("Cadastre uma categoria de conta corrente antes de definir a divisão.");
            }
            Budget changed = budget.withSplit(currentAccountAmount, reserveAmount);
            budgets.save(changed);
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            for (int i = 0; i < currentCategories.size(); i++) {
                BudgetCategory category = currentCategories.get(i);
                BigDecimal total = i == 0 ? currentAccountAmount : BigDecimal.ZERO.setScale(2);
                BudgetCategory updated = new BudgetCategory(category.id(), budgetId, category.name(),
                        category.accountType(), total);
                categories.save(updated);
                saveDistribution(updated, budgetWeeks, weightsFor(updated, budgetWeeks));
            }
            present(changed, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    private List<BudgetCategory> syncCurrentAccount(Budget budget, List<BudgetCategory> snapshots,
                                                   List<BudgetWeek> budgetWeeks) {
        List<BudgetCategory> currentCategories = snapshots.stream()
                .filter(category -> category.accountType() == AccountType.CURRENT_ACCOUNT)
                .toList();
        if (currentCategories.size() != 1) return snapshots;
        BudgetCategory category = currentCategories.getFirst();
        if (category.plannedTotal().compareTo(budget.currentAccountAmount()) == 0) return snapshots;
        BudgetCategory updated = new BudgetCategory(category.id(), budget.id(), category.name(),
                AccountType.CURRENT_ACCOUNT, budget.currentAccountAmount());
        categories.save(updated);
        saveDistribution(updated, budgetWeeks, weightsFor(updated, budgetWeeks));
        return categories.findByBudgetId(budget.id());
    }

    private void ensureAllocations(BudgetCategory category, List<BudgetWeek> budgetWeeks) {
        List<WeeklyAllocation> current = allocations.findByCategoryId(category.id());
        if (current.size() == budgetWeeks.size() && current.stream().allMatch(a -> budgetWeeks.stream().anyMatch(w -> w.id().equals(a.weekId())))) return;
        saveDistribution(category, budgetWeeks, defaultWeights(budgetWeeks));
    }

    private List<BudgetWeek> rebuildWeeks(Budget budget) {
        List<BudgetWeek> calculated = BudgetWeekCalculator.calculate(budget.id(), budget.startDate(), budget.endDateExclusive(), budget.weekBoundaryMode());
        weeks.replaceForBudget(budget.id(), calculated);
        return calculated;
    }

    private BudgetCategory copyTemplate(UUID budgetId, CategoryTemplate template) {
        return new BudgetCategory(UUID.randomUUID(), budgetId, template.name(), template.accountType(), template.defaultTotal());
    }

    private Map<UUID, Integer> weightsFor(BudgetCategory category, List<BudgetWeek> budgetWeeks) {
        Map<UUID, Integer> saved = new HashMap<>();
        allocations.findByCategoryId(category.id()).forEach(item -> saved.put(item.weekId(), item.weight()));
        Map<UUID, Integer> result = new HashMap<>();
        budgetWeeks.forEach(week -> result.put(week.id(), saved.getOrDefault(week.id(), 100)));
        return result;
    }

    private Map<UUID, Integer> defaultWeights(List<BudgetWeek> budgetWeeks) {
        Map<UUID, Integer> result = new HashMap<>();
        budgetWeeks.forEach(week -> result.put(week.id(), 100));
        return result;
    }

    private void saveDistribution(BudgetCategory category, List<BudgetWeek> budgetWeeks, Map<UUID, Integer> weights) {
        List<WeeklyAllocation> calculated = WeeklyAllocationCalculator.distribute(category.id(), category.plannedTotal(), budgetWeeks, weights);
        allocations.replaceForCategory(category.id(), calculated);
    }

    private void present(Budget budget, List<BudgetCategory> snapshots, List<BudgetWeek> budgetWeeks) {
        List<BudgetPlanningOutputPort.CategoryPlan> plans = snapshots.stream().map(category -> {
            Map<UUID, WeeklyAllocation> byWeek = new HashMap<>();
            allocations.findByCategoryId(category.id()).forEach(allocation -> byWeek.put(allocation.weekId(), allocation));
            List<BudgetPlanningOutputPort.WeekPlan> weekPlans = budgetWeeks.stream().map(week -> {
                WeeklyAllocation allocation = byWeek.get(week.id());
                int weight = allocation == null ? 100 : allocation.weight();
                BigDecimal amount = allocation == null ? BigDecimal.ZERO.setScale(2) : allocation.plannedAmount();
                return new BudgetPlanningOutputPort.WeekPlan(week.id(), week.position(), week.startDate(), week.endDateExclusive(), weight, amount);
            }).toList();
            return new BudgetPlanningOutputPort.CategoryPlan(category.id(), category.name(), category.accountType(), category.plannedTotal(), weekPlans);
        }).toList();
        output.present(new BudgetPlanningOutputPort.PlanningView(budget.id(), budget.name(), budget.startDate(),
                budget.endDateExclusive(), budget.salaryReference(), budget.currentAccountAmount(),
                budget.reserveAmount(), budget.weekBoundaryMode(), plans));
    }

    private Budget requireBudget(UUID budgetId) {
        return budgets.findById(budgetId).orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
    }
    private Budget requireEditableBudget(UUID budgetId) { Budget budget = requireBudget(budgetId); budget.requirePlanEditable(); return budget; }
    private BudgetCategory requireCategory(UUID budgetId, UUID categoryId) {
        return categories.findByBudgetId(budgetId).stream().filter(item -> item.id().equals(categoryId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada neste orçamento."));
    }
    private void run(UUID budgetId, Runnable operation) {
        try { operation.run(); }
        catch (IllegalArgumentException | IllegalStateException exception) { output.presentFailure(budgetId, exception.getMessage()); }
    }
}
