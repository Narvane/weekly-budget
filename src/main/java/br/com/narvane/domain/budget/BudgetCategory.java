package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record BudgetCategory(UUID id, UUID budgetId, String name, AccountType accountType,
                             BigDecimal plannedTotal) {
    public BudgetCategory {
        Objects.requireNonNull(id);
        Objects.requireNonNull(budgetId);
        Objects.requireNonNull(accountType);
        Objects.requireNonNull(plannedTotal);
        name = name == null ? "" : name.trim();
        if (name.isBlank()) throw new IllegalArgumentException("A categoria precisa de um nome.");
        if (plannedTotal.signum() < 0) throw new IllegalArgumentException("O valor planejado não pode ser negativo.");
        plannedTotal = plannedTotal.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }
}
