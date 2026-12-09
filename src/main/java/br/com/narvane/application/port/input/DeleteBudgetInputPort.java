package br.com.narvane.application.port.input;

import java.util.UUID;

public interface DeleteBudgetInputPort {
    void delete(UUID budgetId);
}
