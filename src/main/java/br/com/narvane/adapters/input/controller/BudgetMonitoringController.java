package br.com.narvane.adapters.input.controller;

import java.time.LocalDate;
import java.util.UUID;
import br.com.narvane.application.port.input.BudgetMonitoringInputPort;

public class BudgetMonitoringController implements BudgetMonitoringInputPort {
    private final BudgetMonitoringInputPort input;
    public BudgetMonitoringController(BudgetMonitoringInputPort input) { this.input = input; }
    @Override public void open(UUID budgetId, LocalDate asOfDate) { input.open(budgetId, asOfDate); }
}
