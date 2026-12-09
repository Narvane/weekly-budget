package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import br.com.narvane.application.port.input.BalanceUpdateInputPort;
import br.com.narvane.application.port.output.AccountBalanceStore;
import br.com.narvane.application.port.output.BalanceUpdateOutputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.domain.budget.AccountBalanceUpdate;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetStage;

public class BalanceUpdateUseCase implements BalanceUpdateInputPort {
    private final BudgetStore budgets;
    private final AccountBalanceStore balances;
    private final BalanceUpdateOutputPort output;
    private final Clock clock;

    public BalanceUpdateUseCase(BudgetStore budgets, AccountBalanceStore balances,
                                BalanceUpdateOutputPort output, Clock clock) {
        this.budgets = budgets;
        this.balances = balances;
        this.output = output;
        this.clock = clock;
    }

    @Override
    public void update(UUID budgetId, UUID updateId, LocalDate effectiveOn, BigDecimal balance) {
        try {
            Budget budget = requireBudget(budgetId);
            if (budget.stage() != BudgetStage.TRACKING) {
                throw new IllegalStateException("Consolide o orçamento antes de atualizar o saldo.");
            }
            if (effectiveOn == null || effectiveOn.isBefore(budget.startDate())
                    || !effectiveOn.isBefore(budget.endDateExclusive())) {
                throw new IllegalArgumentException("A data da atualização deve estar dentro do período do orçamento.");
            }
            if (effectiveOn.isAfter(LocalDate.now(clock))) {
                throw new IllegalArgumentException("A data da atualização não pode estar no futuro.");
            }
            if (balance == null) {
                throw new IllegalArgumentException("Informe o saldo da conta corrente.");
            }
            AccountBalanceUpdate existing = updateId == null ? null : requireUpdate(budgetId, updateId);
            UUID resolvedId = existing == null ? UUID.randomUUID() : existing.id();
            Instant createdAt = existing == null ? clock.instant() : existing.createdAt();
            balances.save(new AccountBalanceUpdate(resolvedId, budgetId, effectiveOn, balance, createdAt));
            output.present(budgetId, resolvedId,
                    existing == null ? "Saldo atualizado." : "Atualização de saldo corrigida.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            output.presentFailure(budgetId, exception.getMessage());
        }
    }

    @Override
    public void delete(UUID budgetId, UUID updateId) {
        try {
            requireUpdate(budgetId, updateId);
            balances.delete(updateId);
            output.present(budgetId, updateId, "Atualização de saldo removida.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            output.presentFailure(budgetId, exception.getMessage());
        }
    }

    private Budget requireBudget(UUID budgetId) {
        return budgets.findById(budgetId)
                .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
    }

    private AccountBalanceUpdate requireUpdate(UUID budgetId, UUID updateId) {
        return balances.findById(updateId)
                .filter(update -> update.budgetId().equals(budgetId))
                .orElseThrow(() -> new IllegalArgumentException("Atualização de saldo não encontrada neste orçamento."));
    }
}
