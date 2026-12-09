package br.com.narvane.application.port.output;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BudgetMonitoringOutputPort {
    void present(MonitoringView view);
    void presentFailure(UUID budgetId, String message);
    record MonitoringView(UUID budgetId, String budgetName, LocalDate startDate, LocalDate endDateExclusive,
                          LocalDate asOfDate, BigDecimal salaryReference, BigDecimal reserveAmount,
                          BigDecimal savingsBalance, BigDecimal currentBalance,
                          LocalDate lastBalanceUpdateDate, List<BalanceUpdateItem> balanceUpdates,
                          List<WeekMonitoring> weeks, List<ExpenseItem> expenses) { }
    record WeekMonitoring(int position, LocalDate startDate, LocalDate endDateExclusive, int remainingDays,
                          BigDecimal planned, BigDecimal spent, BigDecimal available, BigDecimal dailySuggestion,
                          BigDecimal recognizedFreeSpending, List<DailyPoint> dailyPoints, BigDecimal trend,
                          List<CategoryLine> savings, List<CategoryLine> currentAccount) { }
    record CategoryLine(UUID id, String name, BigDecimal planned, BigDecimal spent, BigDecimal available,
                        BigDecimal dailySuggestion) { }
    record ExpenseItem(UUID id, UUID categoryId, String categoryName, LocalDate spentOn, BigDecimal amount,
                       String description) { }
    record BalanceUpdateItem(UUID id, LocalDate effectiveOn, BigDecimal balance,
                             BigDecimal recognizedSpending) { }
    record DailyPoint(LocalDate date, BigDecimal planned, BigDecimal spent, BigDecimal trend) { }
}
