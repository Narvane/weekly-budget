package br.com.narvane.adapters.input.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import br.com.narvane.application.port.input.ExpenseInputPort;

public class ExpenseController implements ExpenseInputPort {
    private final ExpenseInputPort input;
    public ExpenseController(ExpenseInputPort input) { this.input = input; }
    @Override public void save(UUID budgetId, UUID expenseId, UUID categoryId, LocalDate spentOn, BigDecimal amount, String description) {
        input.save(budgetId, expenseId, categoryId, spentOn, amount, description);
    }
    @Override public void delete(UUID budgetId, UUID expenseId) { input.delete(budgetId, expenseId); }
}
