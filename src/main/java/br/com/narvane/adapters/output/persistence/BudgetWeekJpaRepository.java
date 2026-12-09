package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetWeekJpaRepository extends JpaRepository<BudgetWeekJpaEntity, UUID> {
    List<BudgetWeekJpaEntity> findAllByBudgetIdOrderByPosition(UUID budgetId);
    void deleteAllByBudgetId(UUID budgetId);
}
