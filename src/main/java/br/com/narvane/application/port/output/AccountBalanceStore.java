package br.com.narvane.application.port.output;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.narvane.domain.budget.AccountBalanceUpdate;

public interface AccountBalanceStore {
    List<AccountBalanceUpdate> findByBudgetId(UUID budgetId);
    Optional<AccountBalanceUpdate> findById(UUID id);
    void save(AccountBalanceUpdate update);
    void delete(UUID id);
}
