package br.com.narvane.application.port.input;

import java.util.UUID;

public interface ChangeBudgetStageInputPort {
    void beginPlanning(UUID budgetId);
    void consolidate(UUID budgetId);
}
