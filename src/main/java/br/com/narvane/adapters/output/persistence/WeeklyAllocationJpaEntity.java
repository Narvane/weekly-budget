package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import br.com.narvane.domain.budget.WeeklyAllocation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "weekly_allocation")
@IdClass(WeeklyAllocationKey.class)
public class WeeklyAllocationJpaEntity {
    @Id @Column(name = "category_id") private UUID categoryId;
    @Id @Column(name = "week_id") private UUID weekId;
    @Column(nullable = false) private int weight;
    @Column(name = "planned_amount", nullable = false, precision = 14, scale = 2) private BigDecimal plannedAmount;
    protected WeeklyAllocationJpaEntity() { }
    public static WeeklyAllocationJpaEntity from(WeeklyAllocation allocation) {
        var entity = new WeeklyAllocationJpaEntity(); entity.categoryId = allocation.categoryId(); entity.weekId = allocation.weekId();
        entity.weight = allocation.weight(); entity.plannedAmount = allocation.plannedAmount(); return entity;
    }
    public WeeklyAllocation toDomain() { return new WeeklyAllocation(categoryId, weekId, weight, plannedAmount); }
}
