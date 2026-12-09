package br.com.narvane.adapters.input.controller;

import java.util.UUID;
import br.com.narvane.application.port.input.OpenBudgetInputPort;

public class OpenBudgetController {
    private final OpenBudgetInputPort input;
    public OpenBudgetController(OpenBudgetInputPort input) { this.input = input; }
    public void open(UUID budgetId) { input.open(budgetId); }
}
