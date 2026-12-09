package br.com.narvane.adapters.output.presenter;

import java.util.UUID;
import br.com.narvane.application.port.output.ChangeBudgetStageOutputPort;

public class ChangeBudgetStagePresenter implements ChangeBudgetStageOutputPort {
    private State state = new State(null, "", "", false);
    @Override public void present(UUID budgetId, String stage, String message) {
        state = new State(budgetId, stage, message, false);
    }
    @Override public void presentFailure(UUID budgetId, String message) {
        state = new State(budgetId, "", message, true);
    }
    public State state() { return state; }
    public record State(UUID budgetId, String stage, String message, boolean error) { }
}
