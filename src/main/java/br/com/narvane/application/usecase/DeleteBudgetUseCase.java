package br.com.narvane.application.usecase;

import java.util.UUID;

import br.com.narvane.application.port.input.DeleteBudgetInputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.DeleteBudgetOutputPort;

public class DeleteBudgetUseCase implements DeleteBudgetInputPort {
    private static final String NOT_FOUND = "Orçamento não encontrado.";
    private final BudgetStore store;
    private final DeleteBudgetOutputPort output;

    public DeleteBudgetUseCase(BudgetStore store, DeleteBudgetOutputPort output) {
        this.store = store;
        this.output = output;
    }

    @Override
    public void delete(UUID budgetId) {
        store.findById(budgetId).ifPresentOrElse(budget -> {
                    store.delete(budgetId);
                    output.presentDeleted(budgetId);
                },
                () -> output.presentFailure(NOT_FOUND));
    }
}
