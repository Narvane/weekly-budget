package br.com.narvane.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.narvane.adapters.output.presenter.BudgetMonitoringPresenter;
import br.com.narvane.application.port.output.AccountBalanceStore;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.MonitoringView;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.WeekMonitoring;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.application.port.output.CurrentAccountAllocationStore;
import br.com.narvane.application.port.output.ExpenseStore;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.domain.budget.AccountBalanceUpdate;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetCategory;
import br.com.narvane.domain.budget.BudgetWeek;
import br.com.narvane.domain.budget.CurrentAccountAllocation;
import br.com.narvane.domain.budget.Expense;
import br.com.narvane.domain.budget.WeeklyAllocation;

class BudgetMonitoringUseCaseTest {
    private static final UUID BUDGET_ID = UUID.randomUUID();
    private static final UUID CATEGORY_ID = UUID.randomUUID();
    private static final UUID WEEK_ID = UUID.randomUUID();
    private static final UUID BALANCE_ID = UUID.randomUUID();
    private static final LocalDate WEEK_START = LocalDate.of(2026, 1, 5);
    private static final LocalDate WEEK_END = LocalDate.of(2026, 1, 12);

    private final InMemoryBudgets budgets = new InMemoryBudgets();
    private final InMemoryCategories categories = new InMemoryCategories();
    private final InMemoryWeeks weeks = new InMemoryWeeks();
    private final InMemoryAllocations allocations = new InMemoryAllocations();
    private final InMemoryCurrentAccountAllocations currentAccountAllocations = new InMemoryCurrentAccountAllocations();
    private final InMemoryExpenses expenses = new InMemoryExpenses();
    private final InMemoryBalances balances = new InMemoryBalances();
    private final BudgetMonitoringPresenter presenter = new BudgetMonitoringPresenter();
    private final BudgetMonitoringUseCase useCase = new BudgetMonitoringUseCase(
            budgets, categories, weeks, allocations, currentAccountAllocations, expenses, balances, presenter);

    @Test
    void currentAccountBlockReconcilesPlannedRecognizedAndAvailableWithoutUpdates() {
        saveConsolidatedBudget();
        saveCurrentAccountAllocation(new BigDecimal("500.00"));

        useCase.open(BUDGET_ID, WEEK_START.plusDays(2));

        MonitoringView view = presenter.state();
        WeekMonitoring week = view.weeks().getFirst();
        assertEquals(new BigDecimal("1500.00"), week.planned());
        assertEquals(new BigDecimal("0.00"), week.spent());
        assertEquals(new BigDecimal("1500.00"), week.available());
        assertEquals(new BigDecimal("500.00"), week.currentAccountPlanned());
        assertEquals(new BigDecimal("0.00"), week.recognizedFreeSpending());
        assertEquals(new BigDecimal("500.00"), view.currentBalance());
        assertNull(view.lastBalanceUpdateDate());
        assertEquals(new BigDecimal("1000.00"), view.savingsBalance());
    }

    @Test
    void currentAccountBlockRecognizesFreeSpendingFromTheLatestBalanceUpdate() {
        saveConsolidatedBudget();
        saveCurrentAccountAllocation(new BigDecimal("500.00"));
        balances.save(new AccountBalanceUpdate(BALANCE_ID, BUDGET_ID, WEEK_START.plusDays(2),
                new BigDecimal("450.00"), Instant.parse("2026-01-07T12:00:00Z")));

        useCase.open(BUDGET_ID, WEEK_START.plusDays(4));

        MonitoringView view = presenter.state();
        WeekMonitoring week = view.weeks().getFirst();
        assertEquals(new BigDecimal("1500.00"), week.planned());
        assertEquals(new BigDecimal("50.00"), week.recognizedFreeSpending());
        assertEquals(new BigDecimal("50.00"), week.spent());
        assertEquals(new BigDecimal("1450.00"), week.available());
        assertEquals(new BigDecimal("450.00"), view.currentBalance());
        assertEquals(WEEK_START.plusDays(2), view.lastBalanceUpdateDate());
        assertEquals(new BigDecimal("50.00"), view.balanceUpdates().getFirst().recognizedSpending());
    }

    private void saveConsolidatedBudget() {
        Budget budget = Budget.create(BUDGET_ID, "Casa", LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1), new BigDecimal("5000.00"), new BigDecimal("500.00"),
                BigDecimal.ZERO, Instant.parse("2026-01-01T00:00:00Z"))
                .beginPlanning().consolidate();
        budgets.save(budget);
        categories.save(new BudgetCategory(CATEGORY_ID, BUDGET_ID, "Mercado", new BigDecimal("1000.00")));
        weeks.replaceForBudget(BUDGET_ID, List.of(new BudgetWeek(WEEK_ID, BUDGET_ID, 0, WEEK_START, WEEK_END)));
        allocations.replaceForCategory(CATEGORY_ID, List.of(
                new WeeklyAllocation(CATEGORY_ID, WEEK_ID, 100, new BigDecimal("1000.00"))));
    }

    private void saveCurrentAccountAllocation(BigDecimal amount) {
        currentAccountAllocations.replaceForBudget(BUDGET_ID, List.of(
                new CurrentAccountAllocation(BUDGET_ID, WEEK_ID, 100, amount)));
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
            return data.values().stream().filter(category -> category.budgetId().equals(budgetId)).toList();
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

    private static final class InMemoryExpenses implements ExpenseStore {
        private final Map<UUID, Expense> data = new HashMap<>();
        @Override public List<Expense> findByBudgetId(UUID budgetId) {
            return data.values().stream().filter(expense -> expense.budgetId().equals(budgetId)).toList();
        }
        @Override public void save(Expense expense) { data.put(expense.id(), expense); }
        @Override public void delete(UUID id) { data.remove(id); }
    }

    private static final class InMemoryBalances implements AccountBalanceStore {
        private final Map<UUID, AccountBalanceUpdate> data = new HashMap<>();
        @Override public List<AccountBalanceUpdate> findByBudgetId(UUID budgetId) {
            return new ArrayList<>(data.values()).stream()
                    .filter(update -> update.budgetId().equals(budgetId)).toList();
        }
        @Override public Optional<AccountBalanceUpdate> findById(UUID id) { return Optional.ofNullable(data.get(id)); }
        @Override public void save(AccountBalanceUpdate update) { data.put(update.id(), update); }
        @Override public void delete(UUID id) { data.remove(id); }
    }
}
