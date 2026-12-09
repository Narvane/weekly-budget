package br.com.narvane.application.port.output;

import java.util.UUID;

public interface CreateBudgetOutputPort {
    void presentCreated(UUID budgetId, String name);
    void presentFailure(String message);
}
