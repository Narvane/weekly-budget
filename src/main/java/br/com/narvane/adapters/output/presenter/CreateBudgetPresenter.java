package br.com.narvane.adapters.output.presenter;

import java.util.UUID;

import br.com.narvane.application.port.output.CreateBudgetOutputPort;

public class CreateBudgetPresenter implements CreateBudgetOutputPort {
    private CreateBudgetViewState state = new CreateBudgetViewState(null, "", "");

    @Override
    public void presentCreated(UUID budgetId, String name) {
        state = new CreateBudgetViewState(budgetId, name, "Orçamento salvo.");
    }

    @Override
    public void presentFailure(String message) {
        state = new CreateBudgetViewState(null, "", message);
    }

    public CreateBudgetViewState state() {
        return state;
    }

    public record CreateBudgetViewState(UUID budgetId, String name, String message) { }
}
