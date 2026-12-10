package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.com.narvane.application.port.output.BudgetCategoryStore;
import br.com.narvane.domain.budget.BudgetCategory;

@Component
public class BudgetCategoryPersistenceAdapter implements BudgetCategoryStore {
    private final BudgetCategoryJpaRepository repository;
    public BudgetCategoryPersistenceAdapter(BudgetCategoryJpaRepository repository) { this.repository = repository; }

    @Override @Transactional(readOnly = true)
    public List<BudgetCategory> findByBudgetId(UUID budgetId) {
        return repository.findAllByBudgetIdOrderByName(budgetId).stream().map(BudgetCategoryJpaEntity::toDomain).toList();
    }

    @Override @Transactional
    public void replaceForBudget(UUID budgetId, List<BudgetCategory> categories) {
        if (categories.stream().anyMatch(category -> !category.budgetId().equals(budgetId))) {
            throw new IllegalArgumentException("Todas as categorias precisam pertencer ao orçamento informado.");
        }
        repository.deleteAllByBudgetId(budgetId);
        repository.saveAll(categories.stream().map(BudgetCategoryJpaEntity::from).toList());
    }

    @Override @Transactional
    public void save(BudgetCategory category) {
        repository.save(BudgetCategoryJpaEntity.from(category));
    }

    @Override @Transactional
    public void delete(UUID id) {
        repository.deleteById(id);
    }
}
