package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface BalanceUpdateInputPort {
    void update(UUID budgetId, UUID updateId, LocalDate effectiveOn, BigDecimal balance);
    void delete(UUID budgetId, UUID updateId);
}
