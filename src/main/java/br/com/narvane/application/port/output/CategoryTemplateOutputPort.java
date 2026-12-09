package br.com.narvane.application.port.output;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.AccountType;

public interface CategoryTemplateOutputPort {
    void present(List<TemplateItem> items);
    void presentFailure(String message);
    record TemplateItem(UUID id, String name, AccountType accountType, BigDecimal defaultTotal, int position) { }
}
