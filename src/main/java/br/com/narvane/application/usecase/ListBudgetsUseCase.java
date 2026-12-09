package br.com.narvane.application.usecase;

import br.com.narvane.application.port.input.ListBudgetsInputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.ListBudgetsOutputPort;

public class ListBudgetsUseCase implements ListBudgetsInputPort {
    private final BudgetStore store;
    private final ListBudgetsOutputPort output;
    public ListBudgetsUseCase(BudgetStore store, ListBudgetsOutputPort output) { this.store = store; this.output = output; }
    @Override public void list() {
        output.present(store.findAll().stream().map(b -> new ListBudgetsOutputPort.BudgetListItem(
                b.id(), b.name(), b.startDate(), b.endDateExclusive(), b.stage().name(), b.salaryReference().toPlainString())).toList());
    }
}
