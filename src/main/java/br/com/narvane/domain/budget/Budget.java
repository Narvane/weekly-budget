package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record Budget(UUID id, String name, LocalDate startDate, LocalDate endDateExclusive,
                     BigDecimal salaryReference, BigDecimal currentAccountAmount, BigDecimal reserveAmount,
                     BudgetStage stage, WeekBoundaryMode weekBoundaryMode, Instant createdAt) {
    public Budget {
        Objects.requireNonNull(id, "Identificador obrigatório");
        Objects.requireNonNull(startDate, "Data inicial obrigatória");
        Objects.requireNonNull(endDateExclusive, "Data final obrigatória");
        Objects.requireNonNull(salaryReference, "Salário de referência obrigatório");
        Objects.requireNonNull(currentAccountAmount, "Conta corrente obrigatória");
        Objects.requireNonNull(reserveAmount, "Reserva obrigatória");
        Objects.requireNonNull(stage, "Etapa obrigatória");
        Objects.requireNonNull(weekBoundaryMode, "Regra semanal obrigatória");
        Objects.requireNonNull(createdAt, "Data de criação obrigatória");
        name = name == null ? "" : name.trim();
        if (name.isBlank()) throw new IllegalArgumentException("Informe um nome para o orçamento.");
        if (!startDate.isBefore(endDateExclusive)) {
            throw new IllegalArgumentException("A data final deve ser posterior à data inicial.");
        }
        if (salaryReference.signum() < 0) {
            throw new IllegalArgumentException("O salário de referência não pode ser negativo.");
        }
        if (salaryReference.scale() > 2
                && salaryReference.compareTo(salaryReference.setScale(2, java.math.RoundingMode.DOWN)) != 0) {
            throw new IllegalArgumentException("O salário deve ter no máximo duas casas decimais.");
        }
        if (currentAccountAmount.signum() < 0) {
            throw new IllegalArgumentException("A conta corrente não pode ser negativa.");
        }
        if (currentAccountAmount.compareTo(salaryReference) > 0) {
            throw new IllegalArgumentException("A conta corrente não pode ser maior que o salário.");
        }
        if (currentAccountAmount.scale() > 2
                && currentAccountAmount.compareTo(currentAccountAmount.setScale(2, java.math.RoundingMode.DOWN)) != 0) {
            throw new IllegalArgumentException("A conta corrente deve ter no máximo duas casas decimais.");
        }
        if (reserveAmount.signum() < 0) {
            throw new IllegalArgumentException("A reserva não pode ser negativa.");
        }
        if (reserveAmount.compareTo(salaryReference.subtract(currentAccountAmount)) > 0) {
            throw new IllegalArgumentException("A reserva não pode ser maior que a poupança.");
        }
        if (reserveAmount.scale() > 2
                && reserveAmount.compareTo(reserveAmount.setScale(2, java.math.RoundingMode.DOWN)) != 0) {
            throw new IllegalArgumentException("A reserva deve ter no máximo duas casas decimais.");
        }
        salaryReference = salaryReference.setScale(2, java.math.RoundingMode.UNNECESSARY);
        currentAccountAmount = currentAccountAmount.setScale(2, java.math.RoundingMode.UNNECESSARY);
        reserveAmount = reserveAmount.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }

    public static Budget create(UUID id, String name, LocalDate startDate, LocalDate endDateExclusive,
                                BigDecimal salaryReference, Instant createdAt) {
        return create(id, name, startDate, endDateExclusive, salaryReference,
                BigDecimal.ZERO, BigDecimal.ZERO, createdAt);
    }

    public static Budget create(UUID id, String name, LocalDate startDate, LocalDate endDateExclusive,
                                BigDecimal salaryReference, BigDecimal currentAccountAmount,
                                BigDecimal reserveAmount, Instant createdAt) {
        return new Budget(id, name, startDate, endDateExclusive, salaryReference, currentAccountAmount,
                reserveAmount, BudgetStage.CREATED, WeekBoundaryMode.GROUP_SHORT_EDGES, createdAt);
    }

    public Budget beginPlanning() {
        if (stage == BudgetStage.TRACKING) {
            throw new IllegalStateException("O orçamento já está consolidado e em acompanhamento.");
        }
        return stage == BudgetStage.PLANNING ? this : withStage(BudgetStage.PLANNING);
    }

    public Budget consolidate() {
        if (stage != BudgetStage.PLANNING) {
            throw new IllegalStateException("Abra o planejamento antes de consolidar o orçamento.");
        }
        return withStage(BudgetStage.TRACKING);
    }

    public void requirePlanEditable() {
        if (stage == BudgetStage.TRACKING) {
            throw new IllegalStateException("A distribuição consolidada não pode ser alterada.");
        }
    }

    public Budget withWeekBoundaryMode(WeekBoundaryMode mode) {
        requirePlanEditable();
        return new Budget(id, name, startDate, endDateExclusive, salaryReference, currentAccountAmount,
                reserveAmount, stage, mode, createdAt);
    }

    public Budget withSplit(BigDecimal accountAmount, BigDecimal reserveAmount) {
        requirePlanEditable();
        return new Budget(id, name, startDate, endDateExclusive, salaryReference, accountAmount,
                reserveAmount, stage, weekBoundaryMode, createdAt);
    }

    public Budget withReserve(BigDecimal amount) {
        return withSplit(currentAccountAmount, amount);
    }

    private Budget withStage(BudgetStage next) {
        return new Budget(id, name, startDate, endDateExclusive, salaryReference, currentAccountAmount,
                reserveAmount, next, weekBoundaryMode, createdAt);
    }
}
