package br.com.narvane.adapters.output.persistence;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.narvane.domain.budget.CategoryTemplate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "category_template")
public class CategoryTemplateJpaEntity {
    @Id private UUID id;
    @Column(nullable = false, length = 120) private String name;
    @Column(name = "default_total", nullable = false, precision = 14, scale = 2) private BigDecimal defaultTotal;
    @Column(nullable = false) private int position;
    protected CategoryTemplateJpaEntity() { }
    public static CategoryTemplateJpaEntity from(CategoryTemplate template) {
        var entity = new CategoryTemplateJpaEntity(); entity.id = template.id(); entity.name = template.name();
        entity.defaultTotal = template.defaultTotal(); entity.position = template.position();
        return entity;
    }
    public CategoryTemplate toDomain() { return new CategoryTemplate(id, name, defaultTotal, position); }
}
