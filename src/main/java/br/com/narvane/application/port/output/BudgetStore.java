package br.com.narvane.application.port.output;

import br.com.narvane.domain.budget.Budget;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetStore {
    void save(Budget budget);
    List<Budget> findAll();
    Optional<Budget> findById(UUID id);
    void delete(UUID id);
}
