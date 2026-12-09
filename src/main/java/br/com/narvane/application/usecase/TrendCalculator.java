package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

final class TrendCalculator {
    private TrendCalculator() { }

    static List<BigDecimal> line(List<BigDecimal> values) {
        if (values == null || values.size() < 2) return null;
        boolean anySpending = values.stream().anyMatch(value -> value != null && value.signum() != 0);
        if (!anySpending) return null;

        int n = values.size();
        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumXX = 0;
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = values.get(i).doubleValue();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }
        double denominator = n * sumXX - sumX * sumX;
        if (denominator == 0) return null;
        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        List<BigDecimal> result = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            result.add(BigDecimal.valueOf(intercept + slope * i).setScale(2, RoundingMode.HALF_UP));
        }
        return result;
    }
}
