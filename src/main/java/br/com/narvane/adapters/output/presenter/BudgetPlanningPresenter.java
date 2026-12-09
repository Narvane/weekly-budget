package br.com.narvane.adapters.output.presenter;

import java.util.UUID;
import br.com.narvane.application.port.output.BudgetPlanningOutputPort;

public class BudgetPlanningPresenter implements BudgetPlanningOutputPort {
    private PlanningView state;
    private String errorMessage;
    @Override public void present(PlanningView view) { state = view; errorMessage = null; }
    @Override public void presentFailure(UUID budgetId, String message) { state = null; errorMessage = message; }
    public PlanningView state() { return state; }
    public String errorMessage() { return errorMessage; }
}
