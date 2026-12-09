package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record WeeklyAllocation(UUID categoryId, UUID weekId, int weight, BigDecimal plannedAmount) {
    public WeeklyAllocation {
        Objects.requireNonNull(categoryId);
        Objects.requireNonNull(weekId);
        Objects.requireNonNull(plannedAmount);
        if (weight < 0) throw new IllegalArgumentException("O peso não pode ser negativo.");
        if (plannedAmount.signum() < 0) throw new IllegalArgumentException("O valor semanal não pode ser negativo.");
        plannedAmount = plannedAmount.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }
}
