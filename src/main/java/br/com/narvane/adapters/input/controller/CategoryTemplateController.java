package br.com.narvane.adapters.input.controller;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.application.port.input.CategoryTemplateInputPort;
import br.com.narvane.domain.budget.AccountType;

public class CategoryTemplateController implements CategoryTemplateInputPort {
    private final CategoryTemplateInputPort input;
    public CategoryTemplateController(CategoryTemplateInputPort input) { this.input = input; }
    @Override public void open() { input.open(); }
    @Override public void save(UUID id, String name, AccountType accountType, BigDecimal defaultTotal, int position) {
        input.save(id, name, accountType, defaultTotal, position);
    }
    @Override public void delete(UUID id) { input.delete(id); }
}
