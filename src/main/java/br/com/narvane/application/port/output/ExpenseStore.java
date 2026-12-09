package br.com.narvane.application.port.output;

import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.Expense;

public interface ExpenseStore {
    List<Expense> findByBudgetId(UUID budgetId);
    void save(Expense expense);
    void delete(UUID id);
}
