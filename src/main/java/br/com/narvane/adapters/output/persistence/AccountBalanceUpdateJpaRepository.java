package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountBalanceUpdateJpaRepository extends JpaRepository<AccountBalanceUpdateJpaEntity, UUID> {
    List<AccountBalanceUpdateJpaEntity> findAllByBudgetIdOrderByEffectiveOnAscCreatedAtAsc(UUID budgetId);
}
