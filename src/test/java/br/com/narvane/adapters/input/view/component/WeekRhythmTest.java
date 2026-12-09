package br.com.narvane.adapters.input.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class WeekRhythmTest {
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private static WeekRhythm.WeekSample sample(String amount, int days) {
        return new WeekRhythm.WeekSample(new BigDecimal(amount), days, 100);
    }

    private static WeekRhythm.WeekSample sample(String amount, int days, int weight) {
        return new WeekRhythm.WeekSample(new BigDecimal(amount), days, weight);
    }

    @Test
    void classifiesEveryBoundary() {
        assertEquals(WeekRhythm.Level.VERY_TIGHT, WeekRhythm.classify(sample("79.99", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.TIGHT, WeekRhythm.classify(sample("80.00", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.TIGHT, WeekRhythm.classify(sample("89.99", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.BALANCED, WeekRhythm.classify(sample("90.00", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.BALANCED, WeekRhythm.classify(sample("110.00", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.COMFORTABLE, WeekRhythm.classify(sample("110.01", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.COMFORTABLE, WeekRhythm.classify(sample("120.00", 1), HUNDRED));
        assertEquals(WeekRhythm.Level.VERY_COMFORTABLE, WeekRhythm.classify(sample("120.01", 1), HUNDRED));
    }

    @Test
    void zeroTotalAndZeroDaysAreNeutral() {
        assertEquals(WeekRhythm.Level.NONE, WeekRhythm.classify(sample("0", 7), BigDecimal.ZERO));
        assertEquals(WeekRhythm.Level.NONE, WeekRhythm.classify(sample("100", 0), HUNDRED));
        assertEquals(WeekRhythm.Level.NONE, WeekRhythm.classify(sample("100", 7), null));
    }

    @Test
    void equalWeeksAreBalanced() {
        var weeks = List.of(sample("700.00", 7), sample("700.00", 7), sample("700.00", 7));
        var average = WeekRhythm.averageDaily(weeks);
        weeks.forEach(week -> assertEquals(WeekRhythm.Level.BALANCED, WeekRhythm.classify(week, average)));
    }

    @Test
    void zeroWeekInNonZeroCategoryIsVeryTight() {
        var weeks = List.of(sample("0", 7), sample("700.00", 7));
        var average = WeekRhythm.averageDaily(weeks);
        assertEquals(WeekRhythm.Level.VERY_TIGHT, WeekRhythm.classify(weeks.get(0), average));
    }

    @Test
    void hundredPercentCanBeComfortableWhenOthersAreLower() {
        // Categoria de R$ 600,00 em 28 dias, pesos 100/60/140/60.
        var weeks = List.of(
                sample("166.67", 7, 100),
                sample("100.00", 7, 60),
                sample("233.33", 7, 140),
                sample("100.00", 7, 60));
        var average = WeekRhythm.averageDaily(weeks);
        assertEquals(WeekRhythm.Level.COMFORTABLE, WeekRhythm.classify(weeks.get(0), average));
        assertEquals(WeekRhythm.Level.VERY_TIGHT, WeekRhythm.classify(weeks.get(1), average));
        assertEquals(WeekRhythm.Level.VERY_COMFORTABLE, WeekRhythm.classify(weeks.get(2), average));
        assertEquals(WeekRhythm.Level.VERY_TIGHT, WeekRhythm.classify(weeks.get(3), average));
    }

    @Test
    void aggregateUsesAllCategories() {
        var weeks = List.of(sample("100.00", 7), sample("200.00", 7));
        var average = WeekRhythm.averageDaily(weeks);
        assertEquals(WeekRhythm.Level.VERY_TIGHT, WeekRhythm.classify(weeks.get(0), average));
        assertEquals(WeekRhythm.Level.VERY_COMFORTABLE, WeekRhythm.classify(weeks.get(1), average));
    }

    @Test
    void weightedAverageWeightUsesDays() {
        var weeks = List.of(
                sample("0", 8, 100),
                sample("0", 7, 60),
                sample("0", 7, 140),
                sample("0", 9, 60));
        assertEquals(new BigDecimal("88.39"), WeekRhythm.weightedAverageWeight(weeks));
    }
}
