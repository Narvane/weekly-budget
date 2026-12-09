package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record CategoryTemplate(UUID id, String name, AccountType accountType, BigDecimal defaultTotal, int position) {
    public CategoryTemplate {
        Objects.requireNonNull(id);
        Objects.requireNonNull(accountType);
        Objects.requireNonNull(defaultTotal);
        name = name == null ? "" : name.trim();
        if (name.isBlank()) throw new IllegalArgumentException("A categoria padrão precisa de um nome.");
        if (defaultTotal.signum() < 0) throw new IllegalArgumentException("O valor padrão não pode ser negativo.");
        if (position < 0) throw new IllegalArgumentException("A posição não pode ser negativa.");
        defaultTotal = defaultTotal.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }
}
