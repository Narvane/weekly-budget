package br.com.narvane.application.usecase;

import java.time.Clock;
import java.util.UUID;

import br.com.narvane.application.port.input.CreateBudgetInputPort;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.CreateBudgetOutputPort;
import br.com.narvane.domain.budget.Budget;

public class CreateBudgetUseCase implements CreateBudgetInputPort {
    private final BudgetStore budgetStore;
    private final CreateBudgetOutputPort output;
    private final Clock clock;

    public CreateBudgetUseCase(BudgetStore budgetStore, CreateBudgetOutputPort output, Clock clock) {
        this.budgetStore = budgetStore;
        this.output = output;
        this.clock = clock;
    }

    @Override
    public void create(CreateBudgetCommand command) {
        try {
            Budget budget = Budget.create(UUID.randomUUID(), command.name(), command.startDate(),
                    command.endDateExclusive(), command.salaryReference(), command.currentAccountAmount(),
                    command.reserveAmount(), clock.instant());
            budgetStore.save(budget);
            output.presentCreated(budget.id(), budget.name());
        } catch (IllegalArgumentException exception) {
            output.presentFailure(exception.getMessage());
        }
    }
}
