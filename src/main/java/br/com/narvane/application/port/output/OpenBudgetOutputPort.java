package br.com.narvane.application.port.output;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface OpenBudgetOutputPort {
    void present(BudgetDetails budget);
    void presentNotFound(UUID budgetId);
    record BudgetDetails(UUID id, String name, LocalDate startDate, LocalDate endDateExclusive,
                         BigDecimal salaryReference, String stage) { }
}
