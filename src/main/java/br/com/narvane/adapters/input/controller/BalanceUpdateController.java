package br.com.narvane.adapters.input.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.com.narvane.application.port.input.BalanceUpdateInputPort;

public class BalanceUpdateController implements BalanceUpdateInputPort {
    private final BalanceUpdateInputPort input;

    public BalanceUpdateController(BalanceUpdateInputPort input) {
        this.input = input;
    }

    @Override
    public void update(UUID budgetId, UUID updateId, LocalDate effectiveOn, BigDecimal balance) {
        input.update(budgetId, updateId, effectiveOn, balance);
    }

    @Override
    public void delete(UUID budgetId, UUID updateId) {
        input.delete(budgetId, updateId);
    }
}
