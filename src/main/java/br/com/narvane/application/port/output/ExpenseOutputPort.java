package br.com.narvane.application.port.output;

import java.util.UUID;

public interface ExpenseOutputPort {
    void present(UUID budgetId, UUID expenseId, String message);
    void presentFailure(UUID budgetId, String message);
}
