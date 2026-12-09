package br.com.narvane.adapters.output.persistence;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.narvane.application.port.output.BudgetStore;
import br.com.narvane.domain.budget.Budget;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class BudgetPersistenceAdapter implements BudgetStore {
    private final BudgetJpaRepository repository;

    public BudgetPersistenceAdapter(BudgetJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void save(Budget budget) {
        repository.save(BudgetJpaEntity.from(budget));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Budget> findAll() {
        return repository.findAll().stream().map(BudgetJpaEntity::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Budget> findById(UUID id) {
        return repository.findById(id).map(BudgetJpaEntity::toDomain);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        repository.deleteById(id);
    }
}
