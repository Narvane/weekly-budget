package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.domain.budget.AccountType;

public interface CategoryTemplateInputPort {
    void open();
    void save(UUID id, String name, AccountType accountType, BigDecimal defaultTotal, int position);
    void delete(UUID id);
}
