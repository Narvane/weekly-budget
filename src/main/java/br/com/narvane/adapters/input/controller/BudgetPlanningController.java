package br.com.narvane.adapters.input.controller;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.application.port.input.BudgetPlanningInputPort;
import br.com.narvane.domain.budget.WeekBoundaryMode;

public class BudgetPlanningController implements BudgetPlanningInputPort {
    private final BudgetPlanningInputPort input;
    public BudgetPlanningController(BudgetPlanningInputPort input) { this.input = input; }
    @Override public void open(UUID budgetId) { input.open(budgetId); }
    @Override public void updateCategory(UUID budgetId, UUID categoryId, String name, BigDecimal total) {
        input.updateCategory(budgetId, categoryId, name, total);
    }
    @Override public void adjustWeekWeight(UUID budgetId, UUID categoryId, UUID weekId, int delta) {
        input.adjustWeekWeight(budgetId, categoryId, weekId, delta);
    }
    @Override public void adjustCurrentAccountWeekWeight(UUID budgetId, UUID weekId, int delta) {
        input.adjustCurrentAccountWeekWeight(budgetId, weekId, delta);
    }
    @Override public void changeWeekBoundaryMode(UUID budgetId, WeekBoundaryMode mode) {
        input.changeWeekBoundaryMode(budgetId, mode);
    }
    @Override public void updateReserve(UUID budgetId, BigDecimal reserveAmount) {
        input.updateReserve(budgetId, reserveAmount);
    }
    @Override public void updateSplit(UUID budgetId, BigDecimal currentAccountAmount, BigDecimal reserveAmount) {
        input.updateSplit(budgetId, currentAccountAmount, reserveAmount);
    }
    @Override public void savePlanning(UUID budgetId, PlanningUpdate update) {
        input.savePlanning(budgetId, update);
    }
    @Override public void removeCategory(UUID budgetId, UUID categoryId) {
        input.removeCategory(budgetId, categoryId);
    }
}
