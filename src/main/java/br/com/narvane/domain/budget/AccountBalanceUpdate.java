package br.com.narvane.domain.budget;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record AccountBalanceUpdate(UUID id, UUID budgetId, LocalDate effectiveOn,
                                   BigDecimal balance, Instant createdAt) {
    public AccountBalanceUpdate {
        Objects.requireNonNull(id, "Identificador obrigatório");
        Objects.requireNonNull(budgetId, "Orçamento obrigatório");
        Objects.requireNonNull(effectiveOn, "Data da atualização obrigatória");
        Objects.requireNonNull(balance, "Saldo obrigatório");
        Objects.requireNonNull(createdAt, "Data de criação obrigatória");
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("O saldo da conta corrente não pode ser negativo.");
        }
        if (balance.scale() > 2
                && balance.compareTo(balance.setScale(2, java.math.RoundingMode.DOWN)) != 0) {
            throw new IllegalArgumentException("O saldo deve ter no máximo duas casas decimais.");
        }
        balance = balance.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }
}
