package br.com.narvane.adapters.input.controller;

import java.util.UUID;
import br.com.narvane.application.port.input.ChangeBudgetStageInputPort;

public class ChangeBudgetStageController implements ChangeBudgetStageInputPort {
    private final ChangeBudgetStageInputPort input;
    public ChangeBudgetStageController(ChangeBudgetStageInputPort input) { this.input = input; }
    @Override public void beginPlanning(UUID budgetId) { input.beginPlanning(budgetId); }
    @Override public void consolidate(UUID budgetId) { input.consolidate(budgetId); }
}
