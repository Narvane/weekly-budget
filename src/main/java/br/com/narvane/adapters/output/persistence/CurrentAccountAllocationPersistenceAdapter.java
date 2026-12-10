package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.com.narvane.application.port.output.CurrentAccountAllocationStore;
import br.com.narvane.domain.budget.CurrentAccountAllocation;

@Component
public class CurrentAccountAllocationPersistenceAdapter implements CurrentAccountAllocationStore {
    private final CurrentAccountAllocationJpaRepository repository;
    public CurrentAccountAllocationPersistenceAdapter(CurrentAccountAllocationJpaRepository repository) {
        this.repository = repository;
    }

    @Override @Transactional
    public void replaceForBudget(UUID budgetId, List<CurrentAccountAllocation> allocations) {
        if (allocations.stream().anyMatch(item -> !item.budgetId().equals(budgetId))) {
            throw new IllegalArgumentException("Todas as alocações precisam pertencer ao orçamento informado.");
        }
        repository.deleteAllByBudgetId(budgetId);
        repository.saveAll(allocations.stream().map(CurrentAccountAllocationJpaEntity::from).toList());
    }

    @Override @Transactional(readOnly = true)
    public List<CurrentAccountAllocation> findByBudgetId(UUID budgetId) {
        return repository.findAllByBudgetId(budgetId).stream()
                .map(CurrentAccountAllocationJpaEntity::toDomain).toList();
    }
}
