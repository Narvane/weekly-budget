package br.com.narvane.application.port.output;

import java.util.UUID;

public interface DeleteBudgetOutputPort {
    void presentDeleted(UUID budgetId);
    void presentFailure(String message);
}
