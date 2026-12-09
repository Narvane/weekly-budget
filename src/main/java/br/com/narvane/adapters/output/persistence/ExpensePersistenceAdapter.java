package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.com.narvane.application.port.output.ExpenseStore;
import br.com.narvane.domain.budget.Expense;

@Component
public class ExpensePersistenceAdapter implements ExpenseStore {
    private final ExpenseJpaRepository repository;
    public ExpensePersistenceAdapter(ExpenseJpaRepository repository) { this.repository = repository; }
    @Override @Transactional(readOnly = true)
    public List<Expense> findByBudgetId(UUID budgetId) {
        return repository.findAllByBudgetIdOrderBySpentOn(budgetId).stream().map(ExpenseJpaEntity::toDomain).toList();
    }
    @Override @Transactional
    public void save(Expense expense) { repository.save(ExpenseJpaEntity.from(expense)); }
    @Override @Transactional
    public void delete(UUID id) { repository.deleteById(id); }
}
