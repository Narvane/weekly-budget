package br.com.narvane.application.port.output;

import java.util.UUID;

public interface BalanceUpdateOutputPort {
    void present(UUID budgetId, UUID updateId, String message);
    void presentFailure(UUID budgetId, String message);
}
