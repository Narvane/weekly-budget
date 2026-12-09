package br.com.narvane.domain.budget;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BudgetWeekCalculator {
    private BudgetWeekCalculator() { }

    public static List<BudgetWeek> calculate(UUID budgetId, LocalDate start, LocalDate endExclusive,
                                             WeekBoundaryMode mode) {
        if (start == null || endExclusive == null || !start.isBefore(endExclusive)) {
            throw new IllegalArgumentException("O período do orçamento deve conter pelo menos um dia.");
        }
        List<Range> ranges = new ArrayList<>();
        LocalDate cursor = start;
        while (cursor.isBefore(endExclusive)) {
            LocalDate nextMonday = cursor.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
            LocalDate chunkEnd = nextMonday.isBefore(endExclusive) ? nextMonday : endExclusive;
            ranges.add(new Range(cursor, chunkEnd));
            cursor = chunkEnd;
        }

        if (mode == WeekBoundaryMode.GROUP_SHORT_EDGES && ranges.size() > 1) {
            if (ranges.getFirst().days() < 7) {
                Range first = ranges.removeFirst();
                Range next = ranges.removeFirst();
                ranges.addFirst(new Range(first.start(), next.endExclusive()));
            }
            if (ranges.size() > 1 && ranges.getLast().days() < 7) {
                Range last = ranges.removeLast();
                Range previous = ranges.removeLast();
                ranges.addLast(new Range(previous.start(), last.endExclusive()));
            }
        }

        List<BudgetWeek> weeks = new ArrayList<>(ranges.size());
        for (int i = 0; i < ranges.size(); i++) {
            Range range = ranges.get(i);
            weeks.add(new BudgetWeek(UUID.randomUUID(), budgetId, i, range.start(), range.endExclusive()));
        }
        return List.copyOf(weeks);
    }

    private record Range(LocalDate start, LocalDate endExclusive) {
        long days() { return java.time.temporal.ChronoUnit.DAYS.between(start, endExclusive); }
    }
}
