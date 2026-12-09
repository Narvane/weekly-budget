package br.com.narvane.application.port.output;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.WeekBoundaryMode;

public interface BudgetPlanningOutputPort {
    void present(PlanningView view);
    void presentFailure(UUID budgetId, String message);

    record PlanningView(UUID budgetId, String budgetName, LocalDate startDate, LocalDate endDateExclusive,
                        BigDecimal salaryReference, BigDecimal currentAccountAmount, BigDecimal reserveAmount,
                        WeekBoundaryMode weekBoundaryMode, List<CategoryPlan> categories) { }
    record CategoryPlan(UUID id, String name, AccountType accountType, BigDecimal plannedTotal,
                        List<WeekPlan> weeks) { }
    record WeekPlan(UUID id, int position, LocalDate startDate, LocalDate endDateExclusive,
                    int weight, BigDecimal plannedAmount) { }
}
