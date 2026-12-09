package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record Expense(UUID id, UUID budgetId, UUID categoryId, LocalDate spentOn,
                      BigDecimal amount, String description) {
    public Expense {
        Objects.requireNonNull(id);
        Objects.requireNonNull(budgetId);
        Objects.requireNonNull(categoryId);
        Objects.requireNonNull(spentOn);
        Objects.requireNonNull(amount);
        description = description == null ? "" : description.trim();
        if (amount.signum() <= 0) throw new IllegalArgumentException("A despesa deve ser maior que zero.");
        amount = amount.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }

    public static Expense forBudget(UUID id, Budget budget, BudgetCategory category, LocalDate spentOn,
                                    BigDecimal amount, String description) {
        Objects.requireNonNull(budget, "Orçamento obrigatório");
        Objects.requireNonNull(category, "Categoria obrigatória");
        if (!budget.id().equals(category.budgetId())) {
            throw new IllegalArgumentException("A categoria não pertence ao orçamento selecionado.");
        }
        if (category.accountType() != AccountType.SAVINGS) {
            throw new IllegalArgumentException("Gastos livres da conta corrente não recebem lançamentos individuais.");
        }
        if (budget.stage() != BudgetStage.TRACKING) {
            throw new IllegalArgumentException("Consolide o orçamento antes de registrar despesas.");
        }
        if (spentOn == null || spentOn.isBefore(budget.startDate()) || !spentOn.isBefore(budget.endDateExclusive())) {
            throw new IllegalArgumentException("A data da despesa deve estar dentro do período do orçamento.");
        }
        return new Expense(id, budget.id(), category.id(), spentOn, amount, description);
    }
}
