package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record CurrentAccountAllocation(UUID budgetId, UUID weekId, int weight, BigDecimal plannedAmount) {
    public CurrentAccountAllocation {
        Objects.requireNonNull(budgetId);
        Objects.requireNonNull(weekId);
        Objects.requireNonNull(plannedAmount);
        if (weight < 0) throw new IllegalArgumentException("O peso não pode ser negativo.");
        if (plannedAmount.signum() < 0) throw new IllegalArgumentException("O valor semanal não pode ser negativo.");
        plannedAmount = plannedAmount.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }
}
