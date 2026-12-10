package br.com.narvane.application.port.output;

import java.util.List;
import java.util.UUID;
import br.com.narvane.domain.budget.CategoryTemplate;

public interface CategoryTemplateStore {
    List<CategoryTemplate> findAll();
    void replaceAll(List<CategoryTemplate> templates);
    void save(CategoryTemplate template);
    void delete(UUID id);
}
