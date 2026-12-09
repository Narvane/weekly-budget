package br.com.narvane.adapters.input.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.narvane.application.port.input.CreateBudgetInputPort;

public class CreateBudgetController {
    private final CreateBudgetInputPort input;

    public CreateBudgetController(CreateBudgetInputPort input) {
        this.input = input;
    }

    public void create(String name, LocalDate startDate, LocalDate endDateExclusive, BigDecimal salary,
                       BigDecimal currentAccountAmount, BigDecimal reserveAmount) {
        input.create(new CreateBudgetInputPort.CreateBudgetCommand(name, startDate, endDateExclusive, salary,
                currentAccountAmount, reserveAmount));
    }
}
