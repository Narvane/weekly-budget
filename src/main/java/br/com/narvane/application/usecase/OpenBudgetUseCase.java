package br.com.narvane.application.usecase;

import java.util.UUID;
import br.com.narvane.application.port.input.OpenBudgetInputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.OpenBudgetOutputPort;

public class OpenBudgetUseCase implements OpenBudgetInputPort {
    private final BudgetStore store;
    private final OpenBudgetOutputPort output;
    public OpenBudgetUseCase(BudgetStore store, OpenBudgetOutputPort output) { this.store = store; this.output = output; }
    @Override public void open(UUID budgetId) {
        store.findById(budgetId).ifPresentOrElse(b -> output.present(new OpenBudgetOutputPort.BudgetDetails(
                b.id(), b.name(), b.startDate(), b.endDateExclusive(), b.salaryReference(), b.stage().name())),
                () -> output.presentNotFound(budgetId));
    }
}
