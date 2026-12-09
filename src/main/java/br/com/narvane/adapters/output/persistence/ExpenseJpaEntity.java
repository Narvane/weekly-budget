package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.com.narvane.domain.budget.Expense;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "expense")
public class ExpenseJpaEntity {
    @Id private UUID id;
    @Column(name = "budget_id", nullable = false) private UUID budgetId;
    @Column(name = "category_id", nullable = false) private UUID categoryId;
    @Column(name = "spent_on", nullable = false) private LocalDate spentOn;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 240) private String description;
    protected ExpenseJpaEntity() { }
    public static ExpenseJpaEntity from(Expense expense) {
        var entity = new ExpenseJpaEntity(); entity.id = expense.id(); entity.budgetId = expense.budgetId();
        entity.categoryId = expense.categoryId(); entity.spentOn = expense.spentOn(); entity.amount = expense.amount();
        entity.description = expense.description(); return entity;
    }
    public Expense toDomain() { return new Expense(id, budgetId, categoryId, spentOn, amount, description); }
}
