package br.com.narvane.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.narvane.adapters.output.presenter.BalanceUpdatePresenter;
import br.com.narvane.application.port.output.AccountBalanceStore;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.domain.budget.AccountBalanceUpdate;
import br.com.narvane.domain.budget.Budget;

class BalanceUpdateUseCaseTest {
    private static final UUID BUDGET_ID = UUID.randomUUID();
    private static final UUID UPDATE_ID = UUID.randomUUID();
    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final LocalDate END = LocalDate.of(2026, 2, 1);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-15T12:00:00Z"), ZoneOffset.UTC);

    private final InMemoryBudgets budgets = new InMemoryBudgets();
    private final InMemoryBalances balances = new InMemoryBalances();
    private final BalanceUpdatePresenter presenter = new BalanceUpdatePresenter();
    private final BalanceUpdateUseCase useCase = new BalanceUpdateUseCase(budgets, balances, presenter, CLOCK);

    @Test
    void rejectsUpdateWhenBudgetIsNotInTracking() {
        budgets.save(Budget.create(BUDGET_ID, "Rascunho", START, END, new BigDecimal("5000.00"),
                new BigDecimal("1000.00"), BigDecimal.ZERO, Instant.parse("2026-01-01T00:00:00Z")));

        useCase.update(BUDGET_ID, null, LocalDate.of(2026, 1, 10), new BigDecimal("900.00"));

        assertTrue(presenter.state().error());
        assertEquals("Consolide o orçamento antes de atualizar o saldo.", presenter.state().message());
        assertTrue(balances.findByBudgetId(BUDGET_ID).isEmpty());
    }

    @Test
    void rejectsUpdateWithDateOutsideBudgetPeriod() {
        saveTrackingBudget();

        useCase.update(BUDGET_ID, null, LocalDate.of(2026, 2, 1), new BigDecimal("900.00"));

        assertTrue(presenter.state().error());
        assertEquals("A data da atualização deve estar dentro do período do orçamento.",
                presenter.state().message());
        assertTrue(balances.findByBudgetId(BUDGET_ID).isEmpty());
    }

    @Test
    void rejectsUpdateWithFutureDate() {
        saveTrackingBudget();

        useCase.update(BUDGET_ID, null, LocalDate.of(2026, 1, 20), new BigDecimal("900.00"));

        assertTrue(presenter.state().error());
        assertEquals("A data da atualização não pode estar no futuro.", presenter.state().message());
        assertTrue(balances.findByBudgetId(BUDGET_ID).isEmpty());
    }

    @Test
    void rejectsUpdateWithNullBalance() {
        saveTrackingBudget();

        useCase.update(BUDGET_ID, null, LocalDate.of(2026, 1, 10), null);

        assertTrue(presenter.state().error());
        assertEquals("Informe o saldo da conta corrente.", presenter.state().message());
        assertTrue(balances.findByBudgetId(BUDGET_ID).isEmpty());
    }

    @Test
    void rejectsEditingMissingUpdate() {
        saveTrackingBudget();

        useCase.update(BUDGET_ID, UPDATE_ID, LocalDate.of(2026, 1, 10), new BigDecimal("900.00"));

        assertTrue(presenter.state().error());
        assertEquals("Atualização de saldo não encontrada neste orçamento.", presenter.state().message());
    }

    @Test
    void rejectsDeletingMissingUpdate() {
        saveTrackingBudget();

        useCase.delete(BUDGET_ID, UPDATE_ID);

        assertTrue(presenter.state().error());
        assertEquals("Atualização de saldo não encontrada neste orçamento.", presenter.state().message());
    }

    @Test
    void savesValidUpdate() {
        saveTrackingBudget();

        useCase.update(BUDGET_ID, null, LocalDate.of(2026, 1, 10), new BigDecimal("900.00"));

        assertFalse(presenter.state().error());
        assertEquals("Saldo atualizado.", presenter.state().message());
        List<AccountBalanceUpdate> stored = balances.findByBudgetId(BUDGET_ID);
        assertEquals(1, stored.size());
        assertEquals(new BigDecimal("900.00"), stored.getFirst().balance());
    }

    private void saveTrackingBudget() {
        budgets.save(Budget.create(BUDGET_ID, "Casa", START, END, new BigDecimal("5000.00"),
                new BigDecimal("1000.00"), BigDecimal.ZERO, Instant.parse("2026-01-01T00:00:00Z"))
                .beginPlanning().consolidate());
    }

    private static final class InMemoryBudgets implements BudgetStore {
        private final Map<UUID, Budget> data = new HashMap<>();
        @Override public void save(Budget budget) { data.put(budget.id(), budget); }
        @Override public List<Budget> findAll() { return List.copyOf(data.values()); }
        @Override public Optional<Budget> findById(UUID id) { return Optional.ofNullable(data.get(id)); }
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
