package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import br.com.narvane.domain.budget.CurrentAccountAllocation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "current_account_allocation")
@IdClass(CurrentAccountAllocationKey.class)
public class CurrentAccountAllocationJpaEntity {
    @Id @Column(name = "budget_id") private UUID budgetId;
    @Id @Column(name = "week_id") private UUID weekId;
    @Column(nullable = false) private int weight;
    @Column(name = "planned_amount", nullable = false, precision = 14, scale = 2) private BigDecimal plannedAmount;
    protected CurrentAccountAllocationJpaEntity() { }
    public static CurrentAccountAllocationJpaEntity from(CurrentAccountAllocation allocation) {
        var entity = new CurrentAccountAllocationJpaEntity();
        entity.budgetId = allocation.budgetId(); entity.weekId = allocation.weekId();
        entity.weight = allocation.weight(); entity.plannedAmount = allocation.plannedAmount();
        return entity;
    }
    public CurrentAccountAllocation toDomain() {
        return new CurrentAccountAllocation(budgetId, weekId, weight, plannedAmount);
    }
}
