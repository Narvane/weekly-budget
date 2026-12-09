package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.domain.budget.WeekBoundaryMode;

public interface BudgetPlanningInputPort {
    void open(UUID budgetId);
    void updateCategory(UUID budgetId, UUID categoryId, String name, BigDecimal total);
    void adjustWeekWeight(UUID budgetId, UUID categoryId, UUID weekId, int delta);
    void changeWeekBoundaryMode(UUID budgetId, WeekBoundaryMode mode);
    void updateReserve(UUID budgetId, BigDecimal reserveAmount);
    void updateSplit(UUID budgetId, BigDecimal currentAccountAmount, BigDecimal reserveAmount);
}
