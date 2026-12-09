package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;

import br.com.narvane.application.port.input.BudgetMonitoringInputPort;
import br.com.narvane.application.port.output.AccountBalanceStore;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.BalanceUpdateItem;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.CategoryLine;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.DailyPoint;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.ExpenseItem;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.MonitoringView;
import br.com.narvane.application.port.output.BudgetMonitoringOutputPort.WeekMonitoring;
import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.application.port.output.ExpenseStore;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.domain.budget.AccountBalanceUpdate;
import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.Budget;
import br.com.narvane.domain.budget.BudgetCategory;
import br.com.narvane.domain.budget.BudgetStage;
import br.com.narvane.domain.budget.BudgetWeek;
import br.com.narvane.domain.budget.Expense;
import br.com.narvane.domain.budget.WeeklyAllocation;

public class BudgetMonitoringUseCase implements BudgetMonitoringInputPort {
    private final BudgetStore budgets;
    private final BudgetCategoryStore categories;
    private final BudgetWeekStore weeks;
    private final WeeklyAllocationStore allocations;
    private final ExpenseStore expenses;
    private final AccountBalanceStore balances;
    private final BudgetMonitoringOutputPort output;

    public BudgetMonitoringUseCase(BudgetStore budgets, BudgetCategoryStore categories, BudgetWeekStore weeks,
                                   WeeklyAllocationStore allocations, ExpenseStore expenses,
                                   AccountBalanceStore balances, BudgetMonitoringOutputPort output) {
        this.budgets = budgets;
        this.categories = categories;
        this.weeks = weeks;
        this.allocations = allocations;
        this.expenses = expenses;
        this.balances = balances;
        this.output = output;
    }

    @Override
    public void open(UUID budgetId, LocalDate asOfDate) {
        try {
            Budget budget = budgets.findById(budgetId)
                    .orElseThrow(() -> new IllegalArgumentException("Orçamento não encontrado."));
            if (budget.stage() != BudgetStage.TRACKING) {
                throw new IllegalStateException("Consolide o orçamento para abrir o acompanhamento.");
            }
            List<BudgetWeek> budgetWeeks = weeks.findByBudgetId(budgetId);
            List<BudgetCategory> budgetCategories = categories.findByBudgetId(budgetId);
            List<Expense> budgetExpenses = expenses.findByBudgetId(budgetId);
            List<AccountBalanceUpdate> balanceUpdates = balances.findByBudgetId(budgetId);

            Map<UUID, List<WeeklyAllocation>> allocationsByCategory = new HashMap<>();
            for (BudgetCategory category : budgetCategories) {
                allocationsByCategory.put(category.id(), allocations.findByCategoryId(category.id()));
            }
            Map<UUID, String> categoryNames = new HashMap<>();
            for (BudgetCategory category : budgetCategories) {
                categoryNames.put(category.id(), category.name());
            }

            BigDecimal currentAccountPlanned = totalPlanned(budgetCategories, AccountType.CURRENT_ACCOUNT);
            BalanceComputation balance = computeBalances(currentAccountPlanned, balanceUpdates);
            Map<LocalDate, BigDecimal> savingsSpentByDay = expensesByDay(budgetExpenses);

            List<WeekMonitoring> weekViews = budgetWeeks.stream()
                    .sorted(Comparator.comparingInt(BudgetWeek::position))
                    .map(week -> monitorWeek(week, budgetCategories, allocationsByCategory, budgetExpenses,
                            savingsSpentByDay, balance.recognizedByDay(), asOfDate))
                    .toList();
            List<WeekMonitoring> trendedWeeks = withWeeklyTrend(weekViews, asOfDate);
            List<ExpenseItem> expenseViews = budgetExpenses.stream()
                    .map(expense -> new ExpenseItem(expense.id(), expense.categoryId(),
                            categoryNames.getOrDefault(expense.categoryId(), ""), expense.spentOn(),
                            expense.amount(), expense.description()))
                    .toList();
            output.present(new MonitoringView(budgetId, budget.name(), budget.startDate(),
                    budget.endDateExclusive(), asOfDate, budget.salaryReference(), budget.reserveAmount(),
                    savingsBalance(budgetCategories, budgetExpenses), balance.currentBalance(),
                    balance.lastUpdateDate(), balance.items(), trendedWeeks, expenseViews));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            output.presentFailure(budgetId, exception.getMessage());
        }
    }

    private WeekMonitoring monitorWeek(BudgetWeek week, List<BudgetCategory> budgetCategories,
                                       Map<UUID, List<WeeklyAllocation>> allocationsByCategory,
                                       List<Expense> budgetExpenses,
                                       Map<LocalDate, BigDecimal> savingsSpentByDay,
                                       Map<LocalDate, BigDecimal> recognizedByDay, LocalDate asOfDate) {
        int remainingDays = remainingDays(week, asOfDate);
        List<CategoryLine> savings = new ArrayList<>();
        List<CategoryLine> currentAccount = new ArrayList<>();
        for (BudgetCategory category : budgetCategories) {
            BigDecimal planned = allocationsByCategory.getOrDefault(category.id(), List.of()).stream()
                    .filter(allocation -> allocation.weekId().equals(week.id()))
                    .map(WeeklyAllocation::plannedAmount)
                    .findFirst().orElse(money(BigDecimal.ZERO));
            BigDecimal spent = category.accountType() == AccountType.SAVINGS
                    ? spentInWeek(category, budgetExpenses, week) : money(BigDecimal.ZERO);
            BigDecimal available = planned.subtract(spent).setScale(2, RoundingMode.HALF_UP);
            BigDecimal dailySuggestion = remainingDays == 0 ? money(BigDecimal.ZERO)
                    : available.divide(BigDecimal.valueOf(remainingDays), 2, RoundingMode.HALF_UP);
            CategoryLine line = new CategoryLine(category.id(), category.name(), planned, spent, available,
                    dailySuggestion);
            if (category.accountType() == AccountType.SAVINGS) {
                savings.add(line);
            } else {
                currentAccount.add(line);
            }
        }
        BigDecimal planned = total(savings, currentAccount, CategoryLine::planned);
        BigDecimal savingsSpent = total(savings, currentAccount, CategoryLine::spent);
        BigDecimal recognizedFreeSpending = recognizedInWeek(recognizedByDay, week);
        BigDecimal spent = money(savingsSpent.add(recognizedFreeSpending));
        BigDecimal available = money(planned.subtract(spent));
        BigDecimal dailySuggestion = remainingDays == 0 ? money(BigDecimal.ZERO)
                : available.divide(BigDecimal.valueOf(remainingDays), 2, RoundingMode.HALF_UP);
        List<DailyPoint> dailyPoints = dailyPoints(week, planned, savingsSpentByDay, recognizedByDay, asOfDate);
        return new WeekMonitoring(week.position(), week.startDate(), week.endDateExclusive(), remainingDays,
                planned, spent, available, dailySuggestion, recognizedFreeSpending, dailyPoints, null,
                List.copyOf(savings), List.copyOf(currentAccount));
    }

    private BigDecimal totalPlanned(List<BudgetCategory> budgetCategories, AccountType type) {
        return money(budgetCategories.stream()
                .filter(category -> category.accountType() == type)
                .map(BudgetCategory::plannedTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private BigDecimal savingsBalance(List<BudgetCategory> budgetCategories, List<Expense> budgetExpenses) {
        BigDecimal planned = totalPlanned(budgetCategories, AccountType.SAVINGS);
        BigDecimal spent = budgetExpenses.stream()
                .map(Expense::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return money(planned.subtract(spent));
    }

    private BalanceComputation computeBalances(BigDecimal currentAccountPlanned,
                                               List<AccountBalanceUpdate> updates) {
        List<AccountBalanceUpdate> sorted = updates.stream()
                .sorted(Comparator.comparing(AccountBalanceUpdate::effectiveOn)
                        .thenComparing(AccountBalanceUpdate::createdAt))
                .toList();
        Map<LocalDate, AccountBalanceUpdate> lastByDay = new LinkedHashMap<>();
        for (AccountBalanceUpdate update : sorted) {
            lastByDay.put(update.effectiveOn(), update);
        }
        Map<LocalDate, BigDecimal> recognizedByDay = new LinkedHashMap<>();
        BigDecimal previous = money(currentAccountPlanned);
        for (Map.Entry<LocalDate, AccountBalanceUpdate> entry : lastByDay.entrySet()) {
            recognizedByDay.put(entry.getKey(), money(previous.subtract(entry.getValue().balance())));
            previous = money(entry.getValue().balance());
        }
        Map<LocalDate, UUID> lastIdByDay = new LinkedHashMap<>();
        for (Map.Entry<LocalDate, AccountBalanceUpdate> entry : lastByDay.entrySet()) {
            lastIdByDay.put(entry.getKey(), entry.getValue().id());
        }
        List<BalanceUpdateItem> items = sorted.stream().map(update -> {
            boolean lastOfDay = lastIdByDay.get(update.effectiveOn()).equals(update.id());
            BigDecimal recognized = lastOfDay
                    ? recognizedByDay.getOrDefault(update.effectiveOn(), money(BigDecimal.ZERO))
                    : money(BigDecimal.ZERO);
            return new BalanceUpdateItem(update.id(), update.effectiveOn(), update.balance(), recognized);
        }).toList();
        LocalDate lastUpdateDate = lastByDay.isEmpty() ? null
                : lastByDay.keySet().stream().reduce((first, second) -> second).orElse(null);
        BigDecimal currentBalance = lastByDay.isEmpty() ? money(currentAccountPlanned) : money(previous);
        return new BalanceComputation(currentBalance, lastUpdateDate, recognizedByDay, items);
    }

    private BigDecimal recognizedInWeek(Map<LocalDate, BigDecimal> recognizedByDay, BudgetWeek week) {
        return money(recognizedByDay.entrySet().stream()
                .filter(entry -> !entry.getKey().isBefore(week.startDate())
                        && entry.getKey().isBefore(week.endDateExclusive()))
                .map(Map.Entry::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private Map<LocalDate, BigDecimal> expensesByDay(List<Expense> budgetExpenses) {
        Map<LocalDate, BigDecimal> byDay = new HashMap<>();
        for (Expense expense : budgetExpenses) {
            byDay.merge(expense.spentOn(), expense.amount(), BigDecimal::add);
        }
        byDay.replaceAll((date, value) -> money(value));
        return byDay;
    }

    private List<DailyPoint> dailyPoints(BudgetWeek week, BigDecimal weeklyPlanned,
                                         Map<LocalDate, BigDecimal> savingsSpentByDay,
                                         Map<LocalDate, BigDecimal> recognizedByDay,
                                         LocalDate asOfDate) {
        long days = ChronoUnit.DAYS.between(week.startDate(), week.endDateExclusive());
        BigDecimal dailyPlanned = days == 0 ? money(BigDecimal.ZERO)
                : weeklyPlanned.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
        BigDecimal remainingPlanned = money(weeklyPlanned);
        List<DailyPoint> base = new ArrayList<>();
        List<BigDecimal> elapsedSpent = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = week.startDate().plusDays(i);
            BigDecimal plannedForDay = i == days - 1 ? remainingPlanned : dailyPlanned;
            remainingPlanned = money(remainingPlanned.subtract(plannedForDay));
            if (date.isAfter(asOfDate)) {
                base.add(new DailyPoint(date, plannedForDay, null, null));
                continue;
            }
            BigDecimal savings = savingsSpentByDay.getOrDefault(date, money(BigDecimal.ZERO));
            BigDecimal recognized = recognizedByDay.getOrDefault(date, money(BigDecimal.ZERO));
            BigDecimal spent = money(savings.add(recognized));
            elapsedSpent.add(spent);
            base.add(new DailyPoint(date, plannedForDay, spent, null));
        }
        List<BigDecimal> trendValues = TrendCalculator.line(elapsedSpent);
        List<DailyPoint> result = new ArrayList<>(base.size());
        int trendIndex = 0;
        for (DailyPoint point : base) {
            if (point.spent() == null) {
                result.add(point);
                continue;
            }
            BigDecimal trend = trendValues == null ? null : trendValues.get(trendIndex++);
            result.add(new DailyPoint(point.date(), point.planned(), point.spent(), trend));
        }
        return List.copyOf(result);
    }

    private List<WeekMonitoring> withWeeklyTrend(List<WeekMonitoring> weekViews, LocalDate asOfDate) {
        List<BigDecimal> elapsedSpent = weekViews.stream()
                .filter(week -> !week.startDate().isAfter(asOfDate))
                .map(WeekMonitoring::spent)
                .toList();
        List<BigDecimal> trends = TrendCalculator.line(elapsedSpent);
        List<WeekMonitoring> result = new ArrayList<>(weekViews.size());
        int trendIndex = 0;
        for (WeekMonitoring week : weekViews) {
            BigDecimal trend = null;
            if (!week.startDate().isAfter(asOfDate) && trends != null) {
                trend = trends.get(trendIndex++);
            }
            result.add(new WeekMonitoring(week.position(), week.startDate(), week.endDateExclusive(),
                    week.remainingDays(), week.planned(), week.spent(), week.available(),
                    week.dailySuggestion(), week.recognizedFreeSpending(), week.dailyPoints(), trend,
                    week.savings(), week.currentAccount()));
        }
        return List.copyOf(result);
    }

    private BigDecimal spentInWeek(BudgetCategory category, List<Expense> budgetExpenses, BudgetWeek week) {
        return budgetExpenses.stream()
                .filter(expense -> expense.categoryId().equals(category.id()))
                .filter(expense -> !expense.spentOn().isBefore(week.startDate())
                        && expense.spentOn().isBefore(week.endDateExclusive()))
                .map(Expense::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private int remainingDays(BudgetWeek week, LocalDate asOfDate) {
        LocalDate remainingStart = asOfDate.isAfter(week.startDate()) ? asOfDate : week.startDate();
        return remainingStart.isBefore(week.endDateExclusive())
                ? Math.toIntExact(ChronoUnit.DAYS.between(remainingStart, week.endDateExclusive())) : 0;
    }

    private BigDecimal total(List<CategoryLine> savings, List<CategoryLine> currentAccount,
                             Function<CategoryLine, BigDecimal> value) {
        return Stream.concat(savings.stream(), currentAccount.stream())
                .map(value)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private record BalanceComputation(BigDecimal currentBalance, LocalDate lastUpdateDate,
                                      Map<LocalDate, BigDecimal> recognizedByDay,
                                      List<BalanceUpdateItem> items) { }
}
