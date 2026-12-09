package br.com.narvane.application.usecase;

import java.util.UUID;
import br.com.narvane.application.port.input.ChangeBudgetStageInputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.ChangeBudgetStageOutputPort;
import br.com.narvane.domain.budget.Budget;

public class ChangeBudgetStageUseCase implements ChangeBudgetStageInputPort {
    private final BudgetStore store;
    private final ChangeBudgetStageOutputPort output;
    public ChangeBudgetStageUseCase(BudgetStore store, ChangeBudgetStageOutputPort output) {
        this.store = store; this.output = output;
    }
    @Override public void beginPlanning(UUID budgetId) { transition(budgetId, Budget::beginPlanning, "Planejamento aberto."); }
    @Override public void consolidate(UUID budgetId) { transition(budgetId, Budget::consolidate, "Distribuição consolidada."); }
    private void transition(UUID budgetId, java.util.function.UnaryOperator<Budget> action, String message) {
        try {
            Budget current = store.findById(budgetId).orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
            Budget changed = action.apply(current);
            store.save(changed);
            output.present(changed.id(), changed.stage().name(), message);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            output.presentFailure(budgetId, exception.getMessage());
        }
    }
}
