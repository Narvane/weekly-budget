package br.com.narvane.application.port.output;

import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.BudgetCategory;

public interface BudgetCategoryStore {
    List<BudgetCategory> findByBudgetId(UUID budgetId);
    void replaceForBudget(UUID budgetId, List<BudgetCategory> categories);
    void save(BudgetCategory category);
    void delete(UUID id);
}
