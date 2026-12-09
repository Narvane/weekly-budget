package br.com.narvane.adapters.input.view.component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Classifica o ritmo de uma semana comparando seu valor diário com a média
 * diária de referência.
 *
 * <p>A referência é sempre relativa ao conjunto: a média da própria categoria
 * (soma dos valores / soma dos dias) ou a média do período no resumo agregado.
 * Por isso um peso de 100% não é necessariamente equilibrado: se as outras
 * semanas estiverem em 60%, a semana de 100% está acima da média da categoria
 * e aparece como folgada.</p>
 *
 * <p>Faixas: abaixo de 80% muito apertada; de 80% a 90% apertada; de 90% a
 * 110% equilibrada; de 110% a 120% folgada; acima de 120% muito folgada.
 * Sem valor ou sem dias resulta em {@link Level#NONE}.</p>
 */
public final class WeekRhythm {
    private static final BigDecimal VERY_TIGHT_LIMIT = new BigDecimal("0.80");
    private static final BigDecimal TIGHT_LIMIT = new BigDecimal("0.90");
    private static final BigDecimal BALANCED_LIMIT = new BigDecimal("1.10");
    private static final BigDecimal COMFORTABLE_LIMIT = new BigDecimal("1.20");

    private WeekRhythm() {
    }

    /** Uma semana com valor, duração e peso. O peso não é usado no cálculo do ritmo. */
    public record WeekSample(BigDecimal amount, int days, int weight) {
        public WeekSample {
            if (amount == null) throw new IllegalArgumentException("O valor da semana é obrigatório.");
            if (days < 0) throw new IllegalArgumentException("Os dias da semana não podem ser negativos.");
        }
    }

    public enum Level {
        NONE(0, "Sem valor", "Sem valor", "—"),
        VERY_TIGHT(1, "Muito apertada", "Apertada", "↓"),
        TIGHT(2, "Apertada", "Apertada", "↓"),
        BALANCED(3, "Equilibrada", "Equilibrada", "="),
        COMFORTABLE(4, "Folgada", "Folgada", "↑"),
        VERY_COMFORTABLE(5, "Muito folgada", "Folgada", "↑");

        private final int value;
        private final String label;
        private final String shortLabel;
        private final String arrow;

        Level(int value, String label, String shortLabel, String arrow) {
            this.value = value;
            this.label = label;
            this.shortLabel = shortLabel;
            this.arrow = arrow;
        }

        public int value() { return value; }
        public String label() { return label; }
        public String shortLabel() { return shortLabel; }
        public String arrow() { return arrow; }
        public String chipText() { return arrow + " " + shortLabel; }
    }

    /** Média diária do conjunto, com seis casas para não perder precisão na classificação. */
    public static BigDecimal averageDaily(List<WeekSample> weeks) {
        if (weeks == null || weeks.isEmpty()) return BigDecimal.ZERO.setScale(2);
        BigDecimal total = BigDecimal.ZERO;
        int days = 0;
        for (WeekSample week : weeks) {
            total = total.add(week.amount());
            days += week.days();
        }
        if (days == 0) return BigDecimal.ZERO.setScale(2);
        return total.divide(BigDecimal.valueOf(days), 6, RoundingMode.HALF_UP);
    }

    /** Peso médio do conjunto, ponderado pelos dias de cada semana. */
    public static BigDecimal weightedAverageWeight(List<WeekSample> weeks) {
        if (weeks == null || weeks.isEmpty()) return BigDecimal.ZERO.setScale(2);
        BigDecimal weighted = BigDecimal.ZERO;
        int days = 0;
        for (WeekSample week : weeks) {
            weighted = weighted.add(BigDecimal.valueOf((long) week.weight() * week.days()));
            days += week.days();
        }
        if (days == 0) return BigDecimal.ZERO.setScale(2);
        return weighted.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
    }

    public static Level classify(WeekSample week, BigDecimal averageDaily) {
        if (week == null || averageDaily == null || averageDaily.signum() <= 0 || week.days() <= 0) {
            return Level.NONE;
        }
        BigDecimal daily = week.amount().divide(BigDecimal.valueOf(week.days()), 6, RoundingMode.HALF_UP);
        BigDecimal ratio = daily.divide(averageDaily, 4, RoundingMode.HALF_UP);
        if (ratio.compareTo(VERY_TIGHT_LIMIT) < 0) return Level.VERY_TIGHT;
        if (ratio.compareTo(TIGHT_LIMIT) < 0) return Level.TIGHT;
        if (ratio.compareTo(BALANCED_LIMIT) <= 0) return Level.BALANCED;
        if (ratio.compareTo(COMFORTABLE_LIMIT) <= 0) return Level.COMFORTABLE;
        return Level.VERY_COMFORTABLE;
    }
}
