package br.com.narvane.adapters.output.persistence;

import java.time.LocalDate;
import java.util.UUID;

import br.com.narvane.domain.budget.BudgetWeek;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "budget_week")
public class BudgetWeekJpaEntity {
    @Id private UUID id;
    @Column(name = "budget_id", nullable = false) private UUID budgetId;
    @Column(nullable = false) private int position;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date_exclusive", nullable = false) private LocalDate endDateExclusive;
    protected BudgetWeekJpaEntity() { }
    public static BudgetWeekJpaEntity from(BudgetWeek week) {
        var entity = new BudgetWeekJpaEntity(); entity.id = week.id(); entity.budgetId = week.budgetId();
        entity.position = week.position(); entity.startDate = week.startDate(); entity.endDateExclusive = week.endDateExclusive();
        return entity;
    }
    public BudgetWeek toDomain() { return new BudgetWeek(id, budgetId, position, startDate, endDateExclusive); }
}
