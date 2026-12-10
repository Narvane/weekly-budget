package br.com.narvane.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.narvane.adapters.output.presenter.CategoryTemplatePresenter;
import br.com.narvane.application.port.input.CategoryTemplateInputPort.TemplateUpdate;
import br.com.narvane.application.port.output.CategoryTemplateStore;
import br.com.narvane.domain.budget.CategoryTemplate;

class CategoryTemplateUseCaseTest {
    private static final UUID FIRST_ID = UUID.randomUUID();
    private static final UUID SECOND_ID = UUID.randomUUID();

    private final InMemoryTemplates templates = new InMemoryTemplates();
    private final CategoryTemplatePresenter presenter = new CategoryTemplatePresenter();
    private final CategoryTemplateUseCase useCase = new CategoryTemplateUseCase(templates, presenter);

    @Test
    void savingBatchPersistsEditsAdditionsAndRemovalsAtOnce() {
        templates.replaceAll(List.of(
                new CategoryTemplate(FIRST_ID, "Mercado", new BigDecimal("300.00"), 0),
                new CategoryTemplate(SECOND_ID, "Lazer", new BigDecimal("100.00"), 1)));
        useCase.open();

        useCase.saveAll(List.of(
                new TemplateUpdate(FIRST_ID, "Mercado da semana", new BigDecimal("450.00")),
                new TemplateUpdate(null, "Presentes", new BigDecimal("80.00"))));

        List<CategoryTemplate> saved = templates.findAll();
        assertEquals(2, saved.size());
        assertEquals("Mercado da semana", saved.get(0).name());
        assertEquals(new BigDecimal("450.00"), saved.get(0).defaultTotal());
        assertEquals("Presentes", saved.get(1).name());
        assertEquals(1, saved.get(1).position());
        assertTrue(saved.stream().noneMatch(template -> template.id().equals(SECOND_ID)));
        assertEquals(2, presenter.state().size());
    }

    @Test
    void invalidBatchKeepsEveryPersistedTemplateUntouched() {
        templates.replaceAll(List.of(
                new CategoryTemplate(FIRST_ID, "Mercado", new BigDecimal("300.00"), 0)));

        useCase.saveAll(List.of(
                new TemplateUpdate(FIRST_ID, "Mercado novo", new BigDecimal("450.00")),
                new TemplateUpdate(null, "  ", new BigDecimal("80.00"))));

        assertEquals("A categoria padrão precisa de um nome.", presenter.errorMessage());
        List<CategoryTemplate> persisted = templates.findAll();
        assertEquals(1, persisted.size());
        assertEquals("Mercado", persisted.get(0).name());
        assertEquals(new BigDecimal("300.00"), persisted.get(0).defaultTotal());
    }

    private static final class InMemoryTemplates implements CategoryTemplateStore {
        private final Map<UUID, CategoryTemplate> data = new HashMap<>();

        @Override public List<CategoryTemplate> findAll() {
            return new ArrayList<>(data.values()).stream()
                    .sorted(Comparator.comparingInt(CategoryTemplate::position))
                    .toList();
        }

        @Override public void replaceAll(List<CategoryTemplate> templates) {
            data.clear();
            templates.forEach(template -> data.put(template.id(), template));
        }

        @Override public void save(CategoryTemplate template) { data.put(template.id(), template); }
        @Override public void delete(UUID id) { data.remove(id); }
    }
}
