package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetStage;
import br.com.narvane.domain.budget.WeekBoundaryMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "budget")
public class BudgetJpaEntity {
    @Id
    private UUID id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date_exclusive", nullable = false)
    private LocalDate endDateExclusive;
    @Column(name = "salary_reference", nullable = false, precision = 14, scale = 2)
    private BigDecimal salaryReference;
    @Column(name = "current_account_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal currentAccountAmount;
    @Column(name = "reserve_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal reserveAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private BudgetStage stage;
    @Enumerated(EnumType.STRING)
    @Column(name = "week_boundary_mode", nullable = false, length = 24)
    private WeekBoundaryMode weekBoundaryMode;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected BudgetJpaEntity() { }

    public static BudgetJpaEntity from(Budget budget) {
        BudgetJpaEntity entity = new BudgetJpaEntity();
        entity.id = budget.id();
        entity.name = budget.name();
        entity.startDate = budget.startDate();
        entity.endDateExclusive = budget.endDateExclusive();
        entity.salaryReference = budget.salaryReference();
        entity.currentAccountAmount = budget.currentAccountAmount();
        entity.reserveAmount = budget.reserveAmount();
        entity.stage = budget.stage();
        entity.weekBoundaryMode = budget.weekBoundaryMode();
        entity.createdAt = budget.createdAt();
        return entity;
    }

    public Budget toDomain() {
        return new Budget(id, name, startDate, endDateExclusive, salaryReference, currentAccountAmount,
                reserveAmount, stage, weekBoundaryMode, createdAt);
    }
}
