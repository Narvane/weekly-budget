package br.com.narvane.application.usecase;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import br.com.narvane.application.port.input.CategoryTemplateInputPort;
import br.com.narvane.application.port.output.CategoryTemplateOutputPort;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.domain.budget.CategoryTemplate;

public class CategoryTemplateUseCase implements CategoryTemplateInputPort {
    private final CategoryTemplateStore store;
    private final CategoryTemplateOutputPort output;
    public CategoryTemplateUseCase(CategoryTemplateStore store, CategoryTemplateOutputPort output) { this.store = store; this.output = output; }
    @Override public void open() { present(); }
    @Override public void saveAll(List<TemplateUpdate> updates) {
        try {
            List<CategoryTemplate> templates = new ArrayList<>(updates.size());
            for (int position = 0; position < updates.size(); position++) {
                TemplateUpdate update = updates.get(position);
                templates.add(new CategoryTemplate(update.id() == null ? UUID.randomUUID() : update.id(),
                        update.name(), update.defaultTotal(), position));
            }
            store.replaceAll(templates);
            present();
        } catch (IllegalArgumentException exception) { output.presentFailure(exception.getMessage()); }
    }
    private void present() {
        output.present(store.findAll().stream().map(t -> new CategoryTemplateOutputPort.TemplateItem(
                t.id(), t.name(), t.defaultTotal(), t.position())).toList());
    }
}
