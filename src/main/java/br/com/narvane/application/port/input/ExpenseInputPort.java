package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface ExpenseInputPort {
    void save(UUID budgetId, UUID expenseId, UUID categoryId, LocalDate spentOn, BigDecimal amount, String description);
    void delete(UUID budgetId, UUID expenseId);
}
