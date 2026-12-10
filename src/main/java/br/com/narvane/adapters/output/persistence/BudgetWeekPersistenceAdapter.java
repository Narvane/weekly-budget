package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.com.narvane.application.port.output.BudgetWeekStore;
import br.com.narvane.domain.budget.BudgetWeek;

@Component
public class BudgetWeekPersistenceAdapter implements BudgetWeekStore {
    private final BudgetWeekJpaRepository repository;
    public BudgetWeekPersistenceAdapter(BudgetWeekJpaRepository repository) { this.repository = repository; }

    @Override @Transactional
    public void replaceForBudget(UUID budgetId, List<BudgetWeek> weeks) {
        if (weeks.stream().anyMatch(week -> !week.budgetId().equals(budgetId))) {
            throw new IllegalArgumentException("Todas as semanas precisam pertencer ao orçamento informado.");
        }
        repository.deleteAllByBudgetId(budgetId);
        repository.flush();
        repository.saveAll(weeks.stream().map(BudgetWeekJpaEntity::from).toList());
    }

    @Override @Transactional(readOnly = true)
    public List<BudgetWeek> findByBudgetId(UUID budgetId) {
        return repository.findAllByBudgetIdOrderByPosition(budgetId).stream()
                .map(BudgetWeekJpaEntity::toDomain).toList();
    }
}
