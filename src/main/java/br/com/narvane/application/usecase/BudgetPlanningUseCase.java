package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import br.com.narvane.application.port.input.BudgetPlanningInputPort;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.application.port.output.CurrentAccountAllocationStore;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetCategory;
import br.com.narvane.domain.budget.BudgetWeek;
import br.com.narvane.domain.budget.BudgetWeekCalculator;
import br.com.narvane.domain.budget.CategoryTemplate;
import br.com.narvane.domain.budget.CurrentAccountAllocation;
import br.com.narvane.domain.budget.WeeklyAllocation;
import br.com.narvane.domain.budget.WeeklyAllocationCalculator;

public class BudgetPlanningUseCase implements BudgetPlanningInputPort {
    private final BudgetStore budgets;
    private final BudgetCategoryStore categories;
    private final BudgetWeekStore weeks;
    private final WeeklyAllocationStore allocations;
    private final CurrentAccountAllocationStore currentAccountAllocations;
    private final CategoryTemplateStore templates;
    private final BudgetPlanningOutputPort output;

    public BudgetPlanningUseCase(BudgetStore budgets, BudgetCategoryStore categories, BudgetWeekStore weeks,
                                 WeeklyAllocationStore allocations, CurrentAccountAllocationStore currentAccountAllocations,
                                 CategoryTemplateStore templates, BudgetPlanningOutputPort output) {
        this.budgets = budgets; this.categories = categories; this.weeks = weeks;
        this.allocations = allocations; this.currentAccountAllocations = currentAccountAllocations;
        this.templates = templates; this.output = output;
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
            ensureCurrentAccountAllocations(planning, budgetWeeks);
            present(planning, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    @Override public void updateCategory(UUID budgetId, UUID categoryId, String name, BigDecimal total) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            BudgetCategory existing = requireCategory(budgetId, categoryId);
            BudgetCategory changed = new BudgetCategory(existing.id(), budgetId, name, total);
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

    @Override public void adjustCurrentAccountWeekWeight(UUID budgetId, UUID weekId, int delta) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            Map<UUID, Integer> changedWeights = WeeklyAllocationCalculator.adjustWeight(
                    currentAccountWeights(budget, budgetWeeks), weekId, delta);
            saveCurrentAccountDistribution(budget, budgetWeeks, changedWeights);
            present(budget, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    @Override public void changeWeekBoundaryMode(UUID budgetId, br.com.narvane.domain.budget.WeekBoundaryMode mode) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId).withWeekBoundaryMode(mode);
            budgets.save(budget);
            List<BudgetWeek> budgetWeeks = rebuildWeeks(budget);
            List<BudgetCategory> snapshots = resetCategories(budget);
            for (BudgetCategory category : snapshots) saveDistribution(category, budgetWeeks, defaultWeights(budgetWeeks));
            saveCurrentAccountDistribution(budget, budgetWeeks, defaultWeights(budgetWeeks));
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
            validateSplit(budget, currentAccountAmount, reserveAmount);
            Budget changed = budget.withSplit(currentAccountAmount, reserveAmount);
            budgets.save(changed);
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            saveCurrentAccountDistribution(changed, budgetWeeks, currentAccountWeights(changed, budgetWeeks));
            present(changed, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    @Override public void savePlanning(UUID budgetId, PlanningUpdate update) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            if (update == null) throw new IllegalArgumentException("Nenhuma alteração para salvar.");
            validateSplit(budget, update.currentAccountAmount(), update.reserveAmount());
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            if (update.categories() == null) {
                throw new IllegalArgumentException("As categorias do planejamento são obrigatórias.");
            }
            Map<UUID, BudgetCategory> existing = new HashMap<>();
            categories.findByBudgetId(budgetId).forEach(category -> existing.put(category.id(), category));
            Set<UUID> informed = new HashSet<>();
            List<PreparedCategory> prepared = new ArrayList<>();
            for (CategoryUpdate item : update.categories()) {
                if (item == null || item.id() == null) {
                    throw new IllegalArgumentException("Categoria inválida no planejamento.");
                }
                if (!informed.add(item.id())) {
                    throw new IllegalArgumentException("A mesma categoria foi enviada mais de uma vez.");
                }
                BudgetCategory current = existing.get(item.id());
                if (current == null) {
                    throw new IllegalArgumentException("Categoria não encontrada neste orçamento.");
                }
                BudgetCategory changedCategory = new BudgetCategory(current.id(), budgetId, item.name(), item.plannedTotal());
                prepared.add(new PreparedCategory(changedCategory,
                        validatedWeights(item.weekWeights(), budgetWeeks, changedCategory.name())));
            }
            Map<UUID, Integer> currentWeights = validatedWeights(update.currentAccountWeights(), budgetWeeks, "Conta corrente");
            Budget changed = budget.withSplit(update.currentAccountAmount(), update.reserveAmount());

            for (PreparedCategory item : prepared) {
                categories.save(item.category());
                saveDistribution(item.category(), budgetWeeks, item.weights());
            }
            saveCurrentAccountDistribution(changed, budgetWeeks, currentWeights);
            budgets.save(changed);
            present(changed, categories.findByBudgetId(budgetId), budgetWeeks);
        });
    }

    @Override public void removeCategory(UUID budgetId, UUID categoryId) {
        run(budgetId, () -> {
            Budget budget = requireEditableBudget(budgetId);
            requireCategory(budgetId, categoryId);
            categories.delete(categoryId);
            allocations.deleteForCategory(categoryId);
            present(budget, categories.findByBudgetId(budgetId), weeks.findByBudgetId(budgetId));
        });
    }

    private void validateSplit(Budget budget, BigDecimal currentAccountAmount, BigDecimal reserveAmount) {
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
    }

    private Map<UUID, Integer> validatedWeights(Map<UUID, Integer> weights, List<BudgetWeek> budgetWeeks, String owner) {
        if (weights == null) {
            throw new IllegalArgumentException("Os pesos de " + owner + " são obrigatórios.");
        }
        Map<UUID, Integer> result = new HashMap<>();
        for (BudgetWeek week : budgetWeeks) {
            Integer weight = weights.get(week.id());
            if (weight == null || weight < 0) {
                throw new IllegalArgumentException("Cada semana de " + owner + " precisa de um peso não negativo.");
            }
            result.put(week.id(), weight);
        }
        if (result.values().stream().allMatch(weight -> weight == 0)) {
            throw new IllegalArgumentException("Ao menos uma semana de " + owner + " precisa ter peso maior que zero.");
        }
        return result;
    }

    private void ensureCurrentAccountAllocations(Budget budget, List<BudgetWeek> budgetWeeks) {
        List<CurrentAccountAllocation> current = currentAccountAllocations.findByBudgetId(budget.id());
        boolean complete = current.size() == budgetWeeks.size()
                && current.stream().allMatch(allocation -> budgetWeeks.stream()
                        .anyMatch(week -> week.id().equals(allocation.weekId())))
                && current.stream().map(CurrentAccountAllocation::plannedAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .compareTo(budget.currentAccountAmount()) == 0;
        if (complete) return;
        saveCurrentAccountDistribution(budget, budgetWeeks, currentAccountWeights(budget, budgetWeeks));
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

    private List<BudgetCategory> resetCategories(Budget budget) {
        List<BudgetCategory> defaults = templates.findAll().stream()
                .map(template -> copyTemplate(budget.id(), template))
                .toList();
        categories.replaceForBudget(budget.id(), defaults);
        return categories.findByBudgetId(budget.id());
    }

    private BudgetCategory copyTemplate(UUID budgetId, CategoryTemplate template) {
        return new BudgetCategory(UUID.randomUUID(), budgetId, template.name(), template.defaultTotal());
    }

    private Map<UUID, Integer> weightsFor(BudgetCategory category, List<BudgetWeek> budgetWeeks) {
        Map<UUID, Integer> saved = new HashMap<>();
        allocations.findByCategoryId(category.id()).forEach(item -> saved.put(item.weekId(), item.weight()));
        return withDefaults(saved, budgetWeeks);
    }

    private Map<UUID, Integer> currentAccountWeights(Budget budget, List<BudgetWeek> budgetWeeks) {
        Map<UUID, Integer> saved = new HashMap<>();
        currentAccountAllocations.findByBudgetId(budget.id())
                .forEach(item -> saved.put(item.weekId(), item.weight()));
        return withDefaults(saved, budgetWeeks);
    }

    private Map<UUID, Integer> withDefaults(Map<UUID, Integer> saved, List<BudgetWeek> budgetWeeks) {
        Map<UUID, Integer> result = new HashMap<>();
        budgetWeeks.forEach(week -> result.put(week.id(), saved.getOrDefault(week.id(), 100)));
        return result;
    }

    private Map<UUID, Integer> defaultWeights(List<BudgetWeek> budgetWeeks) {
        return withDefaults(Map.of(), budgetWeeks);
    }

    private void saveDistribution(BudgetCategory category, List<BudgetWeek> budgetWeeks, Map<UUID, Integer> weights) {
        List<WeeklyAllocation> calculated = WeeklyAllocationCalculator.distribute(category.id(), category.plannedTotal(), budgetWeeks, weights);
        allocations.replaceForCategory(category.id(), calculated);
    }

    private void saveCurrentAccountDistribution(Budget budget, List<BudgetWeek> budgetWeeks, Map<UUID, Integer> weights) {
        Map<UUID, BigDecimal> amounts = WeeklyAllocationCalculator.distributeAmounts(
                budget.currentAccountAmount(), budgetWeeks, weights);
        List<CurrentAccountAllocation> calculated = budgetWeeks.stream()
                .map(week -> new CurrentAccountAllocation(budget.id(), week.id(),
                        weights.get(week.id()), amounts.get(week.id())))
                .toList();
        currentAccountAllocations.replaceForBudget(budget.id(), calculated);
    }

    private void present(Budget budget, List<BudgetCategory> snapshots, List<BudgetWeek> budgetWeeks) {
        Map<UUID, CurrentAccountAllocation> currentByWeek = new HashMap<>();
        currentAccountAllocations.findByBudgetId(budget.id())
                .forEach(allocation -> currentByWeek.put(allocation.weekId(), allocation));
        List<BudgetPlanningOutputPort.WeekPlan> currentAccountWeeks = budgetWeeks.stream()
                .map(week -> weekPlan(week, currentByWeek.get(week.id())))
                .toList();
        List<BudgetPlanningOutputPort.CategoryPlan> plans = snapshots.stream().map(category -> {
            Map<UUID, WeeklyAllocation> byWeek = new HashMap<>();
            allocations.findByCategoryId(category.id()).forEach(allocation -> byWeek.put(allocation.weekId(), allocation));
            List<BudgetPlanningOutputPort.WeekPlan> weekPlans = budgetWeeks.stream()
                    .map(week -> weekPlan(week, byWeek.get(week.id())))
                    .toList();
            return new BudgetPlanningOutputPort.CategoryPlan(category.id(), category.name(), category.plannedTotal(), weekPlans);
        }).toList();
        output.present(new BudgetPlanningOutputPort.PlanningView(budget.id(), budget.name(), budget.startDate(),
                budget.endDateExclusive(), budget.salaryReference(), budget.currentAccountAmount(),
                budget.reserveAmount(), budget.weekBoundaryMode(), currentAccountWeeks, plans));
    }

    private BudgetPlanningOutputPort.WeekPlan weekPlan(BudgetWeek week, WeeklyAllocation allocation) {
        int weight = allocation == null ? 100 : allocation.weight();
        BigDecimal amount = allocation == null ? BigDecimal.ZERO.setScale(2) : allocation.plannedAmount();
        return new BudgetPlanningOutputPort.WeekPlan(week.id(), week.position(), week.startDate(),
                week.endDateExclusive(), weight, amount);
    }

    private BudgetPlanningOutputPort.WeekPlan weekPlan(BudgetWeek week, CurrentAccountAllocation allocation) {
        int weight = allocation == null ? 100 : allocation.weight();
        BigDecimal amount = allocation == null ? BigDecimal.ZERO.setScale(2) : allocation.plannedAmount();
        return new BudgetPlanningOutputPort.WeekPlan(week.id(), week.position(), week.startDate(),
                week.endDateExclusive(), weight, amount);
    }

    private Budget requireBudget(UUID budgetId) {
        return budgets.findById(budgetId).orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
    }
    private Budget requireEditableBudget(UUID budgetId) { Budget budget = requireBudget(budgetId); budget.requirePlanEditable(); return budget; }
    private BudgetCategory requireCategory(UUID budgetId, UUID categoryId) {
        return categories.findByBudgetId(budgetId).stream().filter(item -> item.id().equals(categoryId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada neste orçamento."));
    }
    private record PreparedCategory(BudgetCategory category, Map<UUID, Integer> weights) { }

    private void run(UUID budgetId, Runnable operation) {
        try { operation.run(); }
        catch (IllegalArgumentException | IllegalStateException exception) { output.presentFailure(budgetId, exception.getMessage()); }
    }
}
