package br.com.narvane.adapters.output.presenter;

import java.util.UUID;
import br.com.narvane.application.port.output.ExpenseOutputPort;

public class ExpensePresenter implements ExpenseOutputPort {
    private State state = new State(null, null, "", false);
    @Override public void present(UUID budgetId, UUID expenseId, String message) { state = new State(budgetId, expenseId, message, false); }
    @Override public void presentFailure(UUID budgetId, String message) { state = new State(budgetId, null, message, true); }
    public State state() { return state; }
    public record State(UUID budgetId, UUID expenseId, String message, boolean error) { }
}
