package br.com.narvane.domain.budget;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record BudgetWeek(UUID id, UUID budgetId, int position, LocalDate startDate,
                        LocalDate endDateExclusive) {
    public BudgetWeek {
        Objects.requireNonNull(id);
        Objects.requireNonNull(budgetId);
        Objects.requireNonNull(startDate);
        Objects.requireNonNull(endDateExclusive);
        if (position < 0) throw new IllegalArgumentException("A posição da semana não pode ser negativa.");
        if (!startDate.isBefore(endDateExclusive)) throw new IllegalArgumentException("A semana precisa conter ao menos um dia.");
    }
}
