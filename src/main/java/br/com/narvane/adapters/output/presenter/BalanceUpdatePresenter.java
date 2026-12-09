package br.com.narvane.adapters.output.presenter;

import java.util.UUID;

import br.com.narvane.application.port.output.BalanceUpdateOutputPort;

public class BalanceUpdatePresenter implements BalanceUpdateOutputPort {
    private State state = new State(null, null, "", false);

    @Override
    public void present(UUID budgetId, UUID updateId, String message) {
        state = new State(budgetId, updateId, message, false);
    }

    @Override
    public void presentFailure(UUID budgetId, String message) {
        state = new State(budgetId, null, message, true);
    }

    public State state() {
        return state;
    }

    public record State(UUID budgetId, UUID updateId, String message, boolean error) { }
}
