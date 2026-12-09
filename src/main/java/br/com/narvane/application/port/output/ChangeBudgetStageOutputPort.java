package br.com.narvane.application.port.output;

import java.util.UUID;

public interface ChangeBudgetStageOutputPort {
    void present(UUID budgetId, String stage, String message);
    void presentFailure(UUID budgetId, String message);
}
