package br.com.narvane.application.usecase;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.application.port.input.CategoryTemplateInputPort;
import br.com.narvane.application.port.output.CategoryTemplateOutputPort;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.domain.budget.AccountType;
import br.com.narvane.domain.budget.CategoryTemplate;

public class CategoryTemplateUseCase implements CategoryTemplateInputPort {
    private final CategoryTemplateStore store;
    private final CategoryTemplateOutputPort output;
    public CategoryTemplateUseCase(CategoryTemplateStore store, CategoryTemplateOutputPort output) { this.store = store; this.output = output; }
    @Override public void open() { present(); }
    @Override public void save(UUID id, String name, AccountType accountType, BigDecimal defaultTotal, int position) {
        try {
            CategoryTemplate template = new CategoryTemplate(id == null ? UUID.randomUUID() : id, name,
                    accountType, defaultTotal, position);
            if (accountType == AccountType.CURRENT_ACCOUNT && store.findAll().stream()
                    .anyMatch(existing -> existing.accountType() == AccountType.CURRENT_ACCOUNT
                            && !existing.id().equals(template.id()))) {
                throw new IllegalArgumentException("Só pode existir uma categoria padrão de conta corrente.");
            }
            store.save(template);
            present();
        } catch (IllegalArgumentException exception) { output.presentFailure(exception.getMessage()); }
    }
    @Override public void delete(UUID id) {
        try { store.delete(id); present(); }
        catch (RuntimeException exception) { output.presentFailure("Não foi possível remover a categoria padrão."); }
    }
    private void present() {
        output.present(store.findAll().stream().map(t -> new CategoryTemplateOutputPort.TemplateItem(
                t.id(), t.name(), t.accountType(), t.defaultTotal(), t.position())).toList());
    }
}
