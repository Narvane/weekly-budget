package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.com.narvane.application.port.output.WeeklyAllocationStore;
import br.com.narvane.domain.budget.WeeklyAllocation;

@Component
public class WeeklyAllocationPersistenceAdapter implements WeeklyAllocationStore {
    private final WeeklyAllocationJpaRepository repository;
    public WeeklyAllocationPersistenceAdapter(WeeklyAllocationJpaRepository repository) { this.repository = repository; }

    @Override @Transactional
    public void replaceForCategory(UUID categoryId, List<WeeklyAllocation> allocations) {
        if (allocations.stream().anyMatch(item -> !item.categoryId().equals(categoryId))) {
            throw new IllegalArgumentException("Todas as alocações precisam pertencer à categoria informada.");
        }
        repository.deleteAllByCategoryId(categoryId);
        repository.saveAll(allocations.stream().map(WeeklyAllocationJpaEntity::from).toList());
    }

    @Override @Transactional(readOnly = true)
    public List<WeeklyAllocation> findByCategoryId(UUID categoryId) {
        return repository.findAllByCategoryId(categoryId).stream().map(WeeklyAllocationJpaEntity::toDomain).toList();
    }

    @Override @Transactional
    public void deleteForCategory(UUID categoryId) {
        repository.deleteAllByCategoryId(categoryId);
    }
}
