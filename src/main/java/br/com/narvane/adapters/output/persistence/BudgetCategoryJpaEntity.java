package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.BudgetCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "budget_category")
public class BudgetCategoryJpaEntity {
    @Id private UUID id;
    @Column(name = "budget_id", nullable = false) private UUID budgetId;
    @Column(nullable = false, length = 120) private String name;
    @Enumerated(EnumType.STRING) @Column(name = "account_type", nullable = false, length = 24) private AccountType accountType;
    @Column(name = "planned_total", nullable = false, precision = 14, scale = 2) private BigDecimal plannedTotal;
    protected BudgetCategoryJpaEntity() { }
    public static BudgetCategoryJpaEntity from(BudgetCategory category) {
        var entity = new BudgetCategoryJpaEntity();
        entity.id = category.id(); entity.budgetId = category.budgetId(); entity.name = category.name();
        entity.accountType = category.accountType(); entity.plannedTotal = category.plannedTotal();
        return entity;
    }
    public BudgetCategory toDomain() { return new BudgetCategory(id, budgetId, name, accountType, plannedTotal); }
}
