package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import br.com.narvane.domain.budget.WeekBoundaryMode;

public interface BudgetPlanningInputPort {
    void open(UUID budgetId);
    void updateCategory(UUID budgetId, UUID categoryId, String name, BigDecimal total);
    void adjustWeekWeight(UUID budgetId, UUID categoryId, UUID weekId, int delta);
    void adjustCurrentAccountWeekWeight(UUID budgetId, UUID weekId, int delta);
    void changeWeekBoundaryMode(UUID budgetId, WeekBoundaryMode mode);
    void updateReserve(UUID budgetId, BigDecimal reserveAmount);
    void updateSplit(UUID budgetId, BigDecimal currentAccountAmount, BigDecimal reserveAmount);
    void savePlanning(UUID budgetId, PlanningUpdate update);
    void removeCategory(UUID budgetId, UUID categoryId);

    record PlanningUpdate(BigDecimal currentAccountAmount, BigDecimal reserveAmount,
                          Map<UUID, Integer> currentAccountWeights, List<CategoryUpdate> categories) { }

    record CategoryUpdate(UUID id, String name, BigDecimal plannedTotal, Map<UUID, Integer> weekWeights) { }
}
