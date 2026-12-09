package br.com.narvane.application.port.output;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ListBudgetsOutputPort {
    void present(List<BudgetListItem> budgets);
    record BudgetListItem(UUID id, String name, LocalDate startDate, LocalDate endDateExclusive,
                          String stage, String salaryReference) { }
}
