package br.com.narvane.adapters.output.presenter;

import java.util.UUID;

import br.com.narvane.application.port.output.DeleteBudgetOutputPort;

public class DeleteBudgetPresenter implements DeleteBudgetOutputPort {
    private DeleteBudgetViewState state = new DeleteBudgetViewState(null, "");

    @Override
    public void presentDeleted(UUID budgetId) {
        state = new DeleteBudgetViewState(budgetId, "Orçamento excluído.");
    }

    @Override
    public void presentFailure(String message) {
        state = new DeleteBudgetViewState(null, message);
    }

    public DeleteBudgetViewState state() {
        return state;
    }

    public record DeleteBudgetViewState(UUID budgetId, String message) { }
}
