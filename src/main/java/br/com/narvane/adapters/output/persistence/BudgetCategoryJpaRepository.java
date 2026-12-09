package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetCategoryJpaRepository extends JpaRepository<BudgetCategoryJpaEntity, UUID> {
    List<BudgetCategoryJpaEntity> findAllByBudgetIdOrderByName(UUID budgetId);
    void deleteAllByBudgetId(UUID budgetId);
}
