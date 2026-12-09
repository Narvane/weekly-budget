package br.com.narvane.adapters.input.controller;

import java.util.UUID;

import br.com.narvane.application.port.input.DeleteBudgetInputPort;

public class DeleteBudgetController {
    private final DeleteBudgetInputPort input;

    public DeleteBudgetController(DeleteBudgetInputPort input) {
        this.input = input;
    }

    public void delete(UUID budgetId) {
        input.delete(budgetId);
    }
}
