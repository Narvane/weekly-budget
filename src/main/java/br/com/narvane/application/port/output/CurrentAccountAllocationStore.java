package br.com.narvane.application.port.output;

import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.CurrentAccountAllocation;

public interface CurrentAccountAllocationStore {
    void replaceForBudget(UUID budgetId, List<CurrentAccountAllocation> allocations);
    List<CurrentAccountAllocation> findByBudgetId(UUID budgetId);
}
