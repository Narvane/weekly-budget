package br.com.narvane.application.port.input;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface CreateBudgetInputPort {
    void create(CreateBudgetCommand command);

    record CreateBudgetCommand(String name, LocalDate startDate, LocalDate endDateExclusive,
                               BigDecimal salaryReference, BigDecimal currentAccountAmount,
                               BigDecimal reserveAmount) { }
}
