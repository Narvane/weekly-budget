package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class WeeklyAllocationCalculator {
    private WeeklyAllocationCalculator() { }

    public static List<WeeklyAllocation> distribute(UUID categoryId, BigDecimal total,
                                                    List<BudgetWeek> weeks, Map<UUID, Integer> weights) {
        Map<UUID, BigDecimal> amounts = distributeAmounts(total, weeks, weights);
        List<WeeklyAllocation> result = new ArrayList<>(weeks.size());
        for (BudgetWeek week : weeks) {
            result.add(new WeeklyAllocation(categoryId, week.id(), weights.get(week.id()), amounts.get(week.id())));
        }
        return List.copyOf(result);
    }

    public static Map<UUID, BigDecimal> distributeAmounts(BigDecimal total,
                                                          List<BudgetWeek> weeks, Map<UUID, Integer> weights) {
        if (total == null || total.signum() < 0) throw new IllegalArgumentException("O total deve ser zero ou positivo.");
        if (total.scale() > 2 && total.compareTo(total.setScale(2, RoundingMode.DOWN)) != 0) {
            throw new IllegalArgumentException("O total deve ter no máximo duas casas decimais.");
        }
        if (weeks == null || weeks.isEmpty()) throw new IllegalArgumentException("O período precisa ter ao menos uma semana.");
        BigInteger totalCents = total.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).toBigIntegerExact();
        List<Share> shares = new ArrayList<>(weeks.size());
        BigInteger denominator = BigInteger.ZERO;
        for (int i = 0; i < weeks.size(); i++) {
            BudgetWeek week = weeks.get(i);
            Integer weight = weights.get(week.id());
            if (weight == null || weight < 0) throw new IllegalArgumentException("Cada semana precisa de um peso não negativo.");
            long days = ChronoUnit.DAYS.between(week.startDate(), week.endDateExclusive());
            BigInteger weightedDays = BigInteger.valueOf(days).multiply(BigInteger.valueOf(weight));
            BigInteger numerator = totalCents.multiply(weightedDays);
            shares.add(new Share(week, weight, i, weightedDays, numerator, BigInteger.ZERO, BigInteger.ZERO));
            denominator = denominator.add(weightedDays);
        }
        if (denominator.signum() == 0) throw new IllegalArgumentException("Ao menos uma semana precisa ter peso maior que zero.");

        BigInteger allocated = BigInteger.ZERO;
        List<Share> rounded = new ArrayList<>(shares.size());
        for (Share share : shares) {
            BigInteger[] parts = share.numerator().divideAndRemainder(denominator);
            Share value = new Share(share.week(), share.weight(), share.position(), share.weightedDays(),
                    share.numerator(), parts[0], parts[1]);
            rounded.add(value);
            allocated = allocated.add(parts[0]);
        }
        int residualCents = totalCents.subtract(allocated).intValueExact();
        rounded.sort(Comparator.comparing(Share::remainder).reversed().thenComparingInt(Share::position));
        Map<UUID, BigInteger> finalCents = new HashMap<>();
        for (int i = 0; i < rounded.size(); i++) {
            Share share = rounded.get(i);
            finalCents.put(share.week().id(), share.cents().add(i < residualCents ? BigInteger.ONE : BigInteger.ZERO));
        }

        Map<UUID, BigDecimal> amounts = new HashMap<>();
        for (BudgetWeek week : weeks) {
            BigInteger cents = finalCents.get(week.id());
            amounts.put(week.id(), new BigDecimal(cents, 2));
        }
        return Map.copyOf(amounts);
    }

    public static Map<UUID, Integer> adjustWeight(Map<UUID, Integer> current, UUID weekId, int delta) {
        if (delta != -10 && delta != 10) throw new IllegalArgumentException("O ajuste deve ser de 10 pontos.");
        if (current == null || !current.containsKey(weekId)) throw new IllegalArgumentException("Semana não encontrada.");
        Map<UUID, Integer> updated = new LinkedHashMap<>(current);
        int value = updated.get(weekId);
        int adjusted = delta > 0 ? Math.addExact(value, delta) : Math.max(0, value + delta);
        updated.put(weekId, adjusted);
        if (updated.values().stream().allMatch(weight -> weight == 0)) {
            throw new IllegalArgumentException("Ao menos uma semana precisa manter peso maior que zero.");
        }
        return Map.copyOf(updated);
    }

    private record Share(BudgetWeek week, int weight, int position, BigInteger weightedDays,
                         BigInteger numerator, BigInteger cents, BigInteger remainder) { }
}
