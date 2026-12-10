package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurrentAccountAllocationJpaRepository
        extends JpaRepository<CurrentAccountAllocationJpaEntity, CurrentAccountAllocationKey> {
    List<CurrentAccountAllocationJpaEntity> findAllByBudgetId(UUID budgetId);
    void deleteAllByBudgetId(UUID budgetId);
}
