package br.com.narvane.application.port.output;

import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.BudgetWeek;

public interface BudgetWeekStore {
    void replaceForBudget(UUID budgetId, List<BudgetWeek> weeks);
    List<BudgetWeek> findByBudgetId(UUID budgetId);
}
