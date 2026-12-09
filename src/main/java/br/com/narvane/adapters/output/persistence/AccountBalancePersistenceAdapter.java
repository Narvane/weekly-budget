package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.narvane.application.port.output.AccountBalanceStore;
import br.com.narvane.domain.budget.AccountBalanceUpdate;

@Component
public class AccountBalancePersistenceAdapter implements AccountBalanceStore {
    private final AccountBalanceUpdateJpaRepository repository;

    public AccountBalancePersistenceAdapter(AccountBalanceUpdateJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountBalanceUpdate> findByBudgetId(UUID budgetId) {
        return repository.findAllByBudgetIdOrderByEffectiveOnAscCreatedAtAsc(budgetId).stream()
                .map(AccountBalanceUpdateJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountBalanceUpdate> findById(UUID id) {
        return repository.findById(id).map(AccountBalanceUpdateJpaEntity::toDomain);
    }

    @Override
    @Transactional
    public void save(AccountBalanceUpdate update) {
        repository.save(AccountBalanceUpdateJpaEntity.from(update));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        repository.deleteById(id);
    }
}
