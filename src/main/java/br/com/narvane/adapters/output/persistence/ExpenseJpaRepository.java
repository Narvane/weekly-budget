package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseJpaRepository extends JpaRepository<ExpenseJpaEntity, UUID> {
    List<ExpenseJpaEntity> findAllByBudgetIdOrderBySpentOn(UUID budgetId);
}
