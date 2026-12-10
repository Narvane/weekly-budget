package br.com.narvane.adapters.output.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.domain.budget.CategoryTemplate;

@Component
public class CategoryTemplatePersistenceAdapter implements CategoryTemplateStore {
    private final CategoryTemplateJpaRepository repository;
    public CategoryTemplatePersistenceAdapter(CategoryTemplateJpaRepository repository) { this.repository = repository; }
    @Override @Transactional(readOnly = true)
    public List<CategoryTemplate> findAll() { return repository.findAllByOrderByPosition().stream().map(CategoryTemplateJpaEntity::toDomain).toList(); }
    @Override @Transactional
    public void replaceAll(List<CategoryTemplate> templates) {
        repository.deleteAllInBatch();
        repository.saveAll(templates.stream().map(CategoryTemplateJpaEntity::from).toList());
    }
    @Override @Transactional
    public void save(CategoryTemplate template) { repository.save(CategoryTemplateJpaEntity.from(template)); }
    @Override @Transactional
    public void delete(UUID id) { repository.deleteById(id); }
}
