package br.com.narvane.adapters.output.presenter;

import java.util.UUID;
import br.com.narvane.application.port.output.OpenBudgetOutputPort;

public class OpenBudgetPresenter implements OpenBudgetOutputPort {
    private BudgetDetails state;
    private UUID missingId;
    @Override public void present(BudgetDetails budget) { state = budget; missingId = null; }
    @Override public void presentNotFound(UUID budgetId) { state = null; missingId = budgetId; }
    public BudgetDetails state() { return state; }
    public UUID missingId() { return missingId; }
}
