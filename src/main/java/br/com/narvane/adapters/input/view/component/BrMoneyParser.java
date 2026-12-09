package br.com.narvane.adapters.input.view.component;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class BrMoneyParser {
    private static final Pattern GROUPED = Pattern.compile("\\d{1,3}(?:\\.\\d{3})+(?:,\\d{0,2})?");
    private static final Pattern UNGROUPED = Pattern.compile("\\d+(?:,\\d{0,2})?");
    private BrMoneyParser() { }

    public static BigDecimal parsePtBr(String text) {
        String normalized = text.trim().replace("R$", "").replace(" ", "");
        boolean valid = GROUPED.matcher(normalized).matches() || UNGROUPED.matcher(normalized).matches();
        if (!valid) throw new IllegalArgumentException("Use o formato 1.234,56.");
        String decimal = normalized.replace(".", "").replace(',', '.');
        BigDecimal amount = new BigDecimal(decimal).setScale(2);
        if (amount.signum() < 0) throw new IllegalArgumentException("O valor não pode ser negativo.");
        return amount;
    }
}
