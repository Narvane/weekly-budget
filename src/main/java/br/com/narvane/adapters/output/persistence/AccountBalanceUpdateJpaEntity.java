package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import br.com.narvane.domain.budget.AccountBalanceUpdate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "account_balance_update")
public class AccountBalanceUpdateJpaEntity {
    @Id private UUID id;
    @Column(name = "budget_id", nullable = false) private UUID budgetId;
    @Column(name = "effective_on", nullable = false) private LocalDate effectiveOn;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal balance;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected AccountBalanceUpdateJpaEntity() { }

    public static AccountBalanceUpdateJpaEntity from(AccountBalanceUpdate update) {
        var entity = new AccountBalanceUpdateJpaEntity();
        entity.id = update.id();
        entity.budgetId = update.budgetId();
        entity.effectiveOn = update.effectiveOn();
        entity.balance = update.balance();
        entity.createdAt = update.createdAt();
        return entity;
    }

    public AccountBalanceUpdate toDomain() {
        return new AccountBalanceUpdate(id, budgetId, effectiveOn, balance, createdAt);
    }
}
